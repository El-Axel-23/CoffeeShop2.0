package com.example.coffeeshop20.Presentador.javi

import com.example.coffeeshop20.Modelo.javi.clsMenuModelo
import com.example.coffeeshop20.Modelo.javi.dataProducto
import com.example.coffeeshop20.Redes.ErroresApi
import com.example.coffeeshop20.Vista.javi.MenuActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class clsMenuPresentador(private val vista: MenuActivity) {

    private val modelo = clsMenuModelo()
    private val idUsuario = 1
    private var categoriaActual = 0
    private var textoBusqueda = ""
    private var cargaProductos: Job? = null
    fun iniciar() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                vista.mostrarCategorias(modelo.obtenerCategorias())
                cargarProductos()
                actualizarContadorCarrito()
            } catch (e: Exception) {
                vista.mostrarError(ErroresApi.mensaje(e))
            }
        }
    }
    fun refrescar() {
        cargarProductos()
        actualizarContadorCarrito()
    }
    fun seleccionarCategoria(categoriaId: Int) {
        categoriaActual = categoriaId
        cargarProductos()
    }
    fun buscar(texto: String) {
        textoBusqueda = texto.trim()
        categoriaActual = 0
        vista.marcarCategoria(0)
        cargarProductos()
    }

    fun limpiarBusqueda() {
        textoBusqueda = ""
        cargarProductos()
    }
    private fun cargarProductos() {
        cargaProductos?.cancel()
        cargaProductos = CoroutineScope(Dispatchers.Main).launch {
            try {
                val productos = modelo.obtenerProductos(categoriaActual, textoBusqueda, idUsuario)
                vista.mostrarProductos(productos, textoBusqueda.isNotEmpty())
            } catch (e: Exception) {
                vista.mostrarError(ErroresApi.mensaje(e))
            }
        }
    }
    fun alternarFavorito(producto: dataProducto) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val esFavorito = modelo.alternarFavorito(idUsuario, producto.idProducto)
                vista.actualizarFavorito(producto.idProducto, esFavorito)
            } catch (e: Exception) {
                vista.mostrarError(ErroresApi.mensaje(e))
            }
        }
    }
    fun actualizarContadorCarrito() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                vista.mostrarContadorCarrito(modelo.contarCarrito(idUsuario))
            } catch (e: Exception) {
                // No es crítico: si falla, se queda el numerito anterior
            }
        }
    }
}