package com.example.coffeeshop20.Modelo.javi

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class dataPedido(
    @SerialName("id_pedido") val idPedido: Int,
    val fecha: String,
    val resumen: String = "",
    val total: Double,
    val estado: String
)
