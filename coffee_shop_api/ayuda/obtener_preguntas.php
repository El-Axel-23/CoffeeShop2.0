<?php

require_once("../config/conexion.php");
require_once("../config/respuesta.php");

try {

    $sql = "SELECT id_pregunta, pregunta, respuesta FROM preguntas_frecuentes ORDER BY orden ASC";
    $resultado = $pdo->query($sql);
    $preguntas = $resultado->fetchAll(PDO::FETCH_ASSOC);
    responder("success", "Preguntas frecuentes obtenidas correctamente", $preguntas);

} catch (PDOException $e) {

    error_log("Error al obtener preguntas: " . $e->getMessage());
    responder("error", "No se pudieron obtener las preguntas frecuentes", null);

}
?>
