<?php

require_once __DIR__ . '/../config/respuesta.php';

// Validar método
if ($_SERVER['REQUEST_METHOD'] !== 'GET') {
    header('Allow: GET');
    http_response_code(405);
    responder(false, 'Solo se permite GET.');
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

    // Obtener productos favoritos
    $consulta = $pdo->prepare(
        "SELECT
            p.id_producto,
            p.id_categoria,
            p.nombre,
            p.descripcion,
            p.precio,
            p.imagen_url,
            p.disponible,
            f.fecha
         FROM favoritos f
         INNER JOIN productos p
            ON f.id_producto = p.id_producto
         WHERE f.id_usuario = ?
         ORDER BY f.fecha DESC, p.id_producto ASC"
    );

    $consulta->execute([$id_usuario]);

    $favoritos = $consulta->fetchAll(PDO::FETCH_ASSOC);

    // Convertir datos numéricos
    foreach ($favoritos as $i => $producto) {
        $favoritos[$i]['id_producto'] = (int) $producto['id_producto'];
        $favoritos[$i]['id_categoria'] = (int) $producto['id_categoria'];
        $favoritos[$i]['precio'] = (float) $producto['precio'];
        $favoritos[$i]['disponible'] = (int) $producto['disponible'];
    }

    responder(true, 'Favoritos obtenidos correctamente.', [
        'total' => count($favoritos),
        'favoritos' => $favoritos
    ]);

} catch (Throwable $e) {
    error_log('Error al obtener favoritos: ' . $e->getMessage());
    http_response_code(500);
    responder(false, 'No se pudieron obtener los favoritos.');
}