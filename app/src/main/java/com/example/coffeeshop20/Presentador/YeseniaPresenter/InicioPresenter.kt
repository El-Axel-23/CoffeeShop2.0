package com.example.coffeeshop20.Presentador.YeseniaPresenter

import com.example.coffeeshop20.Interface.ApiService
import com.example.coffeeshop20.Modelo.YeseniaModelo.CarritoGetRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.CarritoPostRequest
import com.example.coffeeshop20.Modelo.YeseniaModelo.CarritoPostRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.CategoriaRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.FavoritoToggleRequest
import com.example.coffeeshop20.Modelo.YeseniaModelo.FavoritoToggleRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.InicioRespuesta
import com.example.coffeeshop20.Vista.YeseniaActivity.InicioActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class InicioPresenter(
    private val vista: InicioActivity,
    private val apiService: ApiService
) {

    private var inicio: Call<InicioRespuesta>? = null
    private var filtro: Call<CategoriaRespuesta>? = null
    fun cancelarFiltro() { filtro?.cancel() }
    fun cancelar() { inicio?.cancel(); cancelarFiltro() }

    fun cargarInicio(idUsuario: Int = 0) {
        inicio?.cancel()
        inicio = apiService.obtenerInicio(accion = "inicio", idUsuario = idUsuario)
        inicio?.enqueue(object : Callback<InicioRespuesta> {
            override fun onResponse(
                call: Call<InicioRespuesta>,
                response: Response<InicioRespuesta>
            ) {
                if (call.isCanceled || vista.isFinishing || vista.isDestroyed) return
                val body = response.body()
                if (response.isSuccessful && body != null && body.success) {
                    vista.mostrarDatosInicio(
                        categorias = body.categorias,
                        populares = body.destacados,
                        recomendados = body.menuCompleto
                    )
                } else {
                    vista.mostrarErrorInicio(body?.error ?: "No se pudo cargar el inicio (${response.code()}).")
                }
            }

            override fun onFailure(call: Call<InicioRespuesta>, t: Throwable) {
                if (call.isCanceled || vista.isFinishing || vista.isDestroyed) return
                vista.mostrarErrorInicio(
                    "No se pudo cargar el catálogo. Comprueba la conexión e inténtalo de nuevo."
                )
            }
        })
    }

    fun filtrarPorCategoria(idCategoria: Int, idUsuario: Int = 0) {
        cancelarFiltro()
        filtro = apiService.obtenerProductosPorCategoria(
            accion = "categoria",
            idCategoria = idCategoria,
            idUsuario = idUsuario
        )
        filtro?.enqueue(object : Callback<CategoriaRespuesta> {
            override fun onResponse(
                call: Call<CategoriaRespuesta>,
                response: Response<CategoriaRespuesta>
            ) {
                if (call.isCanceled || vista.isFinishing || vista.isDestroyed) return
                val body = response.body()
                if (response.isSuccessful && body != null && body.success) {
                    vista.mostrarProductosCategoria(body.productos)
                } else {
                    vista.mostrarMensaje(
                        body?.error ?: "No se pudieron cargar productos de la categoría"
                    )
                }
            }

            override fun onFailure(call: Call<CategoriaRespuesta>, t: Throwable) {
                if (call.isCanceled || vista.isFinishing || vista.isDestroyed) return
                vista.mostrarMensaje(
                    "Error de red al filtrar: ${t.localizedMessage ?: "sin conexión"}"
                )
            }
        })
    }

    fun cargarCantidadCarrito(idUsuario: Int = 0) {
        if (idUsuario <= 0) return
        apiService.obtenerCarritoBadge(idUsuario = idUsuario)
            .enqueue(object : Callback<CarritoGetRespuesta> {
                override fun onResponse(
                    call: Call<CarritoGetRespuesta>,
                    response: Response<CarritoGetRespuesta>
                ) {
                    if (call.isCanceled || vista.isFinishing || vista.isDestroyed) return
                    val body = response.body()
                    if (response.isSuccessful && body != null && body.success) {
                        vista.actualizarBadgeCarrito(body.cantidadBadge)
                    }
                }

                override fun onFailure(
                    call: Call<CarritoGetRespuesta>,
                    t: Throwable
                ) {
                    // No interrumpe la vista si falla la consulta del badge
                }
            })
    }

    fun agregarProducto(idProducto: Int, cantidad: Int = 1, idUsuario: Int = 0) {
        if (idUsuario <= 0) return
        val request = CarritoPostRequest(
            idUsuario = idUsuario,
            idProducto = idProducto,
            cantidad = cantidad
        )
        apiService.agregarProductoAlCarrito(request)
            .enqueue(object : Callback<CarritoPostRespuesta> {
                override fun onResponse(
                    call: Call<CarritoPostRespuesta>,
                    response: Response<CarritoPostRespuesta>
                ) {
                    if (call.isCanceled || vista.isFinishing || vista.isDestroyed) return
                    val body = response.body()
                    if (response.isSuccessful && body != null && body.success) {
                        vista.mostrarMensaje(body.mensaje ?: "Producto agregado al carrito")
                        cargarCantidadCarrito(idUsuario)
                    } else {
                        vista.mostrarMensaje("No se pudo agregar el producto")
                    }
                }

                override fun onFailure(call: Call<CarritoPostRespuesta>, t: Throwable) {
                    if (call.isCanceled || vista.isFinishing || vista.isDestroyed) return
                    vista.mostrarMensaje(
                        "Error al agregar al carrito: ${t.localizedMessage ?: "sin conexión"}"
                    )
                }
            })
    }

    fun alternarFavorito(idProducto: Int, idUsuario: Int = 0) {
        if (idUsuario <= 0) return
        val request = FavoritoToggleRequest(
            idUsuario = idUsuario,
            idProducto = idProducto
        )
        apiService.alternarFavorito(request)
            .enqueue(object : Callback<FavoritoToggleRespuesta> {
                override fun onResponse(
                    call: Call<FavoritoToggleRespuesta>,
                    response: Response<FavoritoToggleRespuesta>
                ) {
                    if (call.isCanceled || vista.isFinishing || vista.isDestroyed) return
                    val body = response.body()
                    if (response.isSuccessful && body != null && body.success) {
                        cargarInicio(idUsuario)
                    } else {
                        vista.mostrarMensaje("No se pudo actualizar favorito")
                    }
                }

                override fun onFailure(call: Call<FavoritoToggleRespuesta>, t: Throwable) {
                    if (call.isCanceled || vista.isFinishing || vista.isDestroyed) return
                    vista.mostrarMensaje(
                        "Error al actualizar favorito: ${t.localizedMessage ?: "sin conexión"}"
                    )
                }
            })
    }
}