<?php
// obtener_carrito.php?id_usuario=1
// Pantalla "Mi Carrito": productos con su personalización y el "Resumen de Costos".
header("Content-Type: application/json; charset=UTF-8");
require_once "config/conexion.php";
require_once "config/carrito_helper.php";

$id_usuario = isset($_GET['id_usuario']) ? intval($_GET['id_usuario']) : 0;

try {
    $items = obtener_items_carrito($pdo, $id_usuario);
    list($subtotal, $impuestos, $total) = calcular_totales($items);

    $salida = [];
    $cantidad_total = 0;
    foreach ($items as $it) {
        $cantidad_total += $it['cantidad'];
        $salida[] = [
            "id_item"      => (int)$it['id_item'],
            "id_producto"  => (int)$it['id_producto'],
            "nombre"       => $it['nombre'],
            // La ruta de la foto puede tener espacios: se codifica para la URL
            "imagen_url"   => str_replace('%2F', '/', rawurlencode($it['imagen_url'])),
            "cantidad"     => $it['cantidad'],
            "opciones"     => $it['opciones'],
            "precio_total" => (float)$it['precio_total']
        ];
    }

    echo json_encode([
        "items"          => $salida,
        "cantidad_total" => $cantidad_total,
        "subtotal"       => (float)$subtotal,
        "impuestos"      => (float)$impuestos,
        "total"          => (float)$total
    ]);

} catch (Exception $e) {
    header("HTTP/1.1 500 Internal Server Error");
    echo json_encode(["error" => "Error al obtener el carrito: " . $e->getMessage()]);
}
?>
