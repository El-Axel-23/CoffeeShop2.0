<?php

require_once __DIR__ . '/../config/respuesta.php';

header('Cache-Control: no-store');

// Validar método
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    header('Allow: POST');
    http_response_code(405);
    responder(false, 'Solo se permite el método POST.');
}

// Validar contenido JSON
$tipo = explode(';', $_SERVER['CONTENT_TYPE'] ?? '')[0];

if (strtolower(trim($tipo)) !== 'application/json') {
    http_response_code(415);
    responder(false, 'Solo se permite el formato JSON.');
}

try {

    // Recuperar sesión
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

    // Limpiar datos de sesión
    $_SESSION = [];

    $nombre = session_name();
    $parametros = session_get_cookie_params();

    // Destruir sesión
    if (!session_destroy()) {
        http_response_code(500);
        responder(false, 'No fue posible cerrar la sesión.');
    }

    // Eliminar cookie
    if (ini_get('session.use_cookies')) {

        if (!setcookie($nombre, '', [
            'expires' => time() - 3600,
            'path' => $parametros['path'],
            'domain' => $parametros['domain'],
            'secure' => $parametros['secure'],
            'httponly' => $parametros['httponly'],
            'samesite' => 'Lax'
        ])) {
            http_response_code(500);
            responder(false, 'No fue posible eliminar la cookie de sesión.');
        }
    }

    responder(true, 'Sesión cerrada correctamente.');

} catch (Throwable $e) {
    error_log('Error al cerrar sesión: ' . $e->getMessage());
    http_response_code(500);
    responder(false, 'Ocurrió un error al cerrar la sesión.');
}