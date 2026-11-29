package com.example.coffeeshop20.Modelo.MadisonModel

import com.example.coffeeshop20.Redes.RetrofitCliente
import kotlinx.serialization.json.Json
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class clsRegistroModelo {

    private var peticion: Call<clsRespuestaRegistroModelo>? = null

    interface RespuestaRegistro {

        fun registroCorrecto(respuesta: clsRespuestaRegistroModelo)

        fun registroIncorrecto(mensaje: String)
    }

    // Enviar los datos a la API
    fun crearCuenta(
        datos: clsDatosRegistroModelo,
        respuestaRegistro: RespuestaRegistro
    ) {

        val llamada = RetrofitCliente.apiService.crearCuenta(datos)

        peticion = llamada

        llamada.enqueue(object : Callback<clsRespuestaRegistroModelo> {

            override fun onResponse(
                call: Call<clsRespuestaRegistroModelo>,
                response: Response<clsRespuestaRegistroModelo>
            ) {

                if (call.isCanceled) {
                    return
                }

                // Verificar la respuesta del servidor
                if (response.isSuccessful) {

                    val respuesta = response.body()

                    if (respuesta != null) {

                        if (respuesta.status && respuesta.data != null) {

                            respuestaRegistro.registroCorrecto(respuesta)

                        } else {

                            respuestaRegistro.registroIncorrecto(
                                respuesta.message
                            )
                        }

                    } else {

                        respuestaRegistro.registroIncorrecto(
                            "No se recibió una respuesta válida."
                        )
                    }

                } else {

                    var mensaje = "No fue posible crear la cuenta."

                    // Obtener el mensaje de error
                    try {

                        val error = response.errorBody()?.string()

                        if (error != null) {

                            val respuestaError = Json.decodeFromString(
                                clsRespuestaRegistroModelo.serializer(),
                                error
                            )

                            mensaje = respuestaError.message
                        }

                    } catch (e: Exception) {

                        mensaje = "Error del servidor."
                    }

                    respuestaRegistro.registroIncorrecto(mensaje)
                }
            }

            // Error de conexión
            override fun onFailure(
                call: Call<clsRespuestaRegistroModelo>,
                t: Throwable
            ) {

                if (!call.isCanceled) {

                    respuestaRegistro.registroIncorrecto(
                        "No fue posible conectar con el servidor."
                    )
                }
            }
        })
    }

    // Cancelar la petición
    fun cancelarPeticion() {

        peticion?.cancel()
    }
}