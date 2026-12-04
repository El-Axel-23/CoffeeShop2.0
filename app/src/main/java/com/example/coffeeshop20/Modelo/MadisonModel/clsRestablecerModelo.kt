package com.example.coffeeshop20.Modelo.MadisonModel

import com.example.coffeeshop20.Redes.RetrofitCliente
import kotlinx.serialization.json.JsonElement
import retrofit2.Call

class clsRestablecerModelo {
    private var peticion: Call<clsRespuestaRestablecerModelo>? = null
    interface RespuestaRestablecer {
        fun restablecimientoCorrecto(respuesta: clsRespuestaRestablecerModelo)
        fun restablecimientoIncorrecto(mensaje: String)
    }
    // Actualizar contraseña
    fun restablecerContrasena(datos: clsDatosRestablecerModelo, respuestaRestablecer: RespuestaRestablecer) {
        peticion?.cancel()
        val llamada = RetrofitCliente.apiService.restablecerContrasena(datos)
        peticion = llamada
        ejecutarPeticion(llamada, object : RespuestaPeticion<JsonElement> {
                override fun correcta(datos: clsRespuestaRestablecerModelo) {
                    respuestaRestablecer.restablecimientoCorrecto(datos)
                }
                override fun incorrecta(mensaje: String, codigo: Int) {
                    respuestaRestablecer.restablecimientoIncorrecto(mensaje)
                }
            }
        )
    }
    // Cancelar petición
    fun cancelarPeticion() {
        peticion?.cancel()
    }
}