package com.example.coffeeshop20.Modelo.MadisonModel

import kotlinx.serialization.Serializable

@Serializable
data class clsProductoFavoritoModelo(
    val id_producto: Int,
    val id_categoria: Int,
    val nombre: String,
    val descripcion: String? = null,
    val precio: Double,
    val imagen_url: String,
    val disponible: Int,
    val fecha: String
)