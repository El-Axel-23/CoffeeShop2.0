<?php

require_once __DIR__ . '/../config/respuesta.php';

header('Cache-Control: no-store');

// Validar método
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    header('Allow: POST');
    http_response_code(405);
    responder(false, 'Solo se permite el método POST.');
}

// Obtener datos JSON
$datos = json_decode(file_get_contents('php://input'), true);

if (json_last_error() !== JSON_ERROR_NONE || !is_array($datos)) {
    http_response_code(400);
    responder(false, 'Los datos enviados no son válidos.');
}

// Validar correo
if (!isset($datos['correo']) || !is_string($datos['correo'])) {
    http_response_code(400);
    responder(false, 'Debes proporcionar tu correo electrónico.');
}

$correo = trim($datos['correo']);

if ($correo === '') {
    http_response_code(400);
    responder(false, 'Ingresa tu correo electrónico.');
}

if (!filter_var($correo, FILTER_VALIDATE_EMAIL) || strlen($correo) > 120) {
    http_response_code(400);
    responder(false, 'Ingresa un correo electrónico válido.');
}

// Configurar remitente
$remitente = 'TU_CORREO_DEL_HOSTING';

if (!filter_var($remitente, FILTER_VALIDATE_EMAIL)) {
    error_log('El correo remitente no está configurado.');
    http_response_code(500);
    responder(false, 'El servicio de recuperación no está disponible.');
}

// Mensaje general de recuperación
$mensaje = 'Si el correo está registrado y permite la recuperación, recibirás las instrucciones.';

require_once __DIR__ . '/../config/conexion.php';

try {

    $pdo->beginTransaction();

    // Buscar usuario
    $consulta = $pdo->prepare(
        "SELECT id_usuario, nombre_completo, correo, proveedor, activo
         FROM usuarios WHERE correo = ? LIMIT 1 FOR UPDATE"
    );
    $consulta->execute([$correo]);

    $usuario = $consulta->fetch(PDO::FETCH_ASSOC);

    if (!$usuario || $usuario['proveedor'] !== 'local' ||
        (int) $usuario['activo'] !== 1) {
        $pdo->commit();
        responder(true, $mensaje);
    }

    $id_usuario = (int) $usuario['id_usuario'];

    // Evitar solicitudes en menos de un minuto
    $consulta = $pdo->prepare(
        "SELECT id FROM recuperacion_contrasena
         WHERE id_usuario = ?
         AND expira > DATE_ADD(UTC_TIMESTAMP(), INTERVAL 14 MINUTE)
         LIMIT 1"
    );
    $consulta->execute([$id_usuario]);

    if ($consulta->fetchColumn()) {
        $pdo->commit();
        responder(true, $mensaje);
    }

    // Invalidar códigos anteriores
    $consulta = $pdo->prepare(
        "UPDATE recuperacion_contrasena SET usado = 1
         WHERE id_usuario = ? AND usado = 0"
    );
    $consulta->execute([$id_usuario]);

    // Generar y proteger código
    $token = bin2hex(random_bytes(16));
    $hash = hash('sha256', $token);

    // Guardar código durante 15 minutos
    $consulta = $pdo->prepare(
        "INSERT INTO recuperacion_contrasena (id_usuario, token, expira, usado)
         VALUES (?, ?, DATE_ADD(UTC_TIMESTAMP(), INTERVAL 15 MINUTE), 0)"
    );
    $consulta->execute([$id_usuario, $hash]);

    $id_recuperacion = (int) $pdo->lastInsertId();

    $pdo->commit();

    // Preparar correo
    $asunto = 'Coffee Shop - Recuperar password';

    $contenido = "Hola, {$usuario['nombre_completo']}.\n\n"
        . "Tu código de recuperación es:\n\n"
        . "$token\n\n"
        . "Tiene una vigencia de 15 minutos.\n"
        . "No compartas este código.\n\n"
        . "Si no solicitaste el cambio, ignora este mensaje.\n\n"
        . "Equipo Coffee Shop";

    $cabeceras = "From: Coffee Shop <$remitente>\r\n"
        . "MIME-Version: 1.0\r\n"
        . "Content-Type: text/plain; charset=UTF-8\r\n";

    // Enviar correo
    $enviado = false;

    try {
        $enviado = @mail($usuario['correo'], $asunto, $contenido, $cabeceras);
    } catch (Throwable $e) {
        error_log('Error en el servicio de correo.');
    }

    // Invalidar código si falla el envío
    if (!$enviado) {
        $consulta = $pdo->prepare(
            "UPDATE recuperacion_contrasena SET usado = 1 WHERE id = ?"
        );
        $consulta->execute([$id_recuperacion]);

        error_log('No fue posible enviar el correo de recuperación.');
    }

    responder(true, $mensaje);

} catch (Throwable $e) {

    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }

    error_log('Error al recuperar contraseña: ' . $e->getMessage());
    http_response_code(500);
    responder(false, 'Ocurrió un error al procesar la solicitud.');
}