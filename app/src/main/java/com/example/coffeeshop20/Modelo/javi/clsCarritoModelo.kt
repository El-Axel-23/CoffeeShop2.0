package com.example.coffeeshop20.Modelo.javi

import com.example.coffeeshop20.Redes.RetrofitCliente

class clsCarritoModelo {

    suspend fun obtenerCarrito(idUsuario: Int): dataCarritoDetalle {
        return RetrofitCliente.apiService.obtenerCarrito(idUsuario)
    }
    suspend fun crearPedido(idUsuario: Int, tipoEntrega: String, direccion: String, referencias: String): dataPedidoCreado {
        return RetrofitCliente.apiService.crearPedido(idUsuario, tipoEntrega, direccion, referencias)
    }
}