package com.example.coffeeshop20.Modelo.YeseniaModelo


import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NotificacionItem(
    @SerialName("id_notificacion") val idNotificacion: Int = 0,
    val titulo: String = "",
    val leida: Int = 0,
    val fecha: String = ""
)

@Serializable
data class NotificacionesRespuesta(
    val success: Boolean = false,
    val notificaciones: List<NotificacionItem> = emptyList(),
    val error: String? = null
)