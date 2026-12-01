<?php
// crear_pedido.php  (POST: id_usuario, tipo_entrega, direccion, referencias)
// "Confirmar pedido": convierte el carrito en un pedido y vacía el carrito.
//   tipo_entrega = en_cafeteria  -> pago en efectivo al recoger
//   tipo_entrega = domicilio     -> pago en efectivo al recibir (requiere direccion)
// Los precios y totales se calculan aquí desde la BD, nunca se confía en lo que mande la app.
header("Content-Type: application/json; charset=UTF-8");
require_once "config/conexion.php";
require_once "config/carrito_helper.php";

$id_usuario   = isset($_POST['id_usuario']) ? intval($_POST['id_usuario']) : 0;
$tipo_entrega = isset($_POST['tipo_entrega']) ? trim($_POST['tipo_entrega']) : "";
$direccion    = isset($_POST['direccion']) ? trim($_POST['direccion']) : "";
$referencias  = isset($_POST['referencias']) ? trim($_POST['referencias']) : "";

function responder_error($codigo, $texto, $mensaje) {
    header("HTTP/1.1 $codigo $texto");
    echo json_encode(["error" => $mensaje]);
    exit;
}

if ($id_usuario <= 0) {
    responder_error(400, "Bad Request", "Falta el id_usuario");
}
if ($tipo_entrega !== 'en_cafeteria' && $tipo_entrega !== 'domicilio') {
    responder_error(400, "Bad Request", "tipo_entrega debe ser en_cafeteria o domicilio");
}
if ($tipo_entrega === 'domicilio' && $direccion === "") {
    responder_error(400, "Bad Request", "Escribe tu dirección de entrega");
}

try {
    $pdo->beginTransaction();

    $items = obtener_items_carrito($pdo, $id_usuario);
    if (count($items) === 0) {
        $pdo->rollBack();
        responder_error(400, "Bad Request", "Tu carrito está vacío");
    }
    list($subtotal, $impuestos, $total) = calcular_totales($items);

    // Dirección (solo si es entrega a domicilio). LEFT(...) recorta a lo que cabe en la columna.
    $id_direccion = null;
    if ($tipo_entrega === 'domicilio') {
        $stmt = $pdo->prepare("INSERT INTO direcciones (id_usuario, alias, direccion, referencias, es_principal)
                               VALUES (?, 'Casa', LEFT(?, 200), NULLIF(LEFT(?, 200), ''), 0)");
        $stmt->execute([$id_usuario, $direccion, $referencias]);
        $id_direccion = (int)$pdo->lastInsertId();
    }

    // La tabla pedidos exige que el método de pago coincida con el tipo de entrega
    $metodo_pago = ($tipo_entrega === 'domicilio') ? 'efectivo_domicilio' : 'efectivo_cafeteria';

    $stmt = $pdo->prepare("INSERT INTO pedidos (id_usuario, tipo_entrega, metodo_pago, id_direccion, subtotal, impuestos, total)
                           VALUES (?, ?, ?, ?, ?, ?, ?)");
    $stmt->execute([$id_usuario, $tipo_entrega, $metodo_pago, $id_direccion, $subtotal, $impuestos, $total]);
    $id_pedido = (int)$pdo->lastInsertId();

    // Detalle del pedido (con el nombre y precio de ese momento) y sus opciones
    $stmtDetalle = $pdo->prepare("INSERT INTO pedido_detalle (id_pedido, id_producto, nombre_producto, precio_unitario, cantidad, subtotal)
                                  VALUES (?, ?, ?, ?, ?, ?)");
    $stmtOpcion  = $pdo->prepare("INSERT INTO pedido_detalle_opciones (id_detalle, id_opcion, precio_extra) VALUES (?, ?, ?)");

    $lineas = [];
    foreach ($items as $it) {
        $stmtDetalle->execute([$id_pedido, $it['id_producto'], $it['nombre'], $it['precio_unitario'], $it['cantidad'], $it['precio_total']]);
        $id_detalle = (int)$pdo->lastInsertId();

        foreach ($it['opciones_detalle'] as $o) {
            $stmtOpcion->execute([$id_detalle, $o['id_opcion'], $o['precio_extra']]);
        }
        $lineas[] = $it['cantidad'] . " " . $it['nombre'];
    }

    // Vaciar el carrito (carrito_item_opciones se borra solo por el ON DELETE CASCADE)
    $stmt = $pdo->prepare("DELETE FROM carrito_items WHERE id_usuario = ?");
    $stmt->execute([$id_usuario]);

    $pdo->commit();

    echo json_encode([
        "id_pedido"    => $id_pedido,
        "tipo_entrega" => $tipo_entrega,
        "total"        => (float)$total,
        "lineas"       => $lineas
    ]);

} catch (Exception $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    responder_error(500, "Internal Server Error", "Error al crear el pedido: " . $e->getMessage());
}
?>
