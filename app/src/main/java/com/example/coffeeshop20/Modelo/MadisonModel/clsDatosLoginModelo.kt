package com.example.coffeeshop20.Modelo.MadisonModel

import kotlinx.serialization.Serializable

// Datos para iniciar sesión
@Serializable
data class clsDatosLoginModelo(
    val correo: String,
    val contrasena: String
)

// Petición para cerrar sesión
@Serializable
class clsDatosCerrarSesion