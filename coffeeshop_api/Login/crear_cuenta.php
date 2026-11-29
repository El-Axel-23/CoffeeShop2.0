<?php

require_once __DIR__ . '/../config/respuesta.php';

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

// Validar los campos obligatorios
if (
    !isset(
        $datos['nombre_completo'],
        $datos['correo'],
        $datos['contrasena'],
        $datos['acepto_terminos']
    )
) {

    http_response_code(400);

    responder(false, 'Completa todos los campos obligatorios.');
}

// Validar los tipos de datos
if (
    !is_string($datos['nombre_completo']) ||
    !is_string($datos['correo']) ||
    !is_string($datos['contrasena']) ||
    !is_bool($datos['acepto_terminos'])
) {

    http_response_code(400);

    responder(false, 'Los tipos de datos no son válidos.');
}

// Obtener los datos del usuario
$nombre = trim($datos['nombre_completo']);
$correo = trim($datos['correo']);
$contrasena = $datos['contrasena'];
$acepto_terminos = $datos['acepto_terminos'];
$telefono = null;

// Obtener el teléfono si fue proporcionado
if (isset($datos['telefono'])) {

    if (!is_string($datos['telefono'])) {

        http_response_code(400);

        responder(false, 'El teléfono no es válido.');
    }

    $telefono = trim($datos['telefono']);

    if ($telefono === '') {
        $telefono = null;
    }
}

// Validar campos vacíos
if ($nombre === '' || $correo === '' || $contrasena === '') {

    http_response_code(400);

    responder(false, 'Completa todos los campos obligatorios.');
}

// Validar la longitud del nombre
if (mb_strlen($nombre, 'UTF-8') > 120) {

    http_response_code(400);

    responder(false, 'El nombre completo es demasiado largo.');
}

// Validar el correo electrónico
if (
    !filter_var($correo, FILTER_VALIDATE_EMAIL) ||
    strlen($correo) > 120
) {

    http_response_code(400);

    responder(false, 'Ingresa un correo electrónico válido.');
}

// Validar el teléfono si fue proporcionado
if ($telefono !== null) {

    if (
        strlen($telefono) > 15 ||
        !preg_match('/^\+?[0-9]{7,15}$/', $telefono)
    ) {

        http_response_code(400);

        responder(false, 'Ingresa un número de teléfono válido.');
    }
}

// Validar la longitud mínima de la contraseña
if (mb_strlen($contrasena, 'UTF-8') < 8) {

    http_response_code(400);

    responder(
        false,
        'La contraseña debe contener al menos 8 caracteres.'
    );
}

// Validar el límite admitido por bcrypt
if (
    strlen($contrasena) > 72 ||
    strpos($contrasena, "\0") !== false
) {

    http_response_code(400);

    responder(false, 'La longitud o el contenido de la contraseña no son válidos.');
}

// Validar que la contraseña sea segura
if (
    !preg_match('/\p{Lu}/u', $contrasena) ||
    !preg_match('/\p{Ll}/u', $contrasena) ||
    !preg_match('/\p{Nd}/u', $contrasena) ||
    !preg_match('/[\p{P}\p{S}]/u', $contrasena)
) {

    http_response_code(400);

    responder(
        false,
        'La contraseña debe contener mayúsculas, minúsculas, números y un carácter especial.'
    );
}

// Validar la aceptación de términos y condiciones
if ($acepto_terminos !== true) {

    http_response_code(400);

    responder(false, 'Debes aceptar los términos y condiciones.');
}

// Conexión a la base de datos
require_once __DIR__ . '/../config/conexion.php';

try {

    // Comprobar si el correo ya está registrado
    $sql = "SELECT id_usuario
            FROM usuarios
            WHERE correo = :correo
            LIMIT 1";

    $consulta = $pdo->prepare($sql);

    $consulta->execute([
        ':correo' => $correo
    ]);

    if ($consulta->fetch()) {

        http_response_code(409);

        responder(false, 'El correo electrónico ya está registrado.');
    }

    // Proteger la contraseña
    $contrasena_hash = password_hash(
        $contrasena,
        PASSWORD_BCRYPT
    );

    // Iniciar la transacción
    $pdo->beginTransaction();

    // Registrar al usuario
    $sql = "INSERT INTO usuarios (
                nombre_completo,
                correo,
                telefono,
                contrasena_hash,
                proveedor,
                acepto_terminos,
                rol,
                activo
            ) VALUES (
                :nombre_completo,
                :correo,
                :telefono,
                :contrasena_hash,
                'local',
                1,
                'cliente',
                1
            )";

    $consulta = $pdo->prepare($sql);

    $consulta->execute([
        ':nombre_completo' => $nombre,
        ':correo' => $correo,
        ':telefono' => $telefono,
        ':contrasena_hash' => $contrasena_hash
    ]);

    // Obtener el identificador del usuario registrado
    $id_usuario = (int) $pdo->lastInsertId();

    // Crear la configuración predeterminada del usuario
    $sql = "INSERT INTO configuracion_usuario (
                id_usuario
            ) VALUES (
                :id_usuario
            )";

    $consulta = $pdo->prepare($sql);

    $consulta->execute([
        ':id_usuario' => $id_usuario
    ]);

    // Confirmar el registro
    $pdo->commit();

    // Preparar los datos de respuesta
    $data = [
        'id_usuario' => $id_usuario,
        'nombre_completo' => $nombre,
        'correo' => $correo,
        'telefono' => $telefono,
        'rol' => 'cliente'
    ];

    http_response_code(201);

    responder(true, 'Cuenta creada correctamente.', $data);

} catch (PDOException $e) {

    // Cancelar el registro si ocurrió un error
    if ($pdo->inTransaction()) {

        $pdo->rollBack();
    }

    // Controlar correos duplicados
    if (
        isset($e->errorInfo[1]) &&
        (int) $e->errorInfo[1] === 1062
    ) {

        http_response_code(409);

        responder(false, 'El correo electrónico ya está registrado.');
    }

    // Registrar el error internamente
    error_log('Error al crear cuenta: ' . $e->getMessage());

    http_response_code(500);

    responder(false, 'Ocurrió un error al crear la cuenta.');

} catch (Throwable $e) {

    if ($pdo->inTransaction()) {

        $pdo->rollBack();
    }

    error_log('Error de registro: ' . $e->getMessage());

    http_response_code(500);

    responder(false, 'No fue posible completar el registro.');
}