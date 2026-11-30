package com.example.coffeeshop20.Presentador.YeseniaPresenter

import com.example.coffeeshop20.Interface.ApiService
import com.example.coffeeshop20.Modelo.*
import com.example.coffeeshop20.Modelo.YeseniaModelo.CategoriaRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.InicioRespuesta
import com.example.coffeeshop20.Vista.YeseniaActivity.InicioActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import com.example.coffeeshop20.Modelo.YeseniaModelo.ProductoItem
import com.example.coffeeshop20.Modelo.YeseniaModelo.FavoritoToggleRequest
import com.example.coffeeshop20.Modelo.YeseniaModelo.FavoritoToggleRespuesta

import com.example.coffeeshop20.Modelo.YeseniaModelo.CarritoPostRequest
import com.example.coffeeshop20.Modelo.YeseniaModelo.CarritoPostRespuesta
import com.example.coffeeshop20.Modelo.YeseniaModelo.CarritoGetRespuesta

class InicioPresenter(
    private val vista: InicioActivity,
    private val apiService: ApiService
) {

    fun cargarInicio(idUsuario: Int) {
        apiService.obtenerInicio("inicio", idUsuario).enqueue(object : Callback<InicioRespuesta> {
            override fun onResponse(call: Call<InicioRespuesta>, response: Response<InicioRespuesta>) {
                val body = response.body()
                if (response.isSuccessful && body != null && body.success) {
                    vista.mostrarCategorias(body.categorias)
                    vista.mostrarDestacados(body.destacados)
                    vista.mostrarMenuCompleto(body.menuCompleto)
                } else {
                    vista.mostrarMensaje(body?.error ?: "Error al cargar productos")
                }
            }

            override fun onFailure(call: Call<InicioRespuesta>, t: Throwable) {
                vista.mostrarMensaje("Error de red: ${t.message}")
            }
        })
        cargarBadgeCarrito(idUsuario)
    }

    fun filtrarPorCategoria(idCategoria: Int, idUsuario: Int) {
        if (idCategoria == 0) {
            cargarInicio(idUsuario)
            return
        }

        apiService.obtenerProductosPorCategoria("categoria", idCategoria, idUsuario)
            .enqueue(object : Callback<CategoriaRespuesta> {
                override fun onResponse(call: Call<CategoriaRespuesta>, response: Response<CategoriaRespuesta>) {
                    val body = response.body()
                    if (response.isSuccessful && body != null && body.success) {
                        vista.mostrarMenuCompleto(body.productos)
                    } else {
                        vista.mostrarMensaje(body?.error ?: "No se pudo filtrar")
                    }
                }

                override fun onFailure(call: Call<CategoriaRespuesta>, t: Throwable) {
                    vista.mostrarMensaje("Error de conexión: ${t.message}")
                }
            })
    }

    fun toggleFavorito(producto: ProductoItem, idUsuario: Int) {
        val request = FavoritoToggleRequest(idUsuario = idUsuario, idProducto = producto.idProducto)
        apiService.alternarFavorito(request).enqueue(object : Callback<FavoritoToggleRespuesta> {
            override fun onResponse(call: Call<FavoritoToggleRespuesta>, response: Response<FavoritoToggleRespuesta>) {
                val body = response.body()
                if (response.isSuccessful && body != null && body.success) {
                    producto.esFavorito = if (body.accion == "agregado") 1 else 0
                    val msg = if (body.accion == "agregado") "Agregado a favoritos" else "Eliminado de favoritos"
                    vista.mostrarMensaje(msg)
                }
            }

            override fun onFailure(call: Call<FavoritoToggleRespuesta>, t: Throwable) {
                vista.mostrarMensaje("No se pudo actualizar favorito")
            }
        })
    }

    fun agregarAlCarrito(producto: ProductoItem, idUsuario: Int) {
        val request = CarritoPostRequest(idUsuario = idUsuario, idProducto = producto.idProducto, cantidad = 1)
        apiService.agregarAlCarrito(request).enqueue(object : Callback<CarritoPostRespuesta> {
            override fun onResponse(call: Call<CarritoPostRespuesta>, response: Response<CarritoPostRespuesta>) {
                val body = response.body()
                if (response.isSuccessful && body != null && body.success) {
                    vista.mostrarMensaje(body.mensaje ?: "Producto añadido")
                    cargarBadgeCarrito(idUsuario)
                }
            }

            override fun onFailure(call: Call<CarritoPostRespuesta>, t: Throwable) {
                vista.mostrarMensaje("No se pudo agregar al carrito")
            }
        })
    }

    fun cargarBadgeCarrito(idUsuario: Int) {
        apiService.obtenerCarrito(idUsuario).enqueue(object : Callback<CarritoGetRespuesta> {
            override fun onResponse(call: Call<CarritoGetRespuesta>, response: Response<CarritoGetRespuesta>) {
                val body = response.body()
                if (response.isSuccessful && body != null && body.success) {
                    vista.actualizarBadgeCarrito(body.cantidadBadge)
                }
            }

            override fun onFailure(call: Call<CarritoGetRespuesta>, t: Throwable) {}
        })
    }
}