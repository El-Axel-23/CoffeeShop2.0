<?php
// alternar_favorito.php  (POST: id_usuario, id_producto)
// Si el producto ya es favorito lo quita, si no lo agrega. Devuelve el estado final.
header("Content-Type: application/json; charset=UTF-8");
require_once "config/conexion.php";

$id_usuario  = isset($_POST['id_usuario']) ? intval($_POST['id_usuario']) : 0;
$id_producto = isset($_POST['id_producto']) ? intval($_POST['id_producto']) : 0;

if ($id_usuario <= 0 || $id_producto <= 0) {
    header("HTTP/1.1 400 Bad Request");
    echo json_encode(["error" => "Faltan datos: id_usuario e id_producto son obligatorios"]);
    exit;
}

try {
    $stmt = $pdo->prepare("SELECT 1 FROM favoritos WHERE id_usuario = ? AND id_producto = ?");
    $stmt->execute([$id_usuario, $id_producto]);

    if ($stmt->fetch()) {
        $stmt = $pdo->prepare("DELETE FROM favoritos WHERE id_usuario = ? AND id_producto = ?");
        $stmt->execute([$id_usuario, $id_producto]);
        $es_favorito = false;
    } else {
        $stmt = $pdo->prepare("INSERT INTO favoritos (id_usuario, id_producto) VALUES (?, ?)");
        $stmt->execute([$id_usuario, $id_producto]);
        $es_favorito = true;
    }

    echo json_encode(["es_favorito" => $es_favorito]);

} catch (Exception $e) {
    header("HTTP/1.1 500 Internal Server Error");
    echo json_encode(["error" => "Error al actualizar favorito: " . $e->getMessage()]);
}
?>
