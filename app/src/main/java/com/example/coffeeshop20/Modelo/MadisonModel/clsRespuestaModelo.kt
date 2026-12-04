package com.example.coffeeshop20.Modelo.MadisonModel

import com.example.coffeeshop20.Redes.ErroresApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

// Respuesta general de las API
@Serializable
data class clsRespuestaModelo<T>(
    val status: Boolean,
    val message: String,
    val data: T? = null
)
// Tipos de respuesta
typealias clsRespuestaLoginModelo = clsRespuestaModelo<clsUsuarioLoginModelo>
typealias clsRespuestaRegistroModelo = clsRespuestaModelo<clsUsuarioLoginModelo>
typealias clsRespuestaRecuperarModelo = clsRespuestaModelo<JsonElement>
typealias clsRespuestaRestablecerModelo = clsRespuestaModelo<JsonElement>
typealias clsRespuestaNonceModelo = clsRespuestaModelo<clsNonceModelo>
typealias clsRespuestaFavoritoModelo = clsRespuestaModelo<clsEstadoFavoritoModelo>
typealias clsRespuestaFavoritosModelo = clsRespuestaModelo<clsListaFavoritosModelo>
typealias clsRespuestaDireccionModelo = clsRespuestaModelo<clsDireccionPrincipalModelo>
// Eventos de las peticiones
internal interface RespuestaPeticion<T> {
    fun correcta(datos: clsRespuestaModelo<T>)
    fun incorrecta(mensaje: String, codigo: Int)
    // Procesar respuestas especiales
    fun pendiente(response: Response<clsRespuestaModelo<T>>): Boolean {
        return false
    }
}
// Ejecutar las peticiones de los modelos
internal fun <T> ejecutarPeticion(
    peticion: Call<clsRespuestaModelo<T>>,
    respuesta: RespuestaPeticion<T>,
    requiereDatos: Boolean = false) {
    peticion.enqueue(object : Callback<clsRespuestaModelo<T>> {
        override fun onResponse(call: Call<clsRespuestaModelo<T>>, response: Response<clsRespuestaModelo<T>>) {
            if (call.isCanceled) return
            // Procesar respuestas especiales
            if (respuesta.pendiente(response)) return
            // Comprobar errores HTTP
            if (!response.isSuccessful) {
                respuesta.incorrecta(ErroresApi.mensaje(response), response.code())
                return
            }
            val datos = response.body()
            // Validar respuesta
            when {
                datos == null -> respuesta.incorrecta("No se recibió una respuesta válida.", response.code())
                !datos.status -> respuesta.incorrecta(datos.message, response.code())
                requiereDatos && datos.data == null ->
                    respuesta.incorrecta("No se recibieron los datos esperados.", response.code())
                else -> respuesta.correcta(datos)
            }
        }
        override fun onFailure(call: Call<clsRespuestaModelo<T>>, t: Throwable) {
            if (!call.isCanceled) {
                respuesta.incorrecta("No fue posible completar la solicitud con el servidor.", 0)
            }
        }
    })
}