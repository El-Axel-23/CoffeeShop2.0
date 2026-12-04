package com.example.coffeeshop20.Modelo.javi

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class dataCategoria(
    @SerialName("id_categoria") val idCategoria: Int,
    val nombre: String
)

@Serializable
data class dataProducto(
    @SerialName("id_producto") val idProducto: Int,
    @SerialName("id_categoria") val idCategoria: Int,
    val nombre: String,
    val descripcion: String? = null,
    val precio: Double,
    @SerialName("imagen_url") val imagenUrl: String,
    @SerialName("es_favorito") var esFavorito: Boolean = false
)

@Serializable
data class dataBusquedas(
    val recientes: List<String> = emptyList(),
    val populares: List<String> = emptyList()
)

@Serializable
data class dataFavoritoRespuesta(
    @SerialName("es_favorito") val esFavorito: Boolean
)

@Serializable
data class dataCarritoRespuesta(
    @SerialName("cantidad_total") val cantidadTotal: Int
)

@Serializable
data class dataOk(
    val ok: Boolean
)
