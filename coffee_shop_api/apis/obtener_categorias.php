<?php
// obtener_categorias.php
// Llena los chips del menú (Cafés calientes, Fríos, Frappés...). El chip "Todos" lo agrega la app.
header("Content-Type: application/json; charset=UTF-8");
require_once "config/conexion.php";

try {
    $stmt = $pdo->query("SELECT id_categoria, nombre FROM categorias ORDER BY orden ASC");
    $categorias = $stmt->fetchAll();

    foreach ($categorias as &$c) {
        $c['id_categoria'] = (int)$c['id_categoria'];
    }

    echo json_encode($categorias);

} catch (Exception $e) {
    header("HTTP/1.1 500 Internal Server Error");
    echo json_encode(["error" => "Error al obtener categorías: " . $e->getMessage()]);
}
?>
