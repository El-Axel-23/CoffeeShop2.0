package com.example.coffeeshop20.Presentador.YeseniaPresenter

import com.example.coffeeshop20.Interface.ApiService
import com.example.coffeeshop20.Modelo.YeseniaModelo.CarritoGetRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.CarritoPostRequest
import com.example.coffeeshop20.Modelo.YeseniaModelo.CarritoPostRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.CategoriaRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.FavoritoToggleRequest
import com.example.coffeeshop20.Modelo.YeseniaModelo.FavoritoToggleRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.InicioRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.ProductoItem
import com.example.coffeeshop20.Vista.YeseniaActivity.InicioActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class InicioPresenter(
    private val vista: InicioActivity,
    private val apiService: ApiService
) {

    fun cargarInicio(idUsuario: Int) {
        apiService.obtenerInicio(accion = "inicio", idUsuario = idUsuario)
            .enqueue(object : Callback<InicioRespuesta> {
                override fun onResponse(
                    call: Call<InicioRespuesta>,
                    response: Response<InicioRespuesta>
                ) {
                    val body = response.body()
                    if (response.isSuccessful && body != null && body.success) {
                        vista.mostrarCategorias(body.categorias)
                        vista.mostrarDestacados(body.destacados)
                        vista.mostrarMenuCompleto(body.menuCompleto)
                    } else {
                        vista.mostrarMensaje(body?.error ?: "No se pudo cargar el inicio")
                    }
                }

                override fun onFailure(call: Call<InicioRespuesta>, t: Throwable) {
                    vista.mostrarMensaje("Error de conexión: ${t.localizedMessage ?: "sin red"}")
                }
            })
        cargarCantidadCarrito(idUsuario)
    }

    fun filtrarPorCategoria(idCategoria: Int, idUsuario: Int) {
        apiService.obtenerProductosPorCategoria(
            accion = "categoria",
            idCategoria = idCategoria,
            idUsuario = idUsuario
        ).enqueue(object : Callback<CategoriaRespuesta> {
            override fun onResponse(
                call: Call<CategoriaRespuesta>,
                response: Response<CategoriaRespuesta>
            ) {
                val body = response.body()
                if (response.isSuccessful && body != null && body.success) {
                    vista.mostrarMenuCompleto(body.productos)
                } else {
                    vista.mostrarMensaje(body?.error ?: "No se pudo filtrar")
                }
            }

            override fun onFailure(call: Call<CategoriaRespuesta>, t: Throwable) {
                vista.mostrarMensaje("Error al filtrar: ${t.localizedMessage ?: "sin red"}")
            }
        })
    }

    fun alternarFavorito(producto: ProductoItem, idUsuario: Int) {
        val req = FavoritoToggleRequest(
            idUsuario = idUsuario,
            idProducto = producto.idProducto
        )
        apiService.alternarFavorito(req).enqueue(object : Callback<FavoritoToggleRespuesta> {
            override fun onResponse(
                call: Call<FavoritoToggleRespuesta>,
                response: Response<FavoritoToggleRespuesta>
            ) {
                val body = response.body()
                if (response.isSuccessful && body != null && body.success) {
                    producto.esFavorito = if (producto.esFavorito == 1) 0 else 1
                    vista.mostrarMensaje(body.accion ?: "Favoritos actualizado")
                } else {
                    vista.mostrarMensaje("No se pudo actualizar favorito")
                }
            }

            override fun onFailure(call: Call<FavoritoToggleRespuesta>, t: Throwable) {
                vista.mostrarMensaje("Error de conexión al guardar favorito")
            }
        })
    }

    fun agregarAlCarrito(producto: ProductoItem, idUsuario: Int, cantidad: Int = 1) {
        val req = CarritoPostRequest(
            idUsuario = idUsuario,
            idProducto = producto.idProducto,
            cantidad = cantidad
        )
        apiService.agregarAlCarrito(req).enqueue(object : Callback<CarritoPostRespuesta> {
            override fun onResponse(
                call: Call<CarritoPostRespuesta>,
                response: Response<CarritoPostRespuesta>
            ) {
                val body = response.body()
                if (response.isSuccessful && body != null && body.success) {
                    vista.mostrarMensaje(body.mensaje ?: "Agregado al carrito")
                    cargarCantidadCarrito(idUsuario)
                } else {
                    vista.mostrarMensaje(body?.mensaje ?: "No se pudo agregar al carrito")
                }
            }

            override fun onFailure(call: Call<CarritoPostRespuesta>, t: Throwable) {
                vista.mostrarMensaje("Error de conexión al agregar al carrito")
            }
        })
    }

    fun cargarCantidadCarrito(idUsuario: Int) {
        apiService.obtenerCarrito(idUsuario).enqueue(object : Callback<CarritoGetRespuesta> {
            override fun onResponse(
                call: Call<CarritoGetRespuesta>,
                response: Response<CarritoGetRespuesta>
            ) {
                val body = response.body()
                if (response.isSuccessful && body != null && body.success) {
                    vista.actualizarBadgeCarrito(body.cantidadBadge)
                }
            }

            override fun onFailure(call: Call<CarritoGetRespuesta>, t: Throwable) {
                // Silencioso para no interrumpir la vista si falla el badge
            }
        })
    }
}