package com.example.coffeeshop20.Presentador.javi

import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioSesionModelo
import com.example.coffeeshop20.Modelo.javi.clsBusquedaModelo
import com.example.coffeeshop20.Modelo.javi.dataProducto
import com.example.coffeeshop20.Redes.ErroresApi
import com.example.coffeeshop20.Vista.javi.BusquedaActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

class clsBusquedaPresentador(
    private val vista: BusquedaActivity
) {

    private val modelo = clsBusquedaModelo()

    private val alcance = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate
    )

    private var peticionBusqueda: Job? = null
    private var peticionSugerencias: Job? = null
    private var peticionFavorito: Job? = null

    private var textoActual = ""

    private var confirmando = false
    private var terminoConfirmado = ""
    private var productoConfirmado: Int? = null

    private val idUsuario: Int
        get() = clsUsuarioSesionModelo.obtenerIdUsuario()

    // Cargar búsquedas recientes y populares
    fun cargarBusquedas() {

        peticionSugerencias?.cancel()

        peticionSugerencias = alcance.launch(
            block = ::consultarSugerencias
        )
    }

    private suspend fun consultarSugerencias(
        contexto: CoroutineScope
    ) {

        val usuario = idUsuario

        try {

            val busquedas = modelo.obtenerBusquedas(usuario)

            contexto.ensureActive()

            if (usuario != idUsuario) return

            vista.mostrarBusquedas(
                busquedas.recientes,
                busquedas.populares
            )

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            if (textoActual.isEmpty()) {

                vista.mostrarErrorBusqueda(
                    ErroresApi.mensaje(e)
                )
            }
        }
    }

    // Buscar mientras se escribe
    fun buscar(texto: String) {

        if (confirmando) return

        textoActual = texto.trim()

        peticionBusqueda?.cancel()
        peticionSugerencias?.cancel()

        if (textoActual.isEmpty()) {

            vista.mostrarSugerencias()

            cargarBusquedas()

            return
        }

        vista.mostrarCargandoBusqueda()

        peticionBusqueda = alcance.launch(
            block = ::consultarProductos
        )
    }

    // Consultar productos
    private suspend fun consultarProductos(
        contexto: CoroutineScope
    ) {

        val termino = textoActual
        val usuario = idUsuario

        try {

            // Evitar peticiones excesivas
            delay(300)

            val productos = modelo.buscarProductos(
                termino,
                usuario
            )

            contexto.ensureActive()

            if (
                termino == textoActual &&
                usuario == idUsuario
            ) {

                vista.mostrarResultados(
                    termino,
                    productos
                )
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            if (
                termino == textoActual &&
                usuario == idUsuario
            ) {

                vista.mostrarErrorBusqueda(
                    ErroresApi.mensaje(e)
                )
            }
        }
    }

    // Confirmar búsqueda
    fun confirmarBusqueda(texto: String) {

        iniciarConfirmacion(
            texto.trim(),
            null
        )
    }

    // Confirmar producto seleccionado
    fun confirmarProducto(producto: dataProducto) {

        iniciarConfirmacion(
            producto.nombre.trim(),
            producto.idProducto
        )
    }

    // Preparar la confirmación
    private fun iniciarConfirmacion(
        termino: String,
        idProducto: Int?
    ) {

        if (confirmando) return

        confirmando = true

        terminoConfirmado = termino.take(60)
        productoConfirmado = idProducto

        peticionBusqueda?.cancel()
        peticionSugerencias?.cancel()

        vista.habilitarBusqueda(false)

        alcance.launch(
            block = ::ejecutarConfirmacion
        )
    }

    // Guardar historial y continuar
    private suspend fun ejecutarConfirmacion(
        contexto: CoroutineScope
    ) {

        val termino = terminoConfirmado
        val idProducto = productoConfirmado

        try {

            if (
                idUsuario > 0 &&
                termino.isNotEmpty()
            ) {

                withTimeoutOrNull(
                    2000L,
                    block = ::guardarBusquedaConfirmada
                )
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            // Continuar aunque no se guarde el historial
        }

        contexto.ensureActive()

        confirmando = false

        vista.habilitarBusqueda(true)

        if (idProducto != null) {

            vista.abrirProducto(idProducto)

        } else {

            vista.devolverTermino(termino)
        }
    }

    // Guardar búsqueda en la base de datos
    private suspend fun guardarBusquedaConfirmada(
        contexto: CoroutineScope
    ) {

        contexto.ensureActive()

        val usuario = idUsuario

        if (usuario > 0) {

            modelo.guardarBusqueda(
                usuario,
                terminoConfirmado
            )
        }
    }

    // Agregar o eliminar favorito
    fun alternarFavorito(producto: dataProducto) {

        if (idUsuario <= 0) return

        if (peticionFavorito?.isActive == true) return

        val operacion = OperacionFavorito(
            idUsuario,
            producto.idProducto
        )

        peticionFavorito = alcance.launch(
            block = operacion::ejecutar
        )
    }

    // Procesar favorito
    private inner class OperacionFavorito(
        private val usuario: Int,
        private val producto: Int
    ) {

        suspend fun ejecutar(
            contexto: CoroutineScope
        ) {

            try {

                val esFavorito = modelo.alternarFavorito(
                    usuario,
                    producto
                )

                contexto.ensureActive()

                if (usuario == idUsuario) {

                    vista.actualizarFavorito(
                        producto,
                        esFavorito
                    )
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                vista.mostrarError(
                    ErroresApi.mensaje(e)
                )
            }
        }
    }

    // Reintentar búsqueda
    fun reintentar() {

        buscar(textoActual)
    }

    // Cancelar peticiones
    fun cancelarPeticiones() {

        alcance.cancel()
    }
}