package com.example.coffeeshop20.Modelo.javi

import com.example.coffeeshop20.Redes.RetrofitCliente

class clsMenuModelo {

    suspend fun obtenerCategorias(): List<dataCategoria> {
        val listaFinal = mutableListOf(dataCategoria(0, "Todos"))
        listaFinal.addAll(RetrofitCliente.apiService.obtenerCategorias())
        return listaFinal
    }

    suspend fun obtenerProductos(
        categoriaId: Int,
        buscar: String,
        idUsuario: Int
    ): List<dataProducto> {
        return RetrofitCliente.apiService.obtenerProductos(categoriaId, buscar, idUsuario)
    }

    suspend fun alternarFavorito(idUsuario: Int, idProducto: Int): Boolean {
        return RetrofitCliente.apiService.alternarFavorito(idUsuario, idProducto).esFavorito
    }

    suspend fun contarCarrito(idUsuario: Int): Int {
        return RetrofitCliente.apiService.contarCarrito(idUsuario).cantidadTotal
    }
}
