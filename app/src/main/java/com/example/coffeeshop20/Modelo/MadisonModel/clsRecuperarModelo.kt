package com.example.coffeeshop20.Modelo.MadisonModel

import com.example.coffeeshop20.Redes.RetrofitCliente
import kotlinx.serialization.json.Json
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class clsRecuperarModelo {

    private var peticion: Call<clsRespuestaRecuperarModelo>? = null

    interface RespuestaRecuperar {

        fun recuperacionCorrecta(
            respuesta: clsRespuestaRecuperarModelo
        )

        fun recuperacionIncorrecta(mensaje: String)
    }

    // Enviar el correo a la API
    fun recuperarContrasena(
        correo: String,
        respuestaRecuperar: RespuestaRecuperar
    ) {

        val datos = clsDatosRecuperarModelo(correo)

        val llamada =
            RetrofitCliente.apiService.recuperarContrasena(datos)

        peticion = llamada

        llamada.enqueue(object : Callback<clsRespuestaRecuperarModelo> {

            override fun onResponse(
                call: Call<clsRespuestaRecuperarModelo>,
                response: Response<clsRespuestaRecuperarModelo>
            ) {

                if (call.isCanceled) {
                    return
                }

                // Verificar la respuesta
                if (response.isSuccessful) {

                    val respuesta = response.body()

                    if (respuesta != null) {

                        if (respuesta.status) {

                            respuestaRecuperar.recuperacionCorrecta(
                                respuesta
                            )

                        } else {

                            respuestaRecuperar.recuperacionIncorrecta(
                                respuesta.message
                            )
                        }

                    } else {

                        respuestaRecuperar.recuperacionIncorrecta(
                            "No se recibió una respuesta válida."
                        )
                    }

                } else {

                    var mensaje = "No fue posible recuperar la contraseña."

                    // Obtener el mensaje de error
                    try {

                        val error = response.errorBody()?.string()

                        if (error != null) {

                            val respuestaError = Json.decodeFromString(
                                clsRespuestaRecuperarModelo.serializer(),
                                error
                            )

                            mensaje = respuestaError.message
                        }

                    } catch (e: Exception) {

                        mensaje = "Error del servidor."
                    }

                    respuestaRecuperar.recuperacionIncorrecta(mensaje)
                }
            }

            // Error de conexión
            override fun onFailure(
                call: Call<clsRespuestaRecuperarModelo>,
                t: Throwable
            ) {

                if (!call.isCanceled) {

                    respuestaRecuperar.recuperacionIncorrecta(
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