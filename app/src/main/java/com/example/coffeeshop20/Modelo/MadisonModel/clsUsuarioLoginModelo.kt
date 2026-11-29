package com.example.coffeeshop20.Modelo.MadisonModel

import kotlinx.serialization.Serializable

// Datos del usuario
@Serializable
data class clsUsuarioLoginModelo(
    val id_usuario: Int,
    val nombre_completo: String,
    val correo: String,
    val telefono: String?,
    val rol: String
)