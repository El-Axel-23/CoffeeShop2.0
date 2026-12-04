package com.example.coffeeshop20.Modelo.AxelModels

import kotlinx.serialization.Serializable

@Serializable
data class RespuestaApi<T>(
    @Serializable(with = EstadoApiSerializer::class)
    val status: String,
    val message: String,
    val data: T? = null
)