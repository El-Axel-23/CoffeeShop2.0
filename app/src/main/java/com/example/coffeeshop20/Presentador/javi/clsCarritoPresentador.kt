package com.example.coffeeshop20.Presentador.javi

import com.example.coffeeshop20.R
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioSesionModelo
import com.example.coffeeshop20.Modelo.javi.clsCarritoModelo
import com.example.coffeeshop20.Modelo.javi.dataCarritoDetalle
import com.example.coffeeshop20.Modelo.javi.dataPedidoCreado
import com.example.coffeeshop20.Modelo.javi.dataSolicitudPedido
import com.example.coffeeshop20.Presentador.MadisonPresenter.ValidacionesPresentador
import com.example.coffeeshop20.Redes.ErroresApi
import com.example.coffeeshop20.Vista.javi.CarritoActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class clsCarritoPresentador(
    private val vista: CarritoActivity
) {

    private val modelo = clsCarritoModelo()
    private val validar = ValidacionesPresentador

    private val idUsuario: Int
        get() = clsUsuarioSesionModelo.obtenerIdUsuario()

    private var carrito = dataCarritoDetalle()

    private var peticionCarrito: Call<dataCarritoDetalle>? = null
    private var peticionPedido: Call<dataPedidoCreado>? = null
    private var peticionEliminar: Call<Void>? = null

    private var cargandoCarrito = false
    private var enviandoPedido = false
    private var eliminandoProducto = false
    private var carritoDesactualizado = true

    // Consultar productos del carrito
    fun cargarCarrito() {

        if (idUsuario <= 0 ||
            enviandoPedido ||
            eliminandoProducto
        ) return

        peticionCarrito?.cancel()

        cargandoCarrito = true
        carritoDesactualizado = true

        vista.mostrarEliminandoProducto(true)

        val llamada = modelo.obtenerCarrito(idUsuario)

        peticionCarrito = llamada

        llamada.enqueue(

            object : Callback<dataCarritoDetalle> {

                override fun onResponse(
                    call: Call<dataCarritoDetalle>,
                    response: Response<dataCarritoDetalle>
                ) {

                    if (call.isCanceled ||
                        peticionCarrito !== call
                    ) return

                    peticionCarrito = null
                    cargandoCarrito = false

                    val datos = response.body()

                    if (response.isSuccessful && datos != null) {

                        carrito = datos
                        carritoDesactualizado = false

                        vista.mostrarCarrito(carrito)

                    } else if (response.code() == 401) {

                        vista.sesionExpirada()

                        return

                    } else {

                        vista.mostrarError(
                            ErroresApi.mensaje(response)
                        )
                    }

                    vista.mostrarEliminandoProducto(false)
                }

                override fun onFailure(
                    call: Call<dataCarritoDetalle>,
                    t: Throwable
                ) {

                    if (call.isCanceled ||
                        peticionCarrito !== call
                    ) return

                    peticionCarrito = null
                    cargandoCarrito = false

                    vista.mostrarEliminandoProducto(false)

                    vista.mostrarError(
                        "No fue posible cargar el carrito."
                    )
                }
            }
        )
    }

    // Eliminar producto seleccionado
    fun eliminarProducto(idItem: Int) {

        if (idUsuario <= 0 ||
            idItem <= 0 ||
            eliminandoProducto ||
            enviandoPedido ||
            cargandoCarrito
        ) return

        // Actualizar carrito si los datos no son recientes
        if (carritoDesactualizado) {

            cargarCarrito()

            return
        }

        // Comprobar que el producto existe en el carrito
        var encontrado = false

        for (item in carrito.items) {

            if (item.idItem == idItem) {

                encontrado = true

                break
            }
        }

        if (!encontrado) return

        eliminandoProducto = true
        carritoDesactualizado = true

        vista.mostrarEliminandoProducto(true)

        val llamada = modelo.eliminarProducto(idItem)

        peticionEliminar = llamada

        llamada.enqueue(

            object : Callback<Void> {

                override fun onResponse(
                    call: Call<Void>,
                    response: Response<Void>
                ) {

                    if (call.isCanceled ||
                        peticionEliminar !== call
                    ) return

                    finalizarEliminacion()

                    if (response.code() == 401) {

                        vista.sesionExpirada()

                        return
                    }

                    if (response.isSuccessful) {

                        vista.mostrarMensajeEliminacion(
                            R.string.m_carrito_eliminado
                        )

                    } else {

                        vista.mostrarError(
                            ErroresApi.mensaje(response)
                        )
                    }

                    // Actualizar productos, contador y costos
                    cargarCarrito()
                }

                override fun onFailure(
                    call: Call<Void>,
                    t: Throwable
                ) {

                    if (call.isCanceled ||
                        peticionEliminar !== call
                    ) return

                    finalizarEliminacion()

                    vista.mostrarMensajeEliminacion(
                        R.string.m_carrito_error_eliminar
                    )

                    // Consultar el estado real del carrito
                    cargarCarrito()
                }
            }
        )
    }

    // Finalizar eliminación
    private fun finalizarEliminacion() {

        peticionEliminar = null

        eliminandoProducto = false
    }

    // Abrir opciones de pago
    fun abrirPago() {

        if (idUsuario <= 0 ||
            enviandoPedido ||
            cargandoCarrito ||
            eliminandoProducto
        ) return

        if (carritoDesactualizado) {

            cargarCarrito()

            return
        }

        if (carrito.items.isNotEmpty()) {

            vista.mostrarOpcionesPago(carrito.total)
        }
    }

    // Comprobar domicilio
    fun domicilioValido(
        direccion: String,
        referencias: String
    ): Boolean {

        return validar.errorDireccion(direccion) == null &&
                validar.errorReferencias(referencias) == null
    }

    // Validar y confirmar pedido
    fun confirmarPedido(datos: dataSolicitudPedido) {

        if (idUsuario <= 0 ||
            enviandoPedido ||
            cargandoCarrito ||
            eliminandoProducto
        ) return

        if (carritoDesactualizado) {

            vista.cerrarPago()

            cargarCarrito()

            return
        }

        if (carrito.items.isEmpty()) {

            vista.mostrarError("Tu carrito está vacío.")

            return
        }

        // Validar tipo de entrega
        when (datos.tipo_entrega) {

            "en_cafeteria" -> {

                // No requiere dirección
            }

            "domicilio" -> {

                when (datos.modo_direccion) {

                    "principal" -> {

                        if ((datos.id_direccion ?: 0) <= 0) {

                            vista.mostrarError(
                                "Selecciona un domicilio principal válido."
                            )

                            return
                        }
                    }

                    "temporal" -> {

                        if (!domicilioValido(
                                datos.direccion.orEmpty(),
                                datos.referencias.orEmpty()
                            )
                        ) {

                            vista.mostrarError(
                                "Ingresa una dirección y referencias válidas."
                            )

                            return
                        }
                    }

                    else -> {

                        vista.mostrarError(
                            "Selecciona una dirección de entrega."
                        )

                        return
                    }
                }
            }

            else -> {

                vista.mostrarError(
                    "El tipo de entrega no es válido."
                )

                return
            }
        }

        // Evitar pulsaciones duplicadas
        enviandoPedido = true

        vista.mostrarEnviando(true)

        val llamada = modelo.crearPedido(datos)

        peticionPedido = llamada

        llamada.enqueue(

            object : Callback<dataPedidoCreado> {

                override fun onResponse(
                    call: Call<dataPedidoCreado>,
                    response: Response<dataPedidoCreado>
                ) {

                    if (call.isCanceled ||
                        peticionPedido !== call
                    ) return

                    finalizarEnvio()

                    val pedido = response.body()

                    if (response.isSuccessful &&
                        pedido != null &&
                        pedido.idPedido > 0
                    ) {

                        carrito = dataCarritoDetalle()

                        vista.irAConfirmacion(pedido)

                    } else if (response.isSuccessful ||
                        response.code() >= 500
                    ) {

                        carritoDesactualizado = true

                        vista.cerrarPago()

                        vista.mostrarError(
                            "No se recibió una confirmación válida. Revisa tus pedidos."
                        )

                        cargarCarrito()

                    } else {

                        procesarError(
                            ErroresApi.mensaje(response),
                            response.code()
                        )
                    }
                }

                override fun onFailure(
                    call: Call<dataPedidoCreado>,
                    t: Throwable
                ) {

                    if (call.isCanceled ||
                        peticionPedido !== call
                    ) return

                    finalizarEnvio()

                    carritoDesactualizado = true

                    vista.cerrarPago()

                    vista.mostrarError(
                        "No se confirmó el pedido. Revisa tus pedidos antes de intentar nuevamente."
                    )

                    cargarCarrito()
                }
            }
        )
    }

    // Procesar errores del pedido
    private fun procesarError(
        mensaje: String,
        codigo: Int
    ) {

        when (codigo) {

            401 -> vista.sesionExpirada()

            409 -> {

                carritoDesactualizado = true

                vista.cerrarPago()

                vista.mostrarError(mensaje)

                cargarCarrito()
            }

            else -> vista.mostrarError(mensaje)
        }
    }

    // Finalizar envío del pedido
    private fun finalizarEnvio() {

        peticionPedido = null
        enviandoPedido = false

        vista.mostrarEnviando(false)
    }

    // Cancelar peticiones
    fun cancelarPeticiones() {

        peticionCarrito?.cancel()
        peticionPedido?.cancel()
        peticionEliminar?.cancel()

        peticionCarrito = null
        peticionPedido = null
        peticionEliminar = null

        cargandoCarrito = false
        enviandoPedido = false
        eliminandoProducto = false
        carritoDesactualizado = true
    }
}