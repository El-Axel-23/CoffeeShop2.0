package com.example.coffeeshop20.Interface

import com.example.coffeeshop20.Modelo.AxelModels.Cafeteria
import com.example.coffeeshop20.Modelo.AxelModels.Direccion
import com.example.coffeeshop20.Modelo.AxelModels.PreguntaFrecuente
import com.example.coffeeshop20.Modelo.AxelModels.RespuestaApi
import com.example.coffeeshop20.Modelo.AxelModels.Usuario
import retrofit2.Call
import retrofit2.http.GET

interface ApiService {
    @GET("perfil.php")
    fun obtenerPerfil(): Call<RespuestaApi<Usuario>>

    @GET("ubicacion.php")
    fun obtenerCafeteria(): Call<RespuestaApi<List<Cafeteria>>>

    @GET("preguntas.php")
    fun obtenerPreguntas(): Call<RespuestaApi<List<PreguntaFrecuente>>>

    @GET("direcciones.php")
    fun obtenerDirecciones(): Call<RespuestaApi<List<Direccion>>>
}