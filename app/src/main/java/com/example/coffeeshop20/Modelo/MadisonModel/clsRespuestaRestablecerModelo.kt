package com.example.coffeeshop20.Modelo.MadisonModel

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

// Respuesta de la API
@Serializable
data class clsRespuestaRestablecerModelo(
    val status: Boolean,
    val message: String,
    val data: JsonElement? = null
)