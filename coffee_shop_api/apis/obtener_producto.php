<?php
// obtener_producto.php?id_producto=1&id_usuario=1
// Pantalla de detalle: datos del producto + sus opciones de personalización
// (Tamaño, Leche, Extra o Preparación, según el producto).
header("Content-Type: application/json; charset=UTF-8");
require_once "config/conexion.php";

$id_producto = isset($_GET['id_producto']) ? intval($_GET['id_producto']) : 0;
$id_usuario  = isset($_GET['id_usuario']) ? intval($_GET['id_usuario']) : 0;

if ($id_producto <= 0) {
    header("HTTP/1.1 400 Bad Request");
    echo json_encode(["error" => "Falta el id_producto"]);
    exit;
}

try {
    $stmt = $pdo->prepare("SELECT p.id_producto, p.id_categoria, p.nombre, p.descripcion, p.precio, p.imagen_url,
                                  (f.id_producto IS NOT NULL) AS es_favorito
                           FROM productos p
                           LEFT JOIN favoritos f ON f.id_producto = p.id_producto AND f.id_usuario = ?
                           WHERE p.id_producto = ? AND p.disponible = 1");
    $stmt->execute([$id_usuario, $id_producto]);
    $producto = $stmt->fetch();

    if (!$producto) {
        header("HTTP/1.1 404 Not Found");
        echo json_encode(["error" => "Producto no encontrado"]);
        exit;
    }

    // Opciones que se pueden elegir para este producto
    $stmt = $pdo->prepare("SELECT o.id_opcion, o.tipo, o.nombre, o.precio_extra
                           FROM producto_opciones po
                           JOIN opciones o ON o.id_opcion = po.id_opcion
                           WHERE po.id_producto = ?
                           ORDER BY o.tipo ASC, o.id_opcion ASC");
    $stmt->execute([$id_producto]);
    $opciones = $stmt->fetchAll();

    foreach ($opciones as &$o) {
        $o['id_opcion']    = (int)$o['id_opcion'];
        $o['precio_extra'] = (float)$o['precio_extra'];
    }
    unset($o);

    // Casteamos los tipos para que coincidan con la data class dataProductoDetalle de Kotlin
    $producto['id_producto']  = (int)$producto['id_producto'];
    $producto['id_categoria'] = (int)$producto['id_categoria'];
    $producto['precio']       = (float)$producto['precio'];
    $producto['es_favorito']  = (bool)$producto['es_favorito'];
    // La ruta de la foto puede tener espacios ("cafes calientes/cappuccino clasico.jpg"): se codifica para la URL
    $producto['imagen_url']   = str_replace('%2F', '/', rawurlencode($producto['imagen_url']));
    $producto['opciones']     = $opciones;

    echo json_encode($producto);

} catch (Exception $e) {
    header("HTTP/1.1 500 Internal Server Error");
    echo json_encode(["error" => "Error al obtener el producto: " . $e->getMessage()]);
}
?>
