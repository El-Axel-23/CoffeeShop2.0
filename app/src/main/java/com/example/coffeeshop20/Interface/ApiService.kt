package com.example.coffeeshop20.Interface

import com.example.coffeeshop20.Modelo.AxelModels.Cafeteria
import com.example.coffeeshop20.Modelo.AxelModels.Direccion
import com.example.coffeeshop20.Modelo.AxelModels.PreguntaFrecuente
import com.example.coffeeshop20.Modelo.AxelModels.RespuestaApi
import com.example.coffeeshop20.Modelo.AxelModels.Usuario
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosFavoritoModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosLoginModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosRecuperarModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosRegistroModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosRestablecerModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaFavoritoModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaFavoritosModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaLoginModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaRecuperarModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaRegistroModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaRestablecerModelo
import com.example.coffeeshop20.Modelo.YeseniaModelo.BusquedaRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.CarritoGetRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.CarritoPostRequest
import com.example.coffeeshop20.Modelo.YeseniaModelo.CarritoPostRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.CategoriaRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.FavoritoToggleRequest
import com.example.coffeeshop20.Modelo.YeseniaModelo.FavoritoToggleRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.InicioRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.NotificacionesRespuesta
import com.example.coffeeshop20.Modelo.javi.dataBusquedas
import com.example.coffeeshop20.Modelo.javi.dataCarritoDetalle
import com.example.coffeeshop20.Modelo.javi.dataCarritoRespuesta
import com.example.coffeeshop20.Modelo.javi.dataCategoria
import com.example.coffeeshop20.Modelo.javi.dataFavoritoRespuesta
import com.example.coffeeshop20.Modelo.javi.dataOk
import com.example.coffeeshop20.Modelo.javi.dataPedido
import com.example.coffeeshop20.Modelo.javi.dataPedidoCreado
import com.example.coffeeshop20.Modelo.javi.dataProducto
import com.example.coffeeshop20.Modelo.javi.dataProductoDetalle
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    // ==================== ENDPOINTS JAVI ====================
    @GET("obtener_categorias.php")
    suspend fun obtenerCategorias(): List<dataCategoria>

    @GET("obtener_productos.php")
    suspend fun obtenerProductos(
        @Query("categoria_id") categoriaId: Int,
        @Query("buscar") buscar: String,
        @Query("id_usuario") idUsuario: Int
    ): List<dataProducto>

    @GET("obtener_producto.php")
    suspend fun obtenerProducto(
        @Query("id_producto") idProducto: Int,
        @Query("id_usuario") idUsuario: Int
    ): dataProductoDetalle

    @GET("obtener_busquedas.php")
    suspend fun obtenerBusquedas(@Query("id_usuario") idUsuario: Int): dataBusquedas

    @FormUrlEncoded
    @POST("guardar_busqueda.php")
    suspend fun guardarBusqueda(
        @Field("id_usuario") idUsuario: Int,
        @Field("termino") termino: String
    ): dataOk

    @FormUrlEncoded
    @POST("alternar_favorito.php")
    suspend fun alternarFavorito(
        @Field("id_usuario") idUsuario: Int,
        @Field("id_producto") idProducto: Int
    ): dataFavoritoRespuesta

    @FormUrlEncoded
    @POST("agregar_carrito.php")
    suspend fun agregarAlCarrito(
        @Field("id_usuario") idUsuario: Int,
        @Field("id_producto") idProducto: Int,
        @Field("cantidad") cantidad: Int,
        @Field("opciones") opciones: String
    ): dataCarritoRespuesta

    @GET("contar_carrito.php")
    suspend fun contarCarrito(@Query("id_usuario") idUsuario: Int): dataCarritoRespuesta

    @GET("obtener_carrito.php")
    suspend fun obtenerCarrito(@Query("id_usuario") idUsuario: Int): dataCarritoDetalle

    @FormUrlEncoded
    @POST("crear_pedido.php")
    suspend fun crearPedido(
        @Field("id_usuario") idUsuario: Int,
        @Field("tipo_entrega") tipoEntrega: String,
        @Field("direccion") direccion: String,
        @Field("referencias") referencias: String
    ): dataPedidoCreado

    @GET("obtener_pedidos.php")
    suspend fun obtenerPedidos(@Query("id_usuario") idUsuario: Int): List<dataPedido>

    // ==================== ENDPOINTS AXEL ====================
    @GET("perfil.php")
    fun obtenerPerfil(): Call<RespuestaApi<Usuario>>

    @GET("ubicacion.php")
    fun obtenerCafeteria(): Call<RespuestaApi<List<Cafeteria>>>

    @GET("preguntas.php")
    fun obtenerPreguntas(): Call<RespuestaApi<List<PreguntaFrecuente>>>

    @GET("direcciones.php")
    fun obtenerDirecciones(): Call<RespuestaApi<List<Direccion>>>

    // ==================== ENDPOINTS MADISON ====================
    @POST("iniciar_sesion.php")
    fun iniciarSesion(@Body datos: clsDatosLoginModelo): Call<clsRespuestaLoginModelo>

    @POST("crear_cuenta.php")
    fun crearCuenta(@Body datos: clsDatosRegistroModelo): Call<clsRespuestaRegistroModelo>

    @POST("recuperar_contrasena.php")
    fun recuperarContrasena(@Body datos: clsDatosRecuperarModelo): Call<clsRespuestaRecuperarModelo>

    @POST("restablecer_contrasena.php")
    fun restablecerContrasena(@Body datos: clsDatosRestablecerModelo): Call<clsRespuestaRestablecerModelo>

    @GET("favoritos/obtener_favoritos.php")
    fun obtenerFavoritos(): Call<clsRespuestaFavoritosModelo>

    @POST("favoritos/agregar_favoritos.php")
    fun agregarFavorito(@Body datos: clsDatosFavoritoModelo): Call<clsRespuestaFavoritoModelo>

    @POST("favoritos/eliminar_favoritos.php")
    fun eliminarFavorito(@Body datos: clsDatosFavoritoModelo): Call<clsRespuestaFavoritoModelo>

    // ==================== ENDPOINTS YESENIA ====================
    @GET("productos.php")
    fun obtenerInicio(
        @Query("accion") accion: String = "inicio",
        @Query("id_usuario") idUsuario: Int = 1
    ): Call<InicioRespuesta>

    @GET("productos.php")
    fun obtenerProductosPorCategoria(
        @Query("accion") accion: String = "categoria",
        @Query("id_categoria") idCategoria: Int,
        @Query("id_usuario") idUsuario: Int = 1
    ): Call<CategoriaRespuesta>

    @GET("buscar.php")
    fun buscarProductos(
        @Query("q") query: String = "",
        @Query("id_usuario") idUsuario: Int = 1
    ): Call<BusquedaRespuesta>

    @POST("favoritos.php")
    fun alternarFavorito(
        @Body datos: FavoritoToggleRequest
    ): Call<FavoritoToggleRespuesta>

    @GET("carrito.php")
    fun obtenerCarritoInicio(
        @Query("id_usuario") idUsuario: Int = 1
    ): Call<CarritoGetRespuesta>

    @POST("carrito.php")
    fun agregarAlCarritoInicio(
        @Body datos: CarritoPostRequest
    ): Call<CarritoPostRespuesta>
    // --- NOTIFICACIONES (notificaciones.php) ---
    @GET("notificaciones.php")
    fun obtenerNotificaciones(
        @Query("id_usuario") idUsuario: Int = 1
    ): Call<NotificacionesRespuesta>
    // Ejemplo de referencia — ajusta ruta, anotación y parámetros a tu ApiService real:
    @GET("carrito.php")
    fun obtenerCarritoBadge(@Query("id_usuario") idUsuario: Int): Call<CarritoGetRespuesta>

    @POST("carrito.php")
    fun agregarProductoAlCarrito(@Body request: CarritoPostRequest): Call<CarritoPostRespuesta>
    //YA PORFA 2.0
    @GET("obtener_perfil.php")
    fun obtenerPerfil(): Call<RespuestaApi<Usuario>>

    @GET("obtener_ubicacion.php")
    fun obtenerCafeteria(): Call<RespuestaApi<List<Cafeteria>>>

    @GET("obtener_preguntas.php")
    fun obtenerPreguntas(): Call<RespuestaApi<List<PreguntaFrecuente>>>

    @GET("obtener_direcciones.php")
    fun obtenerDirecciones(): Call<RespuestaApi<List<Direccion>>>

}