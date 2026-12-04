package com.example.coffeeshop20.Modelo.MadisonModel

import com.example.coffeeshop20.Redes.RetrofitCliente
import retrofit2.Call

class clsFavoritosModelo {
    private val api = RetrofitCliente.apiService
    private var peticionLista: Call<clsRespuestaFavoritosModelo>? = null
    private var peticionAccion: Call<clsRespuestaFavoritoModelo>? = null
    interface Respuesta<T> {
        fun respuestaCorrecta(datos: T)
        fun respuestaIncorrecta(mensaje: String, codigo: Int)
    }
    // Obtener favoritos
    fun obtenerFavoritos(respuesta: Respuesta<clsRespuestaFavoritosModelo>) {
        peticionLista?.cancel()
        val llamada = api.obtenerFavoritos()
        peticionLista = llamada
        enviar(llamada, respuesta, true)
    }
    // Agregar favorito
    fun agregarFavorito(idProducto: Int, respuesta: Respuesta<clsRespuestaFavoritoModelo>) {
        val llamada = api.agregarFavorito(clsDatosFavoritoModelo(idProducto))
        peticionAccion = llamada
        enviar(llamada, respuesta)
    }
    // Eliminar favorito
    fun eliminarFavorito(idProducto: Int, respuesta: Respuesta<clsRespuestaFavoritoModelo>) {
        val llamada = api.eliminarFavorito(clsDatosFavoritoModelo(idProducto))
        peticionAccion = llamada
        enviar(llamada, respuesta)
    }
    // Procesar petición
    private fun <T> enviar(
        llamada: Call<clsRespuestaModelo<T>>,
        respuesta: Respuesta<clsRespuestaModelo<T>>,
        requiereDatos: Boolean = false
    ) {
        ejecutarPeticion(llamada, object : RespuestaPeticion<T> {
                override fun correcta(datos: clsRespuestaModelo<T>) {
                    respuesta.respuestaCorrecta(datos)
                }
                override fun incorrecta(mensaje: String, codigo: Int) {
                    respuesta.respuestaIncorrecta(mensaje, codigo)
                }
            },
            requiereDatos
        )
    }
    // Cancelar peticiones
    fun cancelarPeticiones() {
        peticionLista?.cancel()
        peticionAccion?.cancel()
    }
}