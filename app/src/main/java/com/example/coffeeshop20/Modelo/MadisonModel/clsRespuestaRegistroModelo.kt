package com.example.coffeeshop20.Modelo.MadisonModel

import kotlinx.serialization.Serializable

// Respuesta de la API
@Serializable
data class clsRespuestaRegistroModelo(
    val status: Boolean,
    val message: String,
    val data: clsUsuarioLoginModelo? = null
)