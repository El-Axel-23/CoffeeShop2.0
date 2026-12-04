package com.example.coffeeshop20.Modelo.javi

import com.example.coffeeshop20.Redes.RetrofitCliente

class clsDetalleModelo {

    suspend fun obtenerProducto(idProducto: Int, idUsuario: Int): dataProductoDetalle {
        return RetrofitCliente.apiService.obtenerProducto(idProducto, idUsuario)
    }

    suspend fun alternarFavorito(idUsuario: Int, idProducto: Int): Boolean {
        return RetrofitCliente.apiService.alternarFavorito(idUsuario, idProducto).esFavorito
    }

    suspend fun agregarAlCarrito(
        idUsuario: Int,
        idProducto: Int,
        cantidad: Int,
        opciones: String
    ): Int {
        return RetrofitCliente.apiService.agregarAlCarrito(
            idUsuario,
            idProducto,
            cantidad,
            opciones
        ).cantidadTotal
    }
}
