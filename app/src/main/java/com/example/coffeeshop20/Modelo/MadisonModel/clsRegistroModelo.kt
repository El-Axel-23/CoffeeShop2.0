package com.example.coffeeshop20.Modelo.MadisonModel

import com.example.coffeeshop20.Redes.RetrofitCliente
import retrofit2.Call

class clsRegistroModelo {
    private val api = RetrofitCliente.apiService
    private var peticion: Call<clsRespuestaRegistroModelo>? = null
    interface RespuestaRegistro {
        fun registroCorrecto(respuesta: clsRespuestaRegistroModelo)
        fun registroIncorrecto(mensaje: String)
    }
    // Registrar usuario
    fun crearCuenta(datos: clsDatosRegistroModelo, respuestaRegistro: RespuestaRegistro) {
        cancelarPeticion()
        val llamada = api.crearCuenta(datos)
        peticion = llamada
        ejecutarPeticion(llamada, object : RespuestaPeticion<clsUsuarioLoginModelo> {
                override fun correcta(datos: clsRespuestaRegistroModelo) {
                    peticion = null
                    respuestaRegistro.registroCorrecto(datos)
                }
                override fun incorrecta(mensaje: String, codigo: Int) {
                    peticion = null
                    respuestaRegistro.registroIncorrecto(mensaje)
                }
            },
            requiereDatos = true
        )
    }
    // Cancelar petición
    fun cancelarPeticion() {
        peticion?.cancel()
        peticion = null
    }
}