package com.example.coffeeshop20.Redes

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

object ErroresApi {

    // Obtener el mensaje de una respuesta HTTP
    fun mensaje(response: Response<*>): String {

        val mensajeGeneral =
            "Error del servidor (HTTP ${response.code()})."

        return try {

            val cuerpo = response.errorBody()?.string()
                ?: return mensajeGeneral

            val datos = Json.parseToJsonElement(cuerpo)
                    as? JsonObject ?: return mensajeGeneral

            for (campo in arrayOf("message", "error", "mensaje")) {

                val valor = datos[campo] as? JsonPrimitive

                if (valor != null && valor.isString) {

                    val texto = valor.contentOrNull

                    if (!texto.isNullOrBlank()) {

                        return texto
                    }
                }
            }

            mensajeGeneral

        } catch (e: Exception) {

            mensajeGeneral
        }
    }

    // Obtener el mensaje de una excepción
    fun mensaje(e: Exception): String {

        if (e is HttpException) {

            val respuesta = e.response()

            if (respuesta != null) {

                return mensaje(respuesta)
            }

            return "Error del servidor (HTTP ${e.code()})."
        }

        if (e is IOException) {

            return "No fue posible conectar con el servidor."
        }

        return "No fue posible completar la operación."
    }
}