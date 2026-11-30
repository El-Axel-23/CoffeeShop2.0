package com.example.coffeeshop20.Presentador.javi

import com.example.coffeeshop20.Modelo.javi.clsPedidosModelo
import com.example.coffeeshop20.Redes.ErroresApi
import com.example.coffeeshop20.Vista.javi.PedidosActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsPedidosPresentador(private val vista: PedidosActivity) {

    private val modelo = clsPedidosModelo()
    private val idUsuario = 1
    fun cargarPedidos() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val pedidos = modelo.obtenerPedidos(idUsuario)
                vista.mostrarPedidos(pedidos)
            } catch (e: Exception) {
                vista.mostrarError(ErroresApi.mensaje(e))
            }
        }
        actualizarContadorCarrito()
    }
    private fun actualizarContadorCarrito() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                vista.mostrarContadorCarrito(modelo.contarCarrito(idUsuario))
            } catch (e: Exception) {
                // No es crítico: si falla, el numerito simplemente no aparece
            }
        }
    }
}
