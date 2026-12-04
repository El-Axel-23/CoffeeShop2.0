package com.example.coffeeshop20.Presentador.javi

import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioSesionModelo
import com.example.coffeeshop20.Modelo.javi.clsDetalleModelo
import com.example.coffeeshop20.Modelo.javi.dataProductoDetalle
import com.example.coffeeshop20.Redes.ErroresApi
import com.example.coffeeshop20.Vista.javi.ProductoDetalleActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class clsDetallePresentador(
    private val vista: ProductoDetalleActivity
) {

    private val modelo = clsDetalleModelo()

    private val scope = CoroutineScope(Dispatchers.Main)

    private val idUsuario: Int
        get() = clsUsuarioSesionModelo.obtenerIdUsuario()

    private var producto: dataProductoDetalle? = null

    private var agregando = false

    // Consultar información del producto
    fun cargarProducto(idProducto: Int) {

        if (idProducto <= 0) return

        producto = null

        scope.launch {

            try {

                val detalle = modelo.obtenerProducto(
                    idProducto,
                    idUsuario
                )

                producto = detalle

                vista.mostrarProducto(detalle)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                vista.mostrarError(
                    ErroresApi.mensaje(e)
                )
            }
        }
    }

    // Calcular precio con las personalizaciones
    fun cambioSeleccion(idsSeleccionados: List<Int>) {

        val detalle = producto ?: return

        var extras = 0.0

        for (opcion in detalle.opciones) {

            if (idsSeleccionados.contains(opcion.idOpcion)) {

                extras += opcion.precioExtra
            }
        }

        vista.mostrarPrecio(
            detalle.precio + extras
        )
    }

    // Agregar o eliminar producto de favoritos
    fun alternarFavorito() {

        if (idUsuario <= 0) return

        val detalle = producto ?: return

        scope.launch {

            try {

                val esFavorito = modelo.alternarFavorito(
                    idUsuario,
                    detalle.idProducto
                )

                detalle.esFavorito = esFavorito

                vista.mostrarFavorito(esFavorito)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                vista.mostrarError(
                    ErroresApi.mensaje(e)
                )
            }
        }
    }

    // Agregar productos al carrito
    fun agregarAlCarrito(
        idsSeleccionados: List<Int>,
        cantidad: Int
    ) {

        if (idUsuario <= 0 || agregando) return

        val detalle = producto ?: return

        // Validar cantidad seleccionada
        if (cantidad !in 1..99) {

            vista.mostrarError(
                "La cantidad debe estar entre 1 y 99."
            )

            return
        }

        // Evitar agregar productos dos veces
        agregando = true

        vista.mostrarAgregando(true)

        scope.launch {

            try {

                modelo.agregarAlCarrito(
                    idUsuario,
                    detalle.idProducto,
                    cantidad,
                    idsSeleccionados.joinToString(",")
                )

                vista.productoAgregado(detalle.nombre)

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                vista.mostrarError(
                    ErroresApi.mensaje(e)
                )

            } finally {

                agregando = false

                vista.mostrarAgregando(false)
            }
        }
    }

    // Cancelar tareas al cerrar la pantalla
    fun cancelarPeticiones() {

        scope.cancel()
    }
}