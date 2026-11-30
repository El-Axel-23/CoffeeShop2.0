package com.example.coffeeshop20.Modelo.YeseniaModelo

import com.google.gson.annotations.SerializedName

data class BusquedaRespuesta(
    val success: Boolean = false,
    val populares: List<TerminoBusqueda>? = null,
    val recientes: List<TerminoBusqueda>? = null,
    val resultados: List<ProductoItem>? = null,
    val error: String? = null
)

data class TerminoBusqueda(
    val termino: String = "",
    val veces: Int? = null
)

data class CarritoRequest(
    @SerializedName("id_usuario") val idUsuario: Int,
    @SerializedName("id_producto") val idProducto: Int,
    val cantidad: Int = 1
)

data class CarritoRespuesta(
    val success: Boolean = false,
    val mensaje: String? = null,
    @SerializedName("total_items") val totalItems: Int? = null
)