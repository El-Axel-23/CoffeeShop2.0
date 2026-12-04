package com.example.coffeeshop20.Modelo.javi

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class dataOpcion(
    @SerialName("id_opcion") val idOpcion: Int,
    val tipo: String,
    val nombre: String,
    @SerialName("precio_extra") val precioExtra: Double = 0.0
)

@Serializable
data class dataProductoDetalle(
    @SerialName("id_producto") val idProducto: Int,
    @SerialName("id_categoria") val idCategoria: Int,
    val nombre: String,
    val descripcion: String? = null,
    val precio: Double,
    @SerialName("imagen_url") val imagenUrl: String,
    @SerialName("es_favorito") var esFavorito: Boolean = false,
    val opciones: List<dataOpcion> = emptyList()
)
