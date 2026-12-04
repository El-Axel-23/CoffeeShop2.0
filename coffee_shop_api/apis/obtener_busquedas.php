<?php
// obtener_busquedas.php?id_usuario=1
// Devuelve las 3 búsquedas recientes del usuario y los 3 términos más populares de todos.
header("Content-Type: application/json; charset=UTF-8");
require_once "config/conexion.php";

$id_usuario = isset($_GET['id_usuario']) ? intval($_GET['id_usuario']) : 0;

try {
    $stmt = $pdo->prepare("SELECT termino FROM busquedas
                           WHERE id_usuario = ?
                           GROUP BY termino
                           ORDER BY MAX(fecha) DESC, MAX(id_busqueda) DESC
                           LIMIT 3");
    $stmt->execute([$id_usuario]);
    $recientes = $stmt->fetchAll(PDO::FETCH_COLUMN);

    $stmt = $pdo->query("SELECT termino FROM busquedas
                         GROUP BY termino
                         ORDER BY COUNT(*) DESC, termino ASC
                         LIMIT 3");
    $populares = $stmt->fetchAll(PDO::FETCH_COLUMN);

    echo json_encode(["recientes" => $recientes, "populares" => $populares]);

} catch (Exception $e) {
    header("HTTP/1.1 500 Internal Server Error");
    echo json_encode(["error" => "Error al obtener búsquedas: " . $e->getMessage()]);
}
?>
