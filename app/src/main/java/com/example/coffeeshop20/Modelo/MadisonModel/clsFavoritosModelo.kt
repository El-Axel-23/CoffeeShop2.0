package com.example.coffeeshop20.Modelo.MadisonModel

import com.example.coffeeshop20.Redes.RetrofitCliente
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class clsFavoritosModelo {

    private val api = RetrofitCliente.apiService

    private var peticionLista: Call<clsRespuestaFavoritosModelo>? = null
    private var peticionAccion: Call<clsRespuestaFavoritoModelo>? = null

    interface Respuesta<T> {
        fun respuestaCorrecta(datos: T)
        fun respuestaIncorrecta(mensaje: String, codigo: Int)
    }

    // Obtener favoritos
    fun obtenerFavoritos(respuesta: Respuesta<clsRespuestaFavoritosModelo>) {

        peticionLista?.cancel()

        val peticion = api.obtenerFavoritos()
        peticionLista = peticion

        ejecutarPeticion(peticion, respuesta)
    }

    // Agregar favorito
    fun agregarFavorito(
        idProducto: Int,
        respuesta: Respuesta<clsRespuestaFavoritoModelo>
    ) {
        val datos = clsDatosFavoritoModelo(idProducto)
        val peticion = api.agregarFavorito(datos)

        peticionAccion = peticion

        ejecutarPeticion(peticion, respuesta)
    }

    // Eliminar favorito
    fun eliminarFavorito(
        idProducto: Int,
        respuesta: Respuesta<clsRespuestaFavoritoModelo>
    ) {
        val datos = clsDatosFavoritoModelo(idProducto)
        val peticion = api.eliminarFavorito(datos)

        peticionAccion = peticion

        ejecutarPeticion(peticion, respuesta)
    }

    // Ejecutar peticiones
    private fun <T> ejecutarPeticion(
        peticion: Call<T>,
        respuesta: Respuesta<T>
    ) {
        peticion.enqueue(object : Callback<T> {

            override fun onResponse(
                call: Call<T>,
                response: Response<T>
            ) {
                if (call.isCanceled) return

                val datos = response.body()

                if (response.isSuccessful && datos != null) {
                    respuesta.respuestaCorrecta(datos)
                } else {
                    respuesta.respuestaIncorrecta(
                        obtenerError(response),
                        response.code()
                    )
                }
            }

            override fun onFailure(call: Call<T>, t: Throwable) {
                if (!call.isCanceled) {
                    respuesta.respuestaIncorrecta(
                        "No fue posible conectar con el servidor.", 0
                    )
                }
            }
        })
    }

    // Obtener mensaje de error
    private fun obtenerError(response: Response<*>): String {

        return try {
            val error = response.errorBody()?.string()

            if (error != null) {
                Json.decodeFromString<clsRespuestaFavoritoModelo>(error).message
            } else {
                "No fue posible realizar la operación."
            }

        } catch (e: Exception) {
            "Ocurrió un error en el servidor."
        }
    }

    // Cancelar peticiones
    fun cancelarPeticiones() {
        peticionLista?.cancel()
        peticionAccion?.cancel()
    }
}