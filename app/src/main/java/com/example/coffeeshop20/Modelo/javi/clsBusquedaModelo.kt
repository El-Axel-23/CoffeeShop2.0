package com.example.coffeeshop20.Modelo.javi

import com.example.coffeeshop20.Redes.RetrofitCliente

class clsBusquedaModelo {

    suspend fun obtenerBusquedas(idUsuario: Int): dataBusquedas {
        return RetrofitCliente.apiService.obtenerBusquedas(idUsuario)
    }
    suspend fun guardarBusqueda(idUsuario: Int, termino: String) {
        RetrofitCliente.apiService.guardarBusqueda(idUsuario, termino)
    }
}