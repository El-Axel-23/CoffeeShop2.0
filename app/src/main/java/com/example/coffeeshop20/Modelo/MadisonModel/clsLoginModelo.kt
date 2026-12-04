package com.example.coffeeshop20.Modelo.MadisonModel

import com.example.coffeeshop20.Redes.RetrofitCliente
import kotlinx.serialization.json.Json
import retrofit2.Call
import retrofit2.Response

class clsLoginModelo {
    private val api = RetrofitCliente.apiService
    private var peticion: Call<*>? = null
    interface RespuestaLogin {
        fun loginCorrecto(respuesta: clsRespuestaLoginModelo)
        fun loginIncorrecto(mensaje: String)
    }
    interface RespuestaNonce {
        fun nonceCorrecto(nonce: String)
        fun nonceIncorrecto(mensaje: String)
    }
    interface RespuestaTerminos {
        fun solicitarTerminos(perfil: clsPerfilGoogleModelo)
    }
    // Inicio de sesión tradicional
    fun iniciarSesion(correo: String, contrasena: String, respuestaLogin: RespuestaLogin) {
        enviar(
            api.iniciarSesion(
                clsDatosLoginModelo(correo, contrasena)
            ),
            respuestaLogin
        )
    }
    // Iniciar sesión o completar perfil con Google
    fun iniciarGoogle(
        datos: clsGoogleModelo,
        respuestaLogin: RespuestaLogin,
        respuestaTerminos: RespuestaTerminos? = null
    ) {
        enviar(
            api.iniciarGoogle(datos),
            respuestaLogin,
            respuestaTerminos
        )
    }
    // Procesar autenticación
    private fun enviar(
        llamada: Call<clsRespuestaLoginModelo>,
        respuestaLogin: RespuestaLogin,
        respuestaTerminos: RespuestaTerminos? = null
    ) {
        cancelarPeticion()
        peticion = llamada
        ejecutarPeticion(llamada, object : RespuestaPeticion<clsUsuarioLoginModelo> {
                override fun correcta(datos: clsRespuestaLoginModelo) {
                    peticion = null
                    respuestaLogin.loginCorrecto(datos)
                }
                override fun incorrecta(mensaje: String, codigo: Int) {
                    peticion = null
                    respuestaLogin.loginIncorrecto(mensaje)
                }
                // Recuperar datos personales pendientes
                override fun pendiente(response: Response<clsRespuestaLoginModelo>): Boolean {
                    if (response.code() != 428 || respuestaTerminos == null) {
                        return false
                    }
                    peticion = null
                    val perfil = try {
                        val contenido = response.errorBody()?.string() ?: ""
                        Json.decodeFromString(
                            clsRespuestaModelo.serializer(
                                clsPerfilGoogleModelo.serializer()
                            ),
                            contenido
                        ).data
                    } catch (e: Exception) {
                        null
                    }
                    if (perfil == null) {
                        respuestaLogin.loginIncorrecto("No fue posible obtener tus datos personales.")
                    } else {
                        respuestaTerminos.solicitarTerminos(perfil)
                    }
                    return true
                }
            },
            requiereDatos = true
        )
    }
    // Solicitar código de seguridad de Google
    fun solicitarNonceGoogle(respuestaNonce: RespuestaNonce) {
        cancelarPeticion()
        val llamada = api.solicitarNonceGoogle(clsSolicitudNonceModelo("nonce"))
        peticion = llamada
        ejecutarPeticion(llamada, object : RespuestaPeticion<clsNonceModelo> {
                override fun correcta(datos: clsRespuestaNonceModelo) {
                    peticion = null
                    val nonce = datos.data?.nonce
                    if (nonce.isNullOrBlank()) {
                        respuestaNonce.nonceIncorrecto("No se recibió el código de seguridad.")
                    } else {
                        respuestaNonce.nonceCorrecto(nonce)
                    }
                }
                override fun incorrecta(mensaje: String, codigo: Int) {
                    peticion = null
                    respuestaNonce.nonceIncorrecto(mensaje)
                }
            },
            requiereDatos = true
        )
    }
    // Cancelar petición activa
    fun cancelarPeticion() {
        peticion?.cancel()
        peticion = null
    }
}