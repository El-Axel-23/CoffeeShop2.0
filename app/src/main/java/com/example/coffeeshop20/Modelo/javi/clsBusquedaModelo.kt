package com.example.coffeeshop20.Modelo.javi

import com.example.coffeeshop20.Redes.RetrofitCliente

class clsBusquedaModelo {

    private val modeloMenu = clsMenuModelo()

    // Obtener búsquedas recientes y populares
    suspend fun obtenerBusquedas(
        idUsuario: Int
    ): dataBusquedas {

        return RetrofitCliente.apiService.obtenerBusquedas(idUsuario)
    }

    // Buscar productos
    suspend fun buscarProductos(
        termino: String,
        idUsuario: Int
    ): List<dataProducto> {

        return modeloMenu.obtenerProductos(
            0,
            termino,
            idUsuario
        )
    }

    // Guardar búsqueda confirmada
    suspend fun guardarBusqueda(
        idUsuario: Int,
        termino: String
    ) {

        RetrofitCliente.apiService.guardarBusqueda(
            idUsuario,
            termino
        )
    }

    // Agregar o eliminar favorito
    suspend fun alternarFavorito(
        idUsuario: Int,
        idProducto: Int
    ): Boolean {

        return modeloMenu.alternarFavorito(
            idUsuario,
            idProducto
        )
    }
}