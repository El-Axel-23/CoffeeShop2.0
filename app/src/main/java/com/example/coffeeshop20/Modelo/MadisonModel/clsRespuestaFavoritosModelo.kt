package com.example.coffeeshop20.Modelo.MadisonModel

import kotlinx.serialization.Serializable

@Serializable
data class clsRespuestaFavoritosModelo(
    val status: Boolean,
    val message: String,
    val data: clsListaFavoritosModelo? = null
)

@Serializable
data class clsListaFavoritosModelo(
    val total: Int,
    val favoritos: List<clsProductoFavoritoModelo>
)