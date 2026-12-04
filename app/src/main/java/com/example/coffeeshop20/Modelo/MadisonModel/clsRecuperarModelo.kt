package com.example.coffeeshop20.Modelo.MadisonModel

import com.example.coffeeshop20.Redes.RetrofitCliente
import kotlinx.serialization.json.JsonElement
import retrofit2.Call

class clsRecuperarModelo {
    private var peticion: Call<clsRespuestaRecuperarModelo>? = null
    interface RespuestaRecuperar {
        fun recuperacionCorrecta(respuesta: clsRespuestaRecuperarModelo)
        fun recuperacionIncorrecta(mensaje: String)
    }
    // Solicitar código de recuperación
    fun recuperarContrasena(correo: String, respuestaRecuperar: RespuestaRecuperar) {
        peticion?.cancel()
        val llamada = RetrofitCliente.apiService.recuperarContrasena(
            clsDatosRecuperarModelo(correo)
        )
        peticion = llamada
        ejecutarPeticion(llamada, object : RespuestaPeticion<JsonElement> {
                override fun correcta(datos: clsRespuestaRecuperarModelo) {
                    respuestaRecuperar.recuperacionCorrecta(datos)
                }
                override fun incorrecta(mensaje: String, codigo: Int) {
                    respuestaRecuperar.recuperacionIncorrecta(mensaje)
                }
            }
        )
    }
    // Cancelar petición
    fun cancelarPeticion() {
        peticion?.cancel()
    }
}