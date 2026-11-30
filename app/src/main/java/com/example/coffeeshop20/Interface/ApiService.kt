package com.example.coffeeshop20.Interface

import com.example.coffeeshop20.Modelo.AxelModels.Cafeteria
import com.example.coffeeshop20.Modelo.AxelModels.Direccion
import com.example.coffeeshop20.Modelo.AxelModels.PreguntaFrecuente
import com.example.coffeeshop20.Modelo.AxelModels.RespuestaApi
import com.example.coffeeshop20.Modelo.AxelModels.Usuario
import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    @GET("perfil/obtener_perfil.php")
    fun obtenerPerfil(): Call<RespuestaApi<Usuario>>

    @GET("ubicacion/obtener_ubicacion.php")
    fun obtenerCafeteria(): Call<RespuestaApi<List<Cafeteria>>>

    @GET("ayuda/obtener_preguntas.php")
    fun obtenerPreguntas(): Call<RespuestaApi<List<PreguntaFrecuente>>>

    @GET("perfil/obtener_direcciones.php")
    fun obtenerDirecciones(): Call<RespuestaApi<List<Direccion>>>
}