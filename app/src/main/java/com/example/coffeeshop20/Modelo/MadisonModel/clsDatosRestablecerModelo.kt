package com.example.coffeeshop20.Modelo.MadisonModel

import kotlinx.serialization.Serializable

// Datos que recibe la API
@Serializable
data class clsDatosRestablecerModelo(
    val token: String,
    val nueva_contrasena: String,
    val confirmar_contrasena: String
)