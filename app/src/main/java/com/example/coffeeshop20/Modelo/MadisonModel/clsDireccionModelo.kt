package com.example.coffeeshop20.Modelo.MadisonModel

import com.example.coffeeshop20.Redes.RetrofitCliente
import kotlinx.serialization.Serializable
import retrofit2.Call

// Datos enviados para guardar domicilio
@Serializable
data class clsDatosDireccionModelo(
    val direccion: String,
    val referencias: String
)

// Datos recibidos del servidor
@Serializable
data class clsDireccionPrincipalModelo(
    val id_direccion: Int,
    val direccion: String,
    val referencias: String? = null
)

class clsDireccionModelo {
    private val api = RetrofitCliente.apiService
    private var peticion: Call<clsRespuestaDireccionModelo>? = null
    interface RespuestaDireccion {
        fun direccionCorrecta(datos: clsRespuestaDireccionModelo)
        fun direccionIncorrecta(mensaje: String, codigo: Int)
    }
    // Consultar domicilio principal
    fun obtenerDireccion(respuesta: RespuestaDireccion) {
        enviar(api.obtenerDireccionPrincipal(), respuesta, false)
    }
    // Registrar o actualizar domicilio principal
    fun actualizarDireccion(
        direccion: String,
        referencias: String,
        respuesta: RespuestaDireccion
    ) {
        val datos = clsDatosDireccionModelo(direccion, referencias)
        enviar(api.actualizarDireccionPrincipal(datos), respuesta, true)
    }
    // Procesar petición
    private fun enviar(
        llamada: Call<clsRespuestaDireccionModelo>,
        respuesta: RespuestaDireccion,
        requiereDatos: Boolean
    ) {
        cancelarPeticion()
        peticion = llamada
        ejecutarPeticion(llamada, object : RespuestaPeticion<clsDireccionPrincipalModelo> {
                override fun correcta(datos: clsRespuestaDireccionModelo) {
                    peticion = null
                    respuesta.direccionCorrecta(datos)
                }
                override fun incorrecta(mensaje: String, codigo: Int) {
                    peticion = null
                    respuesta.direccionIncorrecta(mensaje, codigo)
                }
            },
            requiereDatos
        )
    }
    // Cancelar petición
    fun cancelarPeticion() {
        peticion?.cancel()
        peticion = null
    }
}