package com.example.coffeeshop20.Modelo.MadisonModel

import kotlinx.serialization.Serializable

@Serializable
data class clsRespuestaFavoritoModelo(
    val status: Boolean,
    val message: String,
    val data: clsEstadoFavoritoModelo? = null
)

@Serializable
data class clsEstadoFavoritoModelo(
    val es_favorito: Boolean
)