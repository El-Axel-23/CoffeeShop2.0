package com.example.coffeeshop20.Modelo.MadisonModel

import kotlinx.serialization.Serializable


// Datos que recibe la API
@Serializable
data class clsDatosLoginModelo(
    val correo: String,
    val contrasena: String
)