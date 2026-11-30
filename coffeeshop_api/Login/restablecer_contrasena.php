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

// Validar los campos obligatorios
if (
    !isset(
        $datos['token'],
        $datos['nueva_contrasena'],
        $datos['confirmar_contrasena']
    )
) {

    http_response_code(400);

    responder(false, 'Completa todos los campos.');
}

// Validar los tipos de datos
if (
    !is_string($datos['token']) ||
    !is_string($datos['nueva_contrasena']) ||
    !is_string($datos['confirmar_contrasena'])
) {

    http_response_code(400);

    responder(false, 'Los tipos de datos no son válidos.');
}

// Obtener los datos
$token = strtolower(trim($datos['token']));
$nueva_contrasena = $datos['nueva_contrasena'];
$confirmar_contrasena = $datos['confirmar_contrasena'];

// Validar campos vacíos
if (
    $token === '' ||
    $nueva_contrasena === '' ||
    $confirmar_contrasena === ''
) {

    http_response_code(400);

    responder(false, 'Completa todos los campos.');
}

// Validar el formato del token
if (
    strlen($token) !== 32 ||
    !ctype_xdigit($token)
) {

    http_response_code(400);

    responder(false, 'El código de recuperación no es válido.');
}

// Validar que las contraseñas coincidan
if ($nueva_contrasena !== $confirmar_contrasena) {

    http_response_code(400);

    responder(false, 'Las contraseñas no coinciden.');
}

// Validar la longitud mínima de la contraseña
if (mb_strlen($nueva_contrasena, 'UTF-8') < 8) {

    http_response_code(400);

    responder(
        false,
        'La contraseña debe contener al menos 8 caracteres.'
    );
}

// Validar el límite admitido por bcrypt
if (
    strlen($nueva_contrasena) > 72 ||
    strpos($nueva_contrasena, "\0") !== false
) {

    http_response_code(400);

    responder(false, 'La longitud o el contenido de la contraseña no son válidos.');
}

// Validar que la contraseña sea segura
if (
    !preg_match('/\p{Lu}/u', $nueva_contrasena) ||
    !preg_match('/\p{Ll}/u', $nueva_contrasena) ||
    !preg_match('/\p{Nd}/u', $nueva_contrasena) ||
    !preg_match('/[\p{P}\p{S}]/u', $nueva_contrasena)
) {

    http_response_code(400);

    responder(
        false,
        'La contraseña debe contener mayúsculas, minúsculas, números y un carácter especial.'
    );
}

// Conexión a la base de datos
require_once __DIR__ . '/../config/conexion.php';

try {

    // Obtener el hash del token recibido
    $token_hash = hash('sha256', $token);

    // Buscar al usuario relacionado con el token
    $sql = "SELECT id_usuario
            FROM recuperacion_contrasena
            WHERE token = :token
            AND usado = 0
            AND expira > UTC_TIMESTAMP()
            LIMIT 1";

    $consulta = $pdo->prepare($sql);

    $consulta->execute([
        ':token' => $token_hash
    ]);

    $recuperacion = $consulta->fetch();

    // Verificar que el token exista y esté vigente
    if (!$recuperacion) {

        http_response_code(400);

        responder(
            false,
            'El código de recuperación es incorrecto, ha expirado o ya fue utilizado.'
        );
    }

    $id_usuario = (int) $recuperacion['id_usuario'];

    // Proteger la nueva contraseña
    $contrasena_hash = password_hash(
        $nueva_contrasena,
        PASSWORD_BCRYPT
    );

    // Iniciar la transacción
    $pdo->beginTransaction();

    // Bloquear y consultar la cuenta del usuario
    $sql = "SELECT
                id_usuario,
                proveedor,
                activo
            FROM usuarios
            WHERE id_usuario = :id_usuario
            LIMIT 1
            FOR UPDATE";

    $consulta = $pdo->prepare($sql);

    $consulta->execute([
        ':id_usuario' => $id_usuario
    ]);

    $usuario = $consulta->fetch();

    // Validar el estado de la cuenta
    if (
        !$usuario ||
        (int) $usuario['activo'] !== 1 ||
        $usuario['proveedor'] !== 'local'
    ) {

        $pdo->rollBack();

        http_response_code(400);

        responder(false, 'No es posible restablecer la contraseña.');
    }

    // Comprobar nuevamente el token dentro de la transacción
    $sql = "SELECT id
            FROM recuperacion_contrasena
            WHERE token = :token
            AND id_usuario = :id_usuario
            AND usado = 0
            AND expira > UTC_TIMESTAMP()
            LIMIT 1
            FOR UPDATE";

    $consulta = $pdo->prepare($sql);

    $consulta->execute([
        ':token' => $token_hash,
        ':id_usuario' => $id_usuario
    ]);

    $recuperacion = $consulta->fetch();

    // Evitar que el mismo token se utilice más de una vez
    if (!$recuperacion) {

        $pdo->rollBack();

        http_response_code(400);

        responder(
            false,
            'El código de recuperación es incorrecto, ha expirado o ya fue utilizado.'
        );
    }

    // Actualizar la contraseña del usuario
    $sql = "UPDATE usuarios
            SET contrasena_hash = :contrasena_hash
            WHERE id_usuario = :id_usuario";

    $consulta = $pdo->prepare($sql);

    $consulta->execute([
        ':contrasena_hash' => $contrasena_hash,
        ':id_usuario' => $id_usuario
    ]);

    // Invalidar todos los tokens del usuario
    $sql = "UPDATE recuperacion_contrasena
            SET usado = 1
            WHERE id_usuario = :id_usuario
            AND usado = 0";

    $consulta = $pdo->prepare($sql);

    $consulta->execute([
        ':id_usuario' => $id_usuario
    ]);

    // Confirmar los cambios
    $pdo->commit();

    http_response_code(200);

    responder(
        true,
        'Contraseña actualizada correctamente. Ya puedes iniciar sesión.'
    );

} catch (Throwable $e) {

    // Cancelar las operaciones si ocurrió un error
    if ($pdo->inTransaction()) {

        $pdo->rollBack();
    }

    // Registrar el error internamente
    error_log(
        'Error al restablecer contraseña: ' . $e->getMessage()
    );

    http_response_code(500);

    responder(
        false,
        'Ocurrió un error al restablecer la contraseña.'
    );
}