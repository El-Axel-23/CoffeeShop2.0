<?php

require_once __DIR__ . '/../config/respuesta.php';

// Validar método
if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    header('Allow: POST');
    http_response_code(405);
    responder(false, 'Solo se permite POST.');
}

// Iniciar sesión
session_start([
    'use_strict_mode' => true,
    'use_only_cookies' => true,
    'cookie_httponly' => true,
    'cookie_secure' => true,
    'cookie_samesite' => 'Lax',
    'read_and_close' => true
]);

header('Cache-Control: no-store');

$id_usuario = (int) ($_SESSION['id_usuario'] ?? 0);

if ($id_usuario <= 0) {
    http_response_code(401);
    responder(false, 'Debes iniciar sesión.');
}

// Validar contenido JSON
$tipo = explode(';', $_SERVER['CONTENT_TYPE'] ?? '')[0];

if (strtolower(trim($tipo)) !== 'application/json') {
    http_response_code(415);
    responder(false, 'Solo se permite contenido JSON.');
}

// Obtener los datos
$datos = json_decode(file_get_contents('php://input'), true);
$id_producto = $datos['id_producto'] ?? null;

// Validar producto
if (!is_int($id_producto) || $id_producto <= 0 || $id_producto > 2147483647) {
    http_response_code(400);
    responder(false, 'El producto no es válido.');
}

require_once __DIR__ . '/../config/conexion.php';

try {

    // Verificar usuario activo
    $consulta = $pdo->prepare(
        "SELECT id_usuario FROM usuarios
         WHERE id_usuario = ? AND activo = 1"
    );

    $consulta->execute([$id_usuario]);

    if (!$consulta->fetchColumn()) {
        http_response_code(401);
        responder(false, 'La sesión no es válida.');
    }

    // Verificar producto disponible
    $consulta = $pdo->prepare(
        "SELECT id_producto FROM productos
         WHERE id_producto = ? AND disponible = 1"
    );

    $consulta->execute([$id_producto]);

    if (!$consulta->fetchColumn()) {
        http_response_code(404);
        responder(false, 'Producto no disponible.');
    }

    // Agregar favorito sin duplicados
    $consulta = $pdo->prepare(
        "INSERT INTO favoritos (id_usuario, id_producto)
         VALUES (?, ?)
         ON DUPLICATE KEY UPDATE fecha = fecha"
    );

    $consulta->execute([$id_usuario, $id_producto]);

    responder(true, 'Producto guardado en favoritos.', [
        'es_favorito' => true
    ]);

} catch (Throwable $e) {
    error_log('Error al agregar favorito: ' . $e->getMessage());
    http_response_code(500);
    responder(false, 'No se pudo agregar el producto.');
}