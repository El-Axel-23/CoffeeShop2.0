<?php
// agregar_carrito.php  (POST)
//   id_usuario, id_producto  -> obligatorios
//   cantidad                 -> opcional (1 por defecto)
//   opciones                 -> opcional: ids de las opciones elegidas separados por coma, ej. "1,6"
// "AGREGAR AL CARRITO" del detalle. Si ya hay en el carrito el mismo producto con EXACTAMENTE
// las mismas opciones, suma la cantidad; si no, crea una línea nueva.
// Devuelve el total de piezas del carrito (el numerito).
header("Content-Type: application/json; charset=UTF-8");
require_once "config/conexion.php";

$id_usuario   = isset($_POST['id_usuario']) ? intval($_POST['id_usuario']) : 0;
$id_producto  = isset($_POST['id_producto']) ? intval($_POST['id_producto']) : 0;
$cantidad     = isset($_POST['cantidad']) ? intval($_POST['cantidad']) : 1;
$opciones_txt = isset($_POST['opciones']) ? trim($_POST['opciones']) : "";

function responder_error($codigo, $texto, $mensaje) {
    header("HTTP/1.1 $codigo $texto");
    echo json_encode(["error" => $mensaje]);
    exit;
}

if ($id_usuario <= 0 || $id_producto <= 0) {
    responder_error(400, "Bad Request", "Faltan datos: id_usuario e id_producto son obligatorios");
}
if ($cantidad < 1 || $cantidad > 99) {
    responder_error(400, "Bad Request", "La cantidad debe estar entre 1 y 99");
}

// "1,6" -> [1, 6]  (sin repetidos)
$ids = [];
foreach (explode(",", $opciones_txt) as $token) {
    $token = trim($token);
    if ($token === "") continue;
    if (!ctype_digit($token)) {
        responder_error(400, "Bad Request", "El formato de las opciones no es válido");
    }
    $ids[intval($token)] = intval($token);
}
$ids = array_values($ids);
$total_opciones = count($ids);
$marcas = $total_opciones > 0 ? implode(",", array_fill(0, $total_opciones, "?")) : "";

try {
    $pdo->beginTransaction();

    // El producto debe existir y estar disponible
    $stmt = $pdo->prepare("SELECT 1 FROM productos WHERE id_producto = ? AND disponible = 1");
    $stmt->execute([$id_producto]);
    if (!$stmt->fetch()) {
        $pdo->rollBack();
        responder_error(404, "Not Found", "Producto no encontrado");
    }

    // Las opciones deben pertenecer a ese producto, y solo se puede elegir una por tipo (excepto extras)
    if ($total_opciones > 0) {
        $stmt = $pdo->prepare("SELECT o.id_opcion, o.tipo
                               FROM producto_opciones po
                               JOIN opciones o ON o.id_opcion = po.id_opcion
                               WHERE po.id_producto = ? AND o.id_opcion IN ($marcas)");
        $stmt->execute(array_merge([$id_producto], $ids));
        $validas = $stmt->fetchAll();

        if (count($validas) !== $total_opciones) {
            $pdo->rollBack();
            responder_error(400, "Bad Request", "Alguna opción no es válida para este producto");
        }

        $por_tipo = [];
        foreach ($validas as $o) {
            $por_tipo[$o['tipo']] = (isset($por_tipo[$o['tipo']]) ? $por_tipo[$o['tipo']] : 0) + 1;
        }
        foreach ($por_tipo as $tipo => $n) {
            if ($tipo !== 'extra' && $n > 1) {
                $pdo->rollBack();
                responder_error(400, "Bad Request", "Solo puedes elegir una opción de tipo " . $tipo);
            }
        }
    }

    // ¿Ya existe una línea con el mismo producto y exactamente las mismas opciones?
    $sql = "SELECT i.id_item FROM carrito_items i
            WHERE i.id_usuario = ? AND i.id_producto = ?
              AND (SELECT COUNT(*) FROM carrito_item_opciones o WHERE o.id_item = i.id_item) = ?";
    $params = [$id_usuario, $id_producto, $total_opciones];
    if ($total_opciones > 0) {
        $sql .= " AND (SELECT COUNT(*) FROM carrito_item_opciones o
                       WHERE o.id_item = i.id_item AND o.id_opcion IN ($marcas)) = ?";
        $params = array_merge($params, $ids, [$total_opciones]);
    }
    $sql .= " LIMIT 1";
    $stmt = $pdo->prepare($sql);
    $stmt->execute($params);
    $item = $stmt->fetch();

    if ($item) {
        $stmt = $pdo->prepare("UPDATE carrito_items SET cantidad = LEAST(cantidad + ?, 99) WHERE id_item = ?");
        $stmt->execute([$cantidad, $item['id_item']]);
    } else {
        $stmt = $pdo->prepare("INSERT INTO carrito_items (id_usuario, id_producto, cantidad) VALUES (?, ?, ?)");
        $stmt->execute([$id_usuario, $id_producto, $cantidad]);
        $id_item = (int)$pdo->lastInsertId();

        $stmt = $pdo->prepare("INSERT INTO carrito_item_opciones (id_item, id_opcion) VALUES (?, ?)");
        foreach ($ids as $id_opcion) {
            $stmt->execute([$id_item, $id_opcion]);
        }
    }

    $pdo->commit();

    $stmt = $pdo->prepare("SELECT COALESCE(SUM(cantidad), 0) FROM carrito_items WHERE id_usuario = ?");
    $stmt->execute([$id_usuario]);
    echo json_encode(["cantidad_total" => (int)$stmt->fetchColumn()]);

} catch (Exception $e) {
    if ($pdo->inTransaction()) {
        $pdo->rollBack();
    }
    responder_error(500, "Internal Server Error", "Error al agregar al carrito: " . $e->getMessage());
}
?>
