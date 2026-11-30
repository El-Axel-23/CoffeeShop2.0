package com.example.coffeeshop20.Presentador.javi

import com.example.coffeeshop20.Modelo.javi.clsDetalleModelo
import com.example.coffeeshop20.Modelo.javi.dataProductoDetalle
import com.example.coffeeshop20.Redes.ErroresApi
import com.example.coffeeshop20.Vista.javi.ProductoDetalleActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsDetallePresentador(private val vista: ProductoDetalleActivity) {

    private val modelo = clsDetalleModelo()
    private val idUsuario = 1
    private var producto: dataProductoDetalle? = null
    private var agregando = false

    fun cargarProducto(idProducto: Int) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val detalle = modelo.obtenerProducto(idProducto, idUsuario)
                producto = detalle
                vista.mostrarProducto(detalle)
            } catch (e: Exception) {
                vista.mostrarError(ErroresApi.mensaje(e))
            }
        }
    }
    fun cambioSeleccion(idsSeleccionados: List<Int>) {
        val detalle = producto ?: return
        val extras = detalle.opciones
            .filter { idsSeleccionados.contains(it.idOpcion) }
            .sumOf { it.precioExtra }
        vista.mostrarPrecio(detalle.precio + extras)
    }
    fun alternarFavorito() {
        val detalle = producto ?: return
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val esFavorito = modelo.alternarFavorito(idUsuario, detalle.idProducto)
                detalle.esFavorito = esFavorito
                vista.mostrarFavorito(esFavorito)
            } catch (e: Exception) {
                vista.mostrarError(ErroresApi.mensaje(e))
            }
        }
    }
    fun agregarAlCarrito(idsSeleccionados: List<Int>) {
        val detalle = producto ?: return
        if (agregando) return // evita agregar dos veces
        agregando = true
        CoroutineScope(Dispatchers.Main).launch {
            try {
                modelo.agregarAlCarrito(idUsuario, detalle.idProducto, 1, idsSeleccionados.joinToString(","))
                vista.productoAgregado(detalle.nombre)
            } catch (e: Exception) {
                vista.mostrarError(ErroresApi.mensaje(e))
            } finally {
                agregando = false
            }
        }
    }
}