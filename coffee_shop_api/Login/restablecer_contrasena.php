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

// Validar campos obligatorios
if (!isset($datos['token'], $datos['nueva_contrasena'],
           $datos['confirmar_contrasena'])) {
    http_response_code(400);
    responder(false, 'Completa todos los campos.');
}

// Validar tipos
if (!is_string($datos['token']) ||
    !is_string($datos['nueva_contrasena']) ||
    !is_string($datos['confirmar_contrasena'])) {
    http_response_code(400);
    responder(false, 'Los tipos de datos no son válidos.');
}

$token = strtolower(trim($datos['token']));
$contrasena = $datos['nueva_contrasena'];
$confirmar = $datos['confirmar_contrasena'];

// Validar campos vacíos
if ($token === '' || $contrasena === '' || $confirmar === '') {
    http_response_code(400);
    responder(false, 'Completa todos los campos.');
}

// Validar código
if (strlen($token) !== 32 || !ctype_xdigit($token)) {
    http_response_code(400);
    responder(false, 'El código de recuperación no es válido.');
}

// Confirmar contraseña
if ($contrasena !== $confirmar) {
    http_response_code(400);
    responder(false, 'Las contraseñas no coinciden.');
}

// Validar contraseña
if (mb_strlen($contrasena, 'UTF-8') < 8) {
    http_response_code(400);
    responder(false, 'La contraseña debe contener al menos 8 caracteres.');
}

if (strlen($contrasena) > 72 || strpos($contrasena, "\0") !== false) {
    http_response_code(400);
    responder(false, 'La longitud o el contenido de la contraseña no son válidos.');
}

if (!preg_match('/\p{Lu}/u', $contrasena) ||
    !preg_match('/\p{Ll}/u', $contrasena) ||
    !preg_match('/\p{Nd}/u', $contrasena) ||
    !preg_match('/[\p{P}\p{S}]/u', $contrasena)) {
    http_response_code(400);
    responder(false, 'La contraseña debe contener mayúsculas, minúsculas, números y un carácter especial.');
}

require_once __DIR__ . '/../config/conexion.php';

try {

    $token_hash = hash('sha256', $token);

    $error_token = 'El código de recuperación es incorrecto, ha expirado o ya fue utilizado.';

    // Buscar usuario del código
    $consulta = $pdo->prepare(
        "SELECT id_usuario FROM recuperacion_contrasena
         WHERE token = ? AND usado = 0
         AND expira > UTC_TIMESTAMP() LIMIT 1"
    );
    $consulta->execute([$token_hash]);

    $id_usuario = $consulta->fetchColumn();

    if (!$id_usuario) {
        http_response_code(400);
        responder(false, $error_token);
    }

    // Proteger nueva contraseña
    $hash = password_hash($contrasena, PASSWORD_BCRYPT);

    $pdo->beginTransaction();

    // Bloquear y validar usuario
    $consulta = $pdo->prepare(
        "SELECT id_usuario FROM usuarios
         WHERE id_usuario = ? AND activo = 1
         AND proveedor = 'local' LIMIT 1 FOR UPDATE"
    );
    $consulta->execute([$id_usuario]);

    if (!$consulta->fetchColumn()) {
        $pdo->rollBack();
        http_response_code(400);
        responder(false, 'No es posible restablecer la contraseña.');
    }

    // Comprobar nuevamente el código
    $consulta = $pdo->prepare(
        "SELECT id FROM recuperacion_contrasena
         WHERE token = ? AND id_usuario = ?
         AND usado = 0 AND expira > UTC_TIMESTAMP()
         LIMIT 1 FOR UPDATE"
    );
    $consulta->execute([$token_hash, $id_usuario]);

    if (!$consulta->fetchColumn()) {
        $pdo->rollBack();
        http_response_code(400);
        responder(false, $error_token);
    }

    // Actualizar contraseña
    $consulta = $pdo->prepare(
        "UPDATE usuarios SET contrasena_hash = ? WHERE id_usuario = ?"
    );
    $consulta->execute([$hash, $id_usuario]);

    // Invalidar códigos del usuario
    $consulta = $pdo->prepare(
        "UPDATE recuperacion_contrasena SET usado = 1
         WHERE id_usuario = ? AND usado = 0"
    );
    $consulta->execute([$id_usuario]);

    $pdo->commit();

    responder(true, 'Contraseña actualizada correctamente. Ya puedes iniciar sesión.');

} catch (Throwable $e) {

    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }

    error_log('Error al restablecer contraseña: ' . $e->getMessage());
    http_response_code(500);
    responder(false, 'Ocurrió un error al restablecer la contraseña.');
}