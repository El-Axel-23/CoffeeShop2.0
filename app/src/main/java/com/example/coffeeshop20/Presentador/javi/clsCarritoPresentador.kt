package com.example.coffeeshop20.Presentador.javi

import com.example.coffeeshop20.Modelo.javi.clsCarritoModelo
import com.example.coffeeshop20.Modelo.javi.dataCarritoDetalle
import com.example.coffeeshop20.Vista.javi.CarritoActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import retrofit2.HttpException

class clsCarritoPresentador(private val vista: CarritoActivity) {

    private val modelo = clsCarritoModelo()
    private val idUsuario = 1
    private var carrito = dataCarritoDetalle()
    private var enviandoPedido = false
    fun cargarCarrito() {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                carrito = modelo.obtenerCarrito(idUsuario)
                vista.mostrarCarrito(carrito)
            } catch (e: Exception) {
                vista.mostrarError(mensajeDeError(e))
            }
        }
    }
    fun abrirPago() {
        if (carrito.items.isNotEmpty()) {
            vista.mostrarOpcionesPago(carrito.total)
        }
    }
    fun confirmarPedido(tipoEntrega: String, direccion: String, referencias: String) {
        if (enviandoPedido) return // evita crear el pedido dos veces si tocan el botón rápido

        if (tipoEntrega == "domicilio" && direccion.isBlank()) {
            vista.mostrarError("Escribe tu dirección de entrega")
            return
        }

        enviandoPedido = true
        vista.mostrarEnviando(true)
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val pedido = modelo.crearPedido(idUsuario, tipoEntrega, direccion.trim(), referencias.trim())
                vista.irAConfirmacion(pedido)
            } catch (e: Exception) {
                vista.mostrarError(mensajeDeError(e))
            } finally {
                enviandoPedido = false
                vista.mostrarEnviando(false)
            }
        }
    }
    // Si el servidor responde con error (400, 500...), saca el mensaje que mandó el PHP
    private fun mensajeDeError(e: Exception): String {
        if (e is HttpException) {
            try {
                val cuerpo = e.response()?.errorBody()?.string()
                if (!cuerpo.isNullOrEmpty()) {
                    val mensaje = Json.parseToJsonElement(cuerpo).jsonObject["error"]?.jsonPrimitive?.content
                    if (!mensaje.isNullOrEmpty()) return mensaje
                }
            } catch (ex: Exception) {
            }
        }
        return "Error: " + e.localizedMessage
    }
}
