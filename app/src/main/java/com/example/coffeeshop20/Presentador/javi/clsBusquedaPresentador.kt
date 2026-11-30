package com.example.coffeeshop20.Presentador.javi

import com.example.coffeeshop20.Modelo.javi.clsBusquedaModelo
import com.example.coffeeshop20.Redes.ErroresApi
import com.example.coffeeshop20.Vista.javi.BusquedaActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class clsBusquedaPresentador(private val vista: BusquedaActivity) {

    private val modelo = clsBusquedaModelo()
    private val idUsuario = 1
    fun cargarBusquedas() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val busquedas = modelo.obtenerBusquedas(idUsuario)
                vista.mostrarBusquedas(busquedas.recientes, busquedas.populares)
            } catch (e: Exception) {
                vista.mostrarError(ErroresApi.mensaje(e))
            }
        }
    }
    fun confirmarBusqueda(texto: String) {
        val termino = texto.trim()
        if (termino.isNotEmpty()) {
            guardarBusqueda(termino)
        }
        vista.devolverTermino(termino)
    }
    private fun guardarBusqueda(termino: String) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                modelo.guardarBusqueda(idUsuario, termino)
            } catch (e: Exception) {
                // No es crítico: si no se guarda el historial, la búsqueda sigue funcionando
            }
        }
    }
}
