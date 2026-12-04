package com.example.coffeeshop20.Modelo.javi

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class dataCarritoItem(
    @SerialName("id_item") val idItem: Int,
    @SerialName("id_producto") val idProducto: Int,
    val nombre: String,
    @SerialName("imagen_url") val imagenUrl: String,
    val cantidad: Int,
    val opciones: String = "",
    @SerialName("precio_total") val precioTotal: Double
)

//todo de la pantalla carrito
@Serializable
data class dataCarritoDetalle(
    val items: List<dataCarritoItem> = emptyList(),
    @SerialName("cantidad_total") val cantidadTotal: Int = 0,
    val subtotal: Double = 0.0,
    val impuestos: Double = 0.0,
    val total: Double = 0.0
)

@Serializable
data class dataPedidoCreado(
    @SerialName("id_pedido") val idPedido: Int,
    @SerialName("tipo_entrega") val tipoEntrega: String,
    val total: Double,
    val lineas: List<String> = emptyList()
)
