package com.example.coffeeshop20.Presentador.javi

import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioSesionModelo
import com.example.coffeeshop20.Modelo.javi.clsMenuModelo
import com.example.coffeeshop20.Modelo.javi.dataProducto
import com.example.coffeeshop20.Redes.ErroresApi
import com.example.coffeeshop20.Vista.javi.MenuActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

class clsMenuPresentador(
    private val vista: MenuActivity
) {

    private val modelo = clsMenuModelo()

    private val alcance = CoroutineScope(
        SupervisorJob() + Dispatchers.Main.immediate
    )

    private val idUsuario: Int
        get() = clsUsuarioSesionModelo.obtenerIdUsuario()

    private var categoriaActual = 0
    private var textoBusqueda = ""

    private var cargaProductos: Job? = null
    private var cargaCategorias: Job? = null
    private var cargaCarrito: Job? = null

    private val favoritosEnProceso = mutableSetOf<Int>()

    // Cargar información del menú
    fun iniciar() {

        cargaCategorias?.cancel()

        cargaCategorias = alcance.launch(
            block = ::cargarCategorias
        )

        cargarProductos()

        actualizarContadorCarrito()
    }

    // Obtener categorías
    private suspend fun cargarCategorias(
        contexto: CoroutineScope
    ) {

        try {

            val categorias = modelo.obtenerCategorias()

            contexto.ensureActive()

            vista.mostrarCategorias(categorias)

            vista.marcarCategoria(categoriaActual)

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            vista.mostrarError(
                ErroresApi.mensaje(e)
            )
        }
    }

    // Actualizar menú
    fun refrescar() {

        cargarProductos()

        actualizarContadorCarrito()
    }

    // Seleccionar categoría
    fun seleccionarCategoria(categoriaId: Int) {

        categoriaActual = categoriaId

        cargarProductos()
    }

    // Buscar productos
    fun buscar(texto: String) {

        textoBusqueda = texto.trim()

        categoriaActual = 0

        vista.marcarCategoria(0)

        cargarProductos()
    }

    // Limpiar búsqueda
    fun limpiarBusqueda() {

        textoBusqueda = ""

        cargarProductos()
    }

    // Cargar productos
    private fun cargarProductos() {

        cargaProductos?.cancel()

        cargaProductos = alcance.launch(
            block = ::consultarProductos
        )
    }

    // Consultar productos desde la API
    private suspend fun consultarProductos(
        contexto: CoroutineScope
    ) {

        val categoria = categoriaActual
        val termino = textoBusqueda
        val usuario = idUsuario

        try {

            val productos = modelo.obtenerProductos(
                categoria,
                termino,
                usuario
            )

            contexto.ensureActive()

            if (
                categoria == categoriaActual &&
                termino == textoBusqueda &&
                usuario == idUsuario
            ) {

                vista.mostrarProductos(
                    productos,
                    termino.isNotEmpty()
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

    // Agregar o eliminar favorito
    fun alternarFavorito(producto: dataProducto) {

        if (idUsuario <= 0) return

        val idProducto = producto.idProducto

        if (!favoritosEnProceso.add(idProducto)) return

        val operacion = OperacionFavorito(
            idUsuario,
            idProducto
        )

        alcance.launch(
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

            } finally {

                favoritosEnProceso.remove(producto)
            }
        }
    }

    // Actualizar contador del carrito
    fun actualizarContadorCarrito() {

        cargaCarrito?.cancel()

        if (idUsuario <= 0) {

            vista.mostrarContadorCarrito(0)

            return
        }

        cargaCarrito = alcance.launch(
            block = ::consultarCarrito
        )
    }

    // Consultar cantidad del carrito
    private suspend fun consultarCarrito(
        contexto: CoroutineScope
    ) {

        val usuario = idUsuario

        try {

            val cantidad = modelo.contarCarrito(usuario)

            contexto.ensureActive()

            if (usuario == idUsuario) {

                vista.mostrarContadorCarrito(cantidad)
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            // Conservar el contador anterior
        }
    }

    // Cancelar peticiones pendientes
    fun cancelarPeticiones() {

        alcance.cancel()

        favoritosEnProceso.clear()
    }
}