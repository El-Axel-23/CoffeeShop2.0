<?php

require_once("../config/conexion.php");
require_once("../config/respuesta.php");

try {

    $sql = "SELECT nombre, direccion, latitud, longitud, telefono, correo, dias_atencion, hora_apertura, hora_cierre FROM cafeteria_info";
    $resultado = $pdo->query($sql);
    $ubicaciones = $resultado->fetchAll(PDO::FETCH_ASSOC);
    responder("success", "Informacion de la cafeteria obtenida correctamente", $ubicaciones);

} catch (PDOException $e) {

    error_log("Error al obtener ubicacion: " . $e->getMessage());
    responder("error", "No se pudo obtener la ubicacion", null);

}

?>
