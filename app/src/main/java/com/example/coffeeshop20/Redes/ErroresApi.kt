package com.example.coffeeshop20.Redes

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException

object ErroresApi {

    // Si el servidor responde con error (400, 404, 500...), saca el mensaje que mandó el PHP
    fun mensaje(e: Exception): String {
        if (e is HttpException) {
            try {
                val cuerpo = e.response()?.errorBody()?.string()
                if (!cuerpo.isNullOrEmpty()) {
                    val mensaje = Json.parseToJsonElement(cuerpo).jsonObject["error"]?.jsonPrimitive?.content
                    if (!mensaje.isNullOrEmpty()) return mensaje
                }
            } catch (ex: Exception) {
                // Si no se puede leer el mensaje, se muestra el genérico de abajo
            }
        }
        return "Error: " + e.localizedMessage
    }
}
