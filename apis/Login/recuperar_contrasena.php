<?php

require_once __DIR__ . '/../config/respuesta.php';

header('Cache-Control: no-store');

// Validar el método de la petición
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {

    header('Allow: POST');
    http_response_code(405);

    responder(false, 'Solo se permite el método POST.');
}

// Obtener los datos enviados en formato JSON
$datos = json_decode(
    file_get_contents('php://input'),
    true
);

// Validar que el JSON sea correcto
if (json_last_error() !== JSON_ERROR_NONE || !is_array($datos)) {

    http_response_code(400);

    responder(false, 'Los datos enviados no son válidos.');
}

// Validar el campo obligatorio
if (
    !isset($datos['correo']) ||
    !is_string($datos['correo'])
) {

    http_response_code(400);

    responder(false, 'Debes proporcionar tu correo electrónico.');
}

$correo = trim($datos['correo']);

// Validar que el correo no esté vacío
if ($correo === '') {

    http_response_code(400);

    responder(false, 'Ingresa tu correo electrónico.');
}

// Validar el formato del correo
if (
    !filter_var($correo, FILTER_VALIDATE_EMAIL) ||
    strlen($correo) > 120
) {

    http_response_code(400);

    responder(false, 'Ingresa un correo electrónico válido.');
}

// Correo autorizado para enviar mensajes desde el hosting
$remitente = 'TU_CORREO_DEL_HOSTING';

if (!filter_var($remitente, FILTER_VALIDATE_EMAIL)) {

    error_log('El correo remitente no está configurado.');

    http_response_code(500);

    responder(false, 'El servicio de recuperación no está disponible.');
}

// Mensaje general para proteger las cuentas
$mensaje = 'Si el correo está registrado y permite la recuperación, recibirás las instrucciones.';

// Conexión a la base de datos
require_once __DIR__ . '/../config/conexion.php';

try {

    // Iniciar la transacción
    $pdo->beginTransaction();

    // Buscar al usuario por su correo
    $sql = "SELECT
                id_usuario,
                nombre_completo,
                correo,
                proveedor,
                activo
            FROM usuarios
            WHERE correo = :correo
            LIMIT 1
            FOR UPDATE";

    $consulta = $pdo->prepare($sql);

    $consulta->execute([
        ':correo' => $correo
    ]);

    $usuario = $consulta->fetch();

    // Verificar que la cuenta permita recuperar la contraseña
    if (
        !$usuario ||
        $usuario['proveedor'] !== 'local' ||
        (int) $usuario['activo'] !== 1
    ) {

        $pdo->commit();

        http_response_code(200);

        responder(true, $mensaje);
    }

    $id_usuario = (int) $usuario['id_usuario'];

    // Evitar solicitudes repetidas en menos de un minuto
    $sql = "SELECT id
            FROM recuperacion_contrasena
            WHERE id_usuario = :id_usuario
            AND expira > DATE_ADD(
                UTC_TIMESTAMP(), INTERVAL 14 MINUTE
            )
            LIMIT 1";

    $consulta = $pdo->prepare($sql);

    $consulta->execute([
        ':id_usuario' => $id_usuario
    ]);

    if ($consulta->fetch()) {

        $pdo->commit();

        http_response_code(200);

        responder(true, $mensaje);
    }

    // Invalidar los tokens anteriores
    $sql = "UPDATE recuperacion_contrasena
            SET usado = 1
            WHERE id_usuario = :id_usuario
            AND usado = 0";

    $consulta = $pdo->prepare($sql);

    $consulta->execute([
        ':id_usuario' => $id_usuario
    ]);

    // Generar un token seguro
    $token = bin2hex(random_bytes(16));

    // Proteger el token antes de guardarlo
    $token_hash = hash('sha256', $token);

    // Guardar el token con una vigencia de 15 minutos
    $sql = "INSERT INTO recuperacion_contrasena (
                id_usuario,
                token,
                expira,
                usado
            ) VALUES (
                :id_usuario,
                :token,
                DATE_ADD(
                    UTC_TIMESTAMP(), INTERVAL 15 MINUTE
                ),
                0
            )";

    $consulta = $pdo->prepare($sql);

    $consulta->execute([
        ':id_usuario' => $id_usuario,
        ':token' => $token_hash
    ]);

    $id_recuperacion = (int) $pdo->lastInsertId();

    // Confirmar las operaciones
    $pdo->commit();

    // Preparar el correo electrónico
    $asunto = 'Coffee Shop - Recuperar password';

    $contenido = "Hola, " . $usuario['nombre_completo'] . ".\n\n";

    $contenido .= "Recibimos una solicitud para recuperar ";
    $contenido .= "la contraseña de tu cuenta de Coffee Shop.\n\n";

    $contenido .= "Tu código de recuperación es:\n\n";
    $contenido .= $token . "\n\n";

    $contenido .= "Este código tiene una vigencia de 15 minutos.\n";
    $contenido .= "No compartas este código con otras personas.\n\n";

    $contenido .= "Si no solicitaste este cambio, ";
    $contenido .= "puedes ignorar este mensaje.\n\n";

    $contenido .= "Atentamente,\n";
    $contenido .= "Equipo Coffee Shop";

    $cabeceras = "From: Coffee Shop <$remitente>\r\n";
    $cabeceras .= "MIME-Version: 1.0\r\n";
    $cabeceras .= "Content-Type: text/plain; charset=UTF-8\r\n";

    // Enviar el correo electrónico
    $enviado = false;

    try {

        $enviado = @mail(
            $usuario['correo'],
            $asunto,
            $contenido,
            $cabeceras
        );

    } catch (Throwable $e) {

        error_log('Error en el servicio de correo.');
    }

    // Invalidar el token si el envío falla
    if (!$enviado) {

        $sql = "UPDATE recuperacion_contrasena
                SET usado = 1
                WHERE id = :id";

        $consulta = $pdo->prepare($sql);

        $consulta->execute([
            ':id' => $id_recuperacion
        ]);

        error_log('No fue posible enviar el correo de recuperación.');
    }

    // Devolver una respuesta general
    http_response_code(200);

    responder(true, $mensaje);

} catch (Throwable $e) {

    // Cancelar las operaciones si ocurrió un error
    if ($pdo->inTransaction()) {

        $pdo->rollBack();
    }

    error_log('Error al recuperar contraseña: ' . $e->getMessage());

    http_response_code(500);

    responder(false, 'Ocurrió un error al procesar la solicitud.');
}