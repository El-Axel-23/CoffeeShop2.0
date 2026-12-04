<?php
// obtener_pedidos.php?id_usuario=1
// Pantalla "Mis pedidos": lista los pedidos del usuario, del más reciente al más antiguo.
// Cada pedido trae: número, fecha (DD/MM/AAAA), resumen de productos, total y estado.
header("Content-Type: application/json; charset=UTF-8");
require_once "config/conexion.php";

$id_usuario = isset($_GET['id_usuario']) ? intval($_GET['id_usuario']) : 0;

try {
    // El subquery arma el texto "1 Cappuccino Clásico, 1 Croissant de Mantequilla"
    $sql = "SELECT p.id_pedido,
                   DATE_FORMAT(p.fecha, '%d/%m/%Y') AS fecha,
                   p.total,
                   p.estado,
                   (SELECT GROUP_CONCAT(CONCAT(d.cantidad, ' ', d.nombre_producto)
                                        ORDER BY d.id_detalle SEPARATOR ', ')
                    FROM pedido_detalle d
                    WHERE d.id_pedido = p.id_pedido) AS resumen
            FROM pedidos p
            WHERE p.id_usuario = ?
            ORDER BY p.fecha DESC, p.id_pedido DESC";

    $stmt = $pdo->prepare($sql);
    $stmt->execute([$id_usuario]);
    $pedidos = $stmt->fetchAll();

    // Casteamos los tipos para que coincidan con la data class dataPedido de Kotlin
    foreach ($pedidos as &$p) {
        $p['id_pedido'] = (int)$p['id_pedido'];
        $p['total']     = (float)$p['total'];
        $p['resumen']   = $p['resumen'] === null ? "" : $p['resumen'];
    }

    echo json_encode($pedidos);

} catch (Exception $e) {
    header("HTTP/1.1 500 Internal Server Error");
    echo json_encode(["error" => "Error al obtener pedidos: " . $e->getMessage()]);
}
?>
