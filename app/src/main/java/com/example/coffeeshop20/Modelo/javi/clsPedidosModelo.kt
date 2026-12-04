package com.example.coffeeshop20.Modelo.javi

import com.example.coffeeshop20.Redes.RetrofitCliente

class clsPedidosModelo {

    suspend fun obtenerPedidos(idUsuario: Int): List<dataPedido> {
        return RetrofitCliente.apiService.obtenerPedidos(idUsuario)
    }

    suspend fun contarCarrito(idUsuario: Int): Int {
        return RetrofitCliente.apiService.contarCarrito(idUsuario).cantidadTotal
    }
}
