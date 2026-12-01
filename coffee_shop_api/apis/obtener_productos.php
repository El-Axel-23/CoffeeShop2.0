<?php
// obtener_productos.php
// Parámetros (todos opcionales):
//   categoria_id -> si es > 0 filtra por categoría, si no devuelve todos
//   buscar       -> texto para buscar en el nombre del producto
//   id_usuario   -> para marcar cuáles productos son favoritos de ese usuario
header("Content-Type: application/json; charset=UTF-8");
require_once "config/conexion.php";

$categoria_id = isset($_GET['categoria_id']) ? intval($_GET['categoria_id']) : 0;
$buscar       = isset($_GET['buscar']) ? trim($_GET['buscar']) : "";
$id_usuario   = isset($_GET['id_usuario']) ? intval($_GET['id_usuario']) : 0;

try {
    $sql = "SELECT p.id_producto, p.id_categoria, p.nombre, p.descripcion, p.precio, p.imagen_url,
                   (f.id_producto IS NOT NULL) AS es_favorito
            FROM productos p
            LEFT JOIN favoritos f ON f.id_producto = p.id_producto AND f.id_usuario = ?
            WHERE p.disponible = 1";
    $params = [$id_usuario];

    if ($categoria_id > 0) {
        $sql .= " AND p.id_categoria = ?";
        $params[] = $categoria_id;
    }

    if ($buscar !== "") {
        $sql .= " AND p.nombre LIKE ?";
        $params[] = "%" . $buscar . "%";
    }

    $sql .= " ORDER BY p.id_categoria ASC, p.id_producto ASC";

    $stmt = $pdo->prepare($sql);
    $stmt->execute($params);
    $productos = $stmt->fetchAll();

    // Casteamos los tipos para que coincidan con la data class dataProducto de Kotlin
    foreach ($productos as &$p) {
        $p['id_producto']  = (int)$p['id_producto'];
        $p['id_categoria'] = (int)$p['id_categoria'];
        $p['precio']       = (float)$p['precio'];
        $p['es_favorito']  = (bool)$p['es_favorito'];
        // La ruta de la foto puede tener espacios ("cafes calientes/cappuccino clasico.jpg"): se codifica para la URL
        $p['imagen_url']   = str_replace('%2F', '/', rawurlencode($p['imagen_url']));
    }

    echo json_encode($productos);

} catch (Exception $e) {
    header("HTTP/1.1 500 Internal Server Error");
    echo json_encode(["error" => "Error al obtener productos: " . $e->getMessage()]);
}
?>
