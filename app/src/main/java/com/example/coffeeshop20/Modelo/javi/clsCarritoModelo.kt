package com.example.coffeeshop20.Modelo.javi

import com.example.coffeeshop20.Redes.RetrofitCliente
import retrofit2.Call

class clsCarritoModelo {

    private val api = RetrofitCliente.apiService

    // Obtener productos del carrito
    fun obtenerCarrito(
        idUsuario: Int
    ): Call<dataCarritoDetalle> {

        return api.obtenerCarrito(idUsuario)
    }

    // Crear pedido
    fun crearPedido(
        datos: dataSolicitudPedido
    ): Call<dataPedidoCreado> {

        return api.crearPedido(datos)
    }

    // Eliminar producto del carrito
    fun eliminarProducto(
        idItem: Int
    ): Call<Void> {

        return api.eliminarProductoCarrito(
            dataEliminarCarrito(idItem)
        )
    }
}