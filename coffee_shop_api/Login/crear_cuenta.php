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
if (!isset($datos['nombre_completo'], $datos['correo'],
           $datos['contrasena'], $datos['acepto_terminos'])) {
    http_response_code(400);
    responder(false, 'Completa todos los campos obligatorios.');
}

// Validar tipos
if (!is_string($datos['nombre_completo']) ||
    !is_string($datos['correo']) ||
    !is_string($datos['contrasena']) ||
    !is_bool($datos['acepto_terminos'])) {
    http_response_code(400);
    responder(false, 'Los tipos de datos no son válidos.');
}

// Obtener datos
$nombre = trim($datos['nombre_completo']);
$correo = trim($datos['correo']);
$contrasena = $datos['contrasena'];
$acepto_terminos = $datos['acepto_terminos'];
$telefono = $datos['telefono'] ?? null;

// Validar campos vacíos
if ($nombre === '' || $correo === '' || $contrasena === '') {
    http_response_code(400);
    responder(false, 'Completa todos los campos obligatorios.');
}

// Validar nombre
if (mb_strlen($nombre, 'UTF-8') > 120) {
    http_response_code(400);
    responder(false, 'El nombre completo es demasiado largo.');
}

// Validar correo
if (!filter_var($correo, FILTER_VALIDATE_EMAIL) || strlen($correo) > 120) {
    http_response_code(400);
    responder(false, 'Ingresa un correo electrónico válido.');
}

// Validar teléfono opcional
if ($telefono !== null) {

    if (!is_string($telefono)) {
        http_response_code(400);
        responder(false, 'El teléfono no es válido.');
    }

    $telefono = trim($telefono);

    if ($telefono === '') {
        $telefono = null;
    } elseif (strlen($telefono) > 15 ||
              !preg_match('/^\+?[0-9]{7,15}$/', $telefono)) {
        http_response_code(400);
        responder(false, 'Ingresa un número de teléfono válido.');
    }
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

// Validar términos
if (!$acepto_terminos) {
    http_response_code(400);
    responder(false, 'Debes aceptar los términos y condiciones.');
}

require_once __DIR__ . '/../config/conexion.php';

try {

    // Verificar correo duplicado
    $consulta = $pdo->prepare(
        "SELECT id_usuario FROM usuarios WHERE correo = ?"
    );
    $consulta->execute([$correo]);

    if ($consulta->fetchColumn()) {
        http_response_code(409);
        responder(false, 'El correo electrónico ya está registrado.');
    }

    // Proteger contraseña
    $hash = password_hash($contrasena, PASSWORD_BCRYPT);

    $pdo->beginTransaction();

    // Registrar usuario
    $consulta = $pdo->prepare(
        "INSERT INTO usuarios (
            nombre_completo, correo, telefono, contrasena_hash,
            proveedor, acepto_terminos, rol, activo
        ) VALUES (?, ?, ?, ?, 'local', 1, 'cliente', 1)"
    );
    $consulta->execute([$nombre, $correo, $telefono, $hash]);

    $id_usuario = (int) $pdo->lastInsertId();

    // Crear configuración del usuario
    $consulta = $pdo->prepare(
        "INSERT INTO configuracion_usuario (id_usuario) VALUES (?)"
    );
    $consulta->execute([$id_usuario]);

    $pdo->commit();

    http_response_code(201);

    responder(true, 'Cuenta creada correctamente.', [
        'id_usuario' => $id_usuario,
        'nombre_completo' => $nombre,
        'correo' => $correo,
        'telefono' => $telefono,
        'rol' => 'cliente'
    ]);

} catch (Throwable $e) {

    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }

    // Controlar correo duplicado
    if ($e instanceof PDOException &&
        (int) ($e->errorInfo[1] ?? 0) === 1062) {
        http_response_code(409);
        responder(false, 'El correo electrónico ya está registrado.');
    }

    error_log('Error al crear cuenta: ' . $e->getMessage());
    http_response_code(500);
    responder(false, 'Ocurrió un error al crear la cuenta.');
}