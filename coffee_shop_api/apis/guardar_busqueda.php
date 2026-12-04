<?php
// guardar_busqueda.php  (POST: id_usuario, termino)
header("Content-Type: application/json; charset=UTF-8");
require_once "config/conexion.php";

$id_usuario = isset($_POST['id_usuario']) ? intval($_POST['id_usuario']) : 0;
$termino    = isset($_POST['termino']) ? trim($_POST['termino']) : "";

if ($id_usuario <= 0 || $termino === "") {
    header("HTTP/1.1 400 Bad Request");
    echo json_encode(["error" => "Faltan datos: id_usuario y termino son obligatorios"]);
    exit;
}

try {
    // LEFT(..., 60) recorta a 60 caracteres porque la columna es VARCHAR(60)
    $stmt = $pdo->prepare("INSERT INTO busquedas (id_usuario, termino) VALUES (?, LEFT(?, 60))");
    $stmt->execute([$id_usuario, $termino]);

    echo json_encode(["ok" => true]);

} catch (Exception $e) {
    header("HTTP/1.1 500 Internal Server Error");
    echo json_encode(["error" => "Error al guardar la búsqueda: " . $e->getMessage()]);
}
?>
