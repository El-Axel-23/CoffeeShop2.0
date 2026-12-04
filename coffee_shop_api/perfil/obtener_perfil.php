<?php

include("../config/conexion.php");
include("../config/respuesta.php");

$id_usuario = 1; // Utilizo este numero para realizar pruebas

$sql = "SELECT id_usuario, nombre_completo, correo, telefono FROM usuarios WHERE id_usuario = ?";
$stmt = $pdo->prepare($sql);
$stmt->execute([$id_usuario]);
$usuario = $stmt->fetch(PDO::FETCH_ASSOC);

if (!$usuario) {
    responder("error", "No se encontro el usuario", null);
}
responder("success", "Perfil obtenido correctamente", $usuario);

?>
