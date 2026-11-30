package com.example.coffeeshop20.Modelo.MadisonModel

import com.example.coffeeshop20.Redes.RetrofitCliente
import kotlinx.serialization.json.Json
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class clsRestablecerModelo {

    private var peticion: Call<clsRespuestaRestablecerModelo>? = null

    interface RespuestaRestablecer {

        fun restablecimientoCorrecto(
            respuesta: clsRespuestaRestablecerModelo
        )

        fun restablecimientoIncorrecto(mensaje: String)
    }

    // Enviar los datos a la API
    fun restablecerContrasena(
        datos: clsDatosRestablecerModelo,
        respuestaRestablecer: RespuestaRestablecer
    ) {

        val llamada =
            RetrofitCliente.apiService.restablecerContrasena(datos)

        peticion = llamada

        llamada.enqueue(object : Callback<clsRespuestaRestablecerModelo> {

            override fun onResponse(
                call: Call<clsRespuestaRestablecerModelo>,
                response: Response<clsRespuestaRestablecerModelo>
            ) {

                if (call.isCanceled) {
                    return
                }

                // Verificar la respuesta del servidor
                if (response.isSuccessful) {

                    val respuesta = response.body()

                    if (respuesta != null) {

                        if (respuesta.status) {

                            respuestaRestablecer.restablecimientoCorrecto(
                                respuesta
                            )

                        } else {

                            respuestaRestablecer.restablecimientoIncorrecto(
                                respuesta.message
                            )
                        }

                    } else {

                        respuestaRestablecer.restablecimientoIncorrecto(
                            "No se recibió una respuesta válida."
                        )
                    }

                } else {

                    var mensaje = "No fue posible restablecer la contraseña."

                    // Obtener el mensaje de error
                    try {

                        val error = response.errorBody()?.string()

                        if (error != null) {

                            val respuestaError = Json.decodeFromString(
                                clsRespuestaRestablecerModelo.serializer(),
                                error
                            )

                            mensaje = respuestaError.message
                        }

                    } catch (e: Exception) {

                        mensaje = "Error del servidor."
                    }

                    respuestaRestablecer.restablecimientoIncorrecto(
                        mensaje
                    )
                }
            }

            // Error de conexión
            override fun onFailure(
                call: Call<clsRespuestaRestablecerModelo>,
                t: Throwable
            ) {

                if (!call.isCanceled) {

                    respuestaRestablecer.restablecimientoIncorrecto(
                        "No fue posible completar la solicitud con el servidor."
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