<?php
// contar_carrito.php?id_usuario=1
// Total de piezas en el carrito (el numerito rojo/café del ícono del carrito).
header("Content-Type: application/json; charset=UTF-8");
require_once "config/conexion.php";

$id_usuario = isset($_GET['id_usuario']) ? intval($_GET['id_usuario']) : 0;

try {
    $stmt = $pdo->prepare("SELECT COALESCE(SUM(cantidad), 0) FROM carrito_items WHERE id_usuario = ?");
    $stmt->execute([$id_usuario]);

    echo json_encode(["cantidad_total" => (int)$stmt->fetchColumn()]);

} catch (Exception $e) {
    header("HTTP/1.1 500 Internal Server Error");
    echo json_encode(["error" => "Error al contar el carrito: " . $e->getMessage()]);
}
?>
