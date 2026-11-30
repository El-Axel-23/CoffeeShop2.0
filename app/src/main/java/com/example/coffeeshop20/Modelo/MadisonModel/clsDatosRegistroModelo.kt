package com.example.coffeeshop20.Modelo.MadisonModel

import kotlinx.serialization.Serializable

// Datos que recibe la API
@Serializable
data class clsDatosRegistroModelo(
    val nombre_completo: String,
    val correo: String,
    val contrasena: String,
    val acepto_terminos: Boolean,
    val telefono: String? = null
)