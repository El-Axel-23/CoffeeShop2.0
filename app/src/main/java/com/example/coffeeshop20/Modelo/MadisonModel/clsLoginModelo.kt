package com.example.coffeeshop20.Modelo.MadisonModel

import com.example.coffeeshop20.Redes.RetrofitCliente
import kotlinx.serialization.json.Json
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class clsLoginModelo {

    private var peticion: Call<clsRespuestaLoginModelo>? = null

    private val json = Json {
        ignoreUnknownKeys = true
    }

    interface RespuestaLogin {

        fun loginCorrecto(respuesta: clsRespuestaLoginModelo)

        fun loginIncorrecto(mensaje: String)
    }

    // Enviar los datos a la API
    fun iniciarSesion(
        correo: String,
        contrasena: String,
        respuestaLogin: RespuestaLogin
    ) {

        val datos = clsDatosLoginModelo(
            correo,
            contrasena
        )

        val llamada = RetrofitCliente.apiService.iniciarSesion(datos)

        peticion = llamada

        llamada.enqueue(object : Callback<clsRespuestaLoginModelo> {

            override fun onResponse(
                call: Call<clsRespuestaLoginModelo>,
                response: Response<clsRespuestaLoginModelo>
            ) {

                if (call.isCanceled) {
                    return
                }

                // Verificar la respuesta
                if (response.isSuccessful) {

                    val respuesta = response.body()

                    if (respuesta != null) {

                        if (respuesta.status && respuesta.data != null) {

                            respuestaLogin.loginCorrecto(respuesta)

                        } else {

                            respuestaLogin.loginIncorrecto(
                                respuesta.message
                            )
                        }

                    } else {

                        respuestaLogin.loginIncorrecto(
                            "No se recibió una respuesta válida."
                        )
                    }

                } else {

                    var mensaje = "No fue posible iniciar sesión."

                    // Obtener el mensaje de error
                    try {

                        val error = response.errorBody()?.string()

                        if (error != null) {

                            val respuestaError = json.decodeFromString(
                                clsRespuestaLoginModelo.serializer(),
                                error
                            )

                            mensaje = respuestaError.message
                        }

                    } catch (e: Exception) {

                        mensaje = "Error del servidor."
                    }

                    respuestaLogin.loginIncorrecto(mensaje)
                }
            }

            // Error de conexión
            override fun onFailure(
                call: Call<clsRespuestaLoginModelo>,
                t: Throwable
            ) {

                if (!call.isCanceled) {

                    respuestaLogin.loginIncorrecto(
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