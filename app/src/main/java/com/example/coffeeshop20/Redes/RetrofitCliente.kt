package com.example.coffeeshop20.Redes

import com.example.coffeeshop20.Interface.ApiService
import com.example.coffeeshop20.Modelo.MadisonModel.clsSesionModelo
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object RetrofitCliente {

    const val BASE_URL = "https://madison.4buthh.com/coffee_shop_api/"

    // Configuración del JSON
    private val json = Json {
        ignoreUnknownKeys = true
    }


    // Cliente para conservar la sesión
    private val cliente = OkHttpClient.Builder()
        .cookieJar(clsSesionModelo())
        .build()

    // Configuración de Retrofit
    val apiService: ApiService by lazy {


    val ApiService: ApiService by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
            .addConverterFactory(
                json.asConverterFactory("application/json".toMediaType())
            )
            .build()
            .create(ApiService::class.java)
    }
}