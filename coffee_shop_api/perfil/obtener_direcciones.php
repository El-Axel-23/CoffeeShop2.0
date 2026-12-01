<?php

include("../config/conexion.php");
include("../config/respuesta.php");

$id_usuario = 1; // ID de usuario temporal para las pruebas

$sql = "SELECT id_direccion, alias, direccion, referencias, es_principal FROM direcciones WHERE id_usuario = ? ORDER BY es_principal DESC, id_direccion DESC";
$stmt = $pdo->prepare($sql);
$stmt->execute([$id_usuario]);
$direcciones = $stmt->fetchAll(PDO::FETCH_ASSOC);
responder("success", "Direcciones obtenidas correctamente", $direcciones);

?>
