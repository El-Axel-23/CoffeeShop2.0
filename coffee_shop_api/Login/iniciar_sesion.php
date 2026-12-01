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

// Validar datos obligatorios
if (!isset($datos['correo'], $datos['contrasena']) ||
    !is_string($datos['correo']) ||
    !is_string($datos['contrasena'])) {
    http_response_code(400);
    responder(false, 'Debes proporcionar el correo y la contraseña.');
}

$correo = trim($datos['correo']);
$contrasena = $datos['contrasena'];

// Validar campos vacíos
if ($correo === '' || $contrasena === '') {
    http_response_code(400);
    responder(false, 'Completa todos los campos.');
}

// Validar correo
if (!filter_var($correo, FILTER_VALIDATE_EMAIL) || strlen($correo) > 120) {
    http_response_code(400);
    responder(false, 'Ingresa un correo electrónico válido.');
}

// Validar contraseña
if (strlen($contrasena) > 72 || strpos($contrasena, "\0") !== false) {
    http_response_code(400);
    responder(false, 'La contraseña no es válida.');
}

require_once __DIR__ . '/../config/conexion.php';

try {

    // Buscar usuario
    $consulta = $pdo->prepare(
        "SELECT id_usuario, nombre_completo, correo, telefono,
                contrasena_hash, proveedor, rol, activo
         FROM usuarios WHERE correo = ? LIMIT 1"
    );
    $consulta->execute([$correo]);

    $usuario = $consulta->fetch(PDO::FETCH_ASSOC);

    // Verificar credenciales
    if (!$usuario ||
        $usuario['proveedor'] !== 'local' ||
        empty($usuario['contrasena_hash']) ||
        !password_verify($contrasena, $usuario['contrasena_hash'])) {
        http_response_code(401);
        responder(false, 'Correo o contraseña incorrectos.');
    }

    // Verificar cuenta activa
    if ((int) $usuario['activo'] !== 1) {
        http_response_code(403);
        responder(false, 'Tu cuenta se encuentra desactivada.');
    }

    // Iniciar sesión segura
    if (!session_start([
        'use_strict_mode' => true,
        'use_only_cookies' => true,
        'cookie_httponly' => true,
        'cookie_secure' => true,
        'cookie_samesite' => 'Lax'
    ])) {
        http_response_code(500);
        responder(false, 'No fue posible iniciar la sesión.');
    }

    // Regenerar sesión
    if (!session_regenerate_id(true)) {
        session_write_close();
        http_response_code(500);
        responder(false, 'No fue posible iniciar la sesión.');
    }

    // Guardar sesión
    $_SESSION = [
        'id_usuario' => (int) $usuario['id_usuario'],
        'rol' => $usuario['rol'],
        'inicio_sesion' => time()
    ];

    session_write_close();

    responder(true, 'Inicio de sesión correcto.', [
        'id_usuario' => (int) $usuario['id_usuario'],
        'nombre_completo' => $usuario['nombre_completo'],
        'correo' => $usuario['correo'],
        'telefono' => $usuario['telefono'],
        'rol' => $usuario['rol']
    ]);

} catch (Throwable $e) {
    error_log('Error al iniciar sesión: ' . $e->getMessage());
    http_response_code(500);
    responder(false, 'Ocurrió un error al iniciar sesión.');
}