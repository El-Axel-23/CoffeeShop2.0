<?php

require_once __DIR__ . '/../config/respuesta.php';

header('Cache-Control: no-store');

// Validar el método de la petición
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {

    header('Allow: POST');
    http_response_code(405);

    responder(false, 'Solo se permite el método POST.');
}

// Validar el tipo de contenido
$contenido = $_SERVER['CONTENT_TYPE'] ?? '';

$tipo = strtolower(trim(explode(';', $contenido)[0]));

if ($tipo !== 'application/json') {

    http_response_code(415);

    responder(false, 'Solo se permite el formato JSON.');
}

try {

    // Recuperar la sesión del usuario
    if (!session_start([
        'use_strict_mode' => true,
        'use_only_cookies' => true,
        'cookie_httponly' => true,
        'cookie_secure' => true,
        'cookie_samesite' => 'Lax'
    ])) {

        http_response_code(500);

        responder(false, 'No fue posible recuperar la sesión.');
    }

    // Eliminar los datos almacenados en la sesión
    $_SESSION = [];

    // Obtener los datos de la cookie
    $nombre_cookie = session_name();
    $parametros = session_get_cookie_params();

    // Destruir la sesión en el servidor
    if (!session_destroy()) {

        http_response_code(500);

        responder(false, 'No fue posible cerrar la sesión.');
    }

    // Eliminar la cookie de sesión
    if (ini_get('session.use_cookies')) {

        $eliminada = setcookie(
            $nombre_cookie,
            '',
            [
                'expires' => time() - 3600,
                'path' => $parametros['path'],
                'domain' => $parametros['domain'],
                'secure' => $parametros['secure'],
                'httponly' => $parametros['httponly'],
                'samesite' => 'Lax'
            ]
        );

        if (!$eliminada) {

            http_response_code(500);

            responder(false, 'No fue posible eliminar la cookie de sesión.');
        }
    }

    // Cierre de sesión correcto
    http_response_code(200);

    responder(true, 'Sesión cerrada correctamente.');

} catch (Throwable $e) {

    // Registrar el error internamente
    error_log('Error al cerrar sesión: ' . $e->getMessage());

    http_response_code(500);

    responder(false, 'Ocurrió un error al cerrar la sesión.');
}