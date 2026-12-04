package com.example.coffeeshop20.Modelo.javi

import kotlinx.serialization.Serializable

@Serializable
data class dataSolicitudPedido(
    val tipo_entrega: String,
    val modo_direccion: String? = null,
    val id_direccion: Int? = null,
    val direccion: String? = null,
    val referencias: String? = null
)