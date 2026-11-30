package com.example.coffeeshop20.Modelo.YeseniaModelo

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BusquedaRespuesta(
    val success: Boolean = false,
    val populares: List<TerminoBusqueda>? = null,
    val recientes: List<TerminoBusqueda>? = null,
    val resultados: List<ProductoItem>? = null,
    val error: String? = null
)

@Serializable
data class TerminoBusqueda(
    val termino: String = "",
    val veces: Int? = null
)

@Serializable
data class CarritoRequest(
    @SerialName("id_usuario") val idUsuario: Int,
    @SerialName("id_producto") val idProducto: Int,
    val cantidad: Int = 1
)

@Serializable
data class CarritoRespuesta(
    val success: Boolean = false,
    val mensaje: String? = null,
    @SerialName("total_items") val totalItems: Int? = null
)