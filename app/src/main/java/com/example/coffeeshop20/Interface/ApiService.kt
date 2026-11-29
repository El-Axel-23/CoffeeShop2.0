package com.example.coffeeshop20.Interface

import com.example.coffeeshop20.Modelo.AxelModels.Cafeteria
import com.example.coffeeshop20.Modelo.AxelModels.Direccion
import com.example.coffeeshop20.Modelo.AxelModels.PreguntaFrecuente
import com.example.coffeeshop20.Modelo.AxelModels.RespuestaApi
import com.example.coffeeshop20.Modelo.AxelModels.Usuario
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosLoginModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaLoginModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosRegistroModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaRegistroModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosRecuperarModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaRecuperarModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosRestablecerModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaRestablecerModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosFavoritoModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaFavoritoModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaFavoritosModelo
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST


interface ApiService {
    @GET("perfil.php")
    fun obtenerPerfil(): Call<RespuestaApi<Usuario>>

    @GET("ubicacion.php")
    fun obtenerCafeteria(): Call<RespuestaApi<List<Cafeteria>>>

    @GET("preguntas.php")
    fun obtenerPreguntas(): Call<RespuestaApi<List<PreguntaFrecuente>>>

    @GET("direcciones.php")
    fun obtenerDirecciones(): Call<RespuestaApi<List<Direccion>>>


    // Iniciar sesión
    @POST("iniciar_sesion.php")
    fun iniciarSesion(@Body datos: clsDatosLoginModelo): Call<clsRespuestaLoginModelo>

    // Crear una cuenta
    @POST("crear_cuenta.php")
    fun crearCuenta(@Body datos: clsDatosRegistroModelo): Call<clsRespuestaRegistroModelo>

    // Recuperar contraseña
    @POST("recuperar_contrasena.php")
    fun recuperarContrasena(@Body datos: clsDatosRecuperarModelo): Call<clsRespuestaRecuperarModelo>

    // Restablecer contraseña
    @POST("restablecer_contrasena.php")
    fun restablecerContrasena(@Body datos: clsDatosRestablecerModelo): Call<clsRespuestaRestablecerModelo>

    // Obtener favoritos
    @GET("favoritos/obtener_favoritos.php")
    fun obtenerFavoritos(): Call<clsRespuestaFavoritosModelo>

    // Agregar favorito
    @POST("favoritos/agregar_favoritos.php")
    fun agregarFavorito(@Body datos: clsDatosFavoritoModelo): Call<clsRespuestaFavoritoModelo>

    // Eliminar favorito
    @POST("favoritos/eliminar_favoritos.php")
    fun eliminarFavorito(@Body datos: clsDatosFavoritoModelo): Call<clsRespuestaFavoritoModelo>

}