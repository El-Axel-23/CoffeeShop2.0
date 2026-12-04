package com.example.coffeeshop20.Interface

import com.example.coffeeshop20.Modelo.AxelModels.Cafeteria
import com.example.coffeeshop20.Modelo.AxelModels.Direccion
import com.example.coffeeshop20.Modelo.AxelModels.PreguntaFrecuente
import com.example.coffeeshop20.Modelo.AxelModels.RespuestaApi
import com.example.coffeeshop20.Modelo.AxelModels.Usuario
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosCerrarSesion
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosFavoritoModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosLoginModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosRecuperarModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosRegistroModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosRestablecerModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsGoogleModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsSolicitudNonceModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaNonceModelo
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
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosDireccionModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaDireccionModelo
import com.example.coffeeshop20.Modelo.javi.dataSolicitudPedido
import com.example.coffeeshop20.Modelo.javi.dataEliminarCarrito
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface ApiService {

    // ==================== ENDPOINTS JAVI ====================

    @GET("apis/obtener_categorias.php")
    suspend fun obtenerCategorias(): List<dataCategoria>

    @GET("apis/obtener_productos.php")
    suspend fun obtenerProductos(
        @Query("categoria_id") categoriaId: Int,
        @Query("buscar") buscar: String,
        @Query("id_usuario") idUsuario: Int
    ): List<dataProducto>


    @GET("apis/obtener_producto.php")
    suspend fun obtenerProducto(
        @Query("id_producto") idProducto: Int,
        @Query("id_usuario") idUsuario: Int
    ): dataProductoDetalle

    @GET("apis/obtener_busquedas.php")
    suspend fun obtenerBusquedas(
        @Query("id_usuario") idUsuario: Int
    ): dataBusquedas

    @FormUrlEncoded
    @POST("apis/guardar_busqueda.php")
    suspend fun guardarBusqueda(
        @Field("id_usuario") idUsuario: Int,
        @Field("termino") termino: String
    ): dataOk

    @FormUrlEncoded
    @POST("apis/alternar_favorito.php")
    suspend fun alternarFavorito(
        @Field("id_usuario") idUsuario: Int,
        @Field("id_producto") idProducto: Int
    ): dataFavoritoRespuesta

    @FormUrlEncoded
    @POST("apis/agregar_carrito.php")
    suspend fun agregarAlCarrito(
        @Field("id_usuario") idUsuario: Int,
        @Field("id_producto") idProducto: Int,
        @Field("cantidad") cantidad: Int,
        @Field("opciones") opciones: String
    ): dataCarritoRespuesta

    @GET("apis/contar_carrito.php")
    suspend fun contarCarrito(
        @Query("id_usuario") idUsuario: Int
    ): dataCarritoRespuesta

    // Obtener carrito
    @GET("apis/obtener_carrito.php")
    fun obtenerCarrito(
        @Query("id_usuario") idUsuario: Int
    ): Call<dataCarritoDetalle>

    // Crear pedido
    @POST("apis/crear_pedido.php")
    fun crearPedido(
        @Body datos: dataSolicitudPedido
    ): Call<dataPedidoCreado>

    @GET("apis/obtener_pedidos.php")
    suspend fun obtenerPedidos(
        @Query("id_usuario") idUsuario: Int
    ): List<dataPedido>

    // Eliminar producto del carrito
    @POST("apis/eliminar_carrito.php")
    fun eliminarProductoCarrito(
        @Body datos: dataEliminarCarrito
    ): Call<Void>


    // ==================== ENDPOINTS AXEL ====================

    @GET("perfil/obtener_perfil.php")
    fun obtenerPerfil(): Call<RespuestaApi<Usuario>>

    @GET("ubicacion/obtener_ubicacion.php")
    fun obtenerCafeteria(): Call<RespuestaApi<List<Cafeteria>>>

    @GET("ayuda/obtener_preguntas.php")
    fun obtenerPreguntas(): Call<RespuestaApi<List<PreguntaFrecuente>>>

    @GET("perfil/obtener_direcciones.php")
    fun obtenerDirecciones(): Call<RespuestaApi<List<Direccion>>>


    // ==================== ENDPOINTS MADISON ====================

    // Iniciar sesión
    @POST("Login/iniciar_sesion.php")
    fun iniciarSesion(@Body datos: clsDatosLoginModelo): Call<clsRespuestaLoginModelo>

    // Crear cuenta
    @POST("Login/crear_cuenta.php")
    fun crearCuenta(@Body datos: clsDatosRegistroModelo): Call<clsRespuestaRegistroModelo>

    // Solicitar código de seguridad de Google
    @POST("Login/iniciar_google.php")
    fun solicitarNonceGoogle(@Body datos: clsSolicitudNonceModelo): Call<clsRespuestaNonceModelo>

    // Iniciar sesión o registrarse con Google
    @POST("Login/iniciar_google.php")
    fun iniciarGoogle(@Body datos: clsGoogleModelo): Call<clsRespuestaLoginModelo>

    // Recuperar contraseña mediante correo
    @POST("Login/recuperar_contrasena.php")
    fun recuperarContrasena(@Body datos: clsDatosRecuperarModelo): Call<clsRespuestaRecuperarModelo>

    // Restablecer contraseña
    @POST("Login/restablecer_contrasena.php")
    fun restablecerContrasena(@Body datos: clsDatosRestablecerModelo): Call<clsRespuestaRestablecerModelo>

    // Cerrar sesión
    @POST("Login/cerrar_sesion.php")
    fun cerrarSesion(@Body datos: clsDatosCerrarSesion): Call<clsRespuestaRegistroModelo>

    // Obtener favoritos
    @GET("favoritos/obtener_favoritos.php")
    fun obtenerFavoritos(): Call<clsRespuestaFavoritosModelo>

    // Agregar favorito
    @POST("favoritos/agregar_favoritos.php")
    fun agregarFavorito(@Body datos: clsDatosFavoritoModelo): Call<clsRespuestaFavoritoModelo>

    // Eliminar favorito
    @POST("favoritos/eliminar_favoritos.php")
    fun eliminarFavorito(@Body datos: clsDatosFavoritoModelo): Call<clsRespuestaFavoritoModelo>


    // ==================== ENDPOINTS YESENIA ====================

    @GET("Inicio/productos.php")
    fun obtenerInicio(
        @Query("accion") accion: String = "inicio",
        @Query("id_usuario") idUsuario: Int = 0): Call<InicioRespuesta>

    @GET("Inicio/productos.php")
    fun obtenerProductosPorCategoria(
        @Query("accion") accion: String = "categoria",
        @Query("id_categoria") idCategoria: Int,
        @Query("id_usuario") idUsuario: Int = 0): Call<CategoriaRespuesta>

    @GET("Inicio/buscar.php")
    fun buscarProductos(
        @Query("q") query: String = "", @Query("id_usuario") idUsuario: Int = 0): Call<BusquedaRespuesta>

    @POST("Inicio/favoritos.php")
    fun alternarFavorito(@Body datos: FavoritoToggleRequest): Call<FavoritoToggleRespuesta>

    @GET("Inicio/carrito.php")
    fun obtenerCarritoInicio(@Query("id_usuario") idUsuario: Int = 0): Call<CarritoGetRespuesta>

    @POST("Inicio/carrito.php")
    fun agregarAlCarritoInicio(@Body datos: CarritoPostRequest): Call<CarritoPostRespuesta>

    @GET("Notificaciones/notificaciones.php")
    fun obtenerNotificaciones(@Query("id_usuario") idUsuario: Int = 0): Call<NotificacionesRespuesta>

    @GET("Inicio/carrito.php")
    fun obtenerCarritoBadge(@Query("id_usuario") idUsuario: Int): Call<CarritoGetRespuesta>

    @POST("Inicio/carrito.php")
    fun agregarProductoAlCarrito(@Body request: CarritoPostRequest): Call<CarritoPostRespuesta>

    // Consultar dirección principal
    @GET("perfil/direccion_principal.php")
    fun obtenerDireccionPrincipal(): Call<clsRespuestaDireccionModelo>

    // Actualizar dirección principal
    @POST("perfil/direccion_principal.php")
    fun actualizarDireccionPrincipal(
        @Body datos: clsDatosDireccionModelo
    ): Call<clsRespuestaDireccionModelo>

}