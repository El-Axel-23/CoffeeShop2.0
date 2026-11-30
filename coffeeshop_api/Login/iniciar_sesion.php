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
    !isset($datos['correo'], $datos['contrasena']) ||
    !is_string($datos['correo']) ||
    !is_string($datos['contrasena'])
) {

    http_response_code(400);

    responder(false, 'Debes proporcionar el correo y la contraseña.');
}

// Obtener los datos del usuario, parametros
$correo = trim($datos['correo']);
$contrasena = $datos['contrasena'];

// Validar campos vacíos
if ($correo === '' || $contrasena === '') {

    http_response_code(400);

    responder(false, 'Completa todos los campos.');
}

// Validar el correo electrónico
if (
    !filter_var($correo, FILTER_VALIDATE_EMAIL) ||
    strlen($correo) > 120
) {

    http_response_code(400);

    responder(false, 'Ingresa un correo electrónico válido.');
}

// Evitar contraseñas excesivamente largas
if (strlen($contrasena) > 4096) {

    http_response_code(400);

    responder(false, 'La contraseña no es válida.');
}

// Conexión a la base de datos
require_once __DIR__ . '/../config/conexion.php';

try {

    // Buscar al usuario por su correo
    $sql = "SELECT
                id_usuario,
                nombre_completo,
                correo,
                telefono,
                contrasena_hash,
                proveedor,
                rol,
                activo
            FROM usuarios
            WHERE correo = :correo
            LIMIT 1";

    $consulta = $pdo->prepare($sql);

    $consulta->execute([
        ':correo' => $correo
    ]);

    $usuario = $consulta->fetch();

    // Verificar que el usuario exista
    if (!$usuario) {

        http_response_code(401);

        responder(false, 'Correo o contraseña incorrectos.');
    }

    // Validar que la cuenta permita el acceso con contraseña
    if (
        $usuario['proveedor'] !== 'local' ||
        empty($usuario['contrasena_hash'])
    ) {

        http_response_code(401);

        responder(false, 'Correo o contraseña incorrectos.');
    }

    // Verificar la contraseña
    if (!password_verify($contrasena, $usuario['contrasena_hash'])) {

        http_response_code(401);

        responder(false, 'Correo o contraseña incorrectos.');
    }

    // Verificar que la cuenta esté activa
    if ((int) $usuario['activo'] !== 1) {

        http_response_code(403);

        responder(false, 'Tu cuenta se encuentra desactivada.');
    }

    // Iniciar una sesión segura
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

    // Regenerar el identificador de la sesión
    if (!session_regenerate_id(true)) {

        session_write_close();

        http_response_code(500);

        responder(false, 'No fue posible iniciar la sesión.');
    }

    // Guardar los datos necesarios en la sesión
    $_SESSION = [];

    $_SESSION['id_usuario'] = (int) $usuario['id_usuario'];
    $_SESSION['rol'] = $usuario['rol'];
    $_SESSION['inicio_sesion'] = time();

    session_write_close();

    // Preparar los datos de la respuesta
    $data = [
        'id_usuario' => (int) $usuario['id_usuario'],
        'nombre_completo' => $usuario['nombre_completo'],
        'correo' => $usuario['correo'],
        'telefono' => $usuario['telefono'],
        'rol' => $usuario['rol']
    ];

    // Inicio de sesión correcto
    http_response_code(200);

    responder(true, 'Inicio de sesión correcto.', $data);

} catch (PDOException $e) {

    error_log('Error al iniciar sesión: ' . $e->getMessage());

    http_response_code(500);

    responder(false, 'Ocurrió un error al iniciar sesión.');
}