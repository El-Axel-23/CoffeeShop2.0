package com.example.coffeeshop20.Presentador.MadisonPresenter

import com.example.coffeeshop20.Modelo.MadisonModel.*

class clsFavoritosPresentador(
    private val vista: VistaFavoritos
) {

    private val modelo = clsFavoritosModelo()
    private var cargando = false

    interface VistaFavoritos {
        fun mostrarFavoritos(favoritos: List<clsProductoFavoritoModelo>)
        fun mostrarSinFavoritos()
        fun mostrarMensaje(mensaje: String)
        fun mostrarErrorLista(mensaje: String)
        fun mostrarCargando(cargando: Boolean)
        fun sesionExpirada()
    }

    // Obtener favoritos
    fun obtenerFavoritos() {

        if (cargando) return

        cambiarCarga(true)

        modelo.obtenerFavoritos(
            object : clsFavoritosModelo.Respuesta<clsRespuestaFavoritosModelo> {

                override fun respuestaCorrecta(datos: clsRespuestaFavoritosModelo) {

                    cambiarCarga(false)

                    val lista = datos.data

                    if (!datos.status || lista == null) {
                        vista.mostrarErrorLista(datos.message)
                    } else if (lista.favoritos.isEmpty()) {
                        vista.mostrarSinFavoritos()
                    } else {
                        vista.mostrarFavoritos(lista.favoritos)
                    }
                }

                override fun respuestaIncorrecta(mensaje: String, codigo: Int) {

                    cambiarCarga(false)

                    if (codigo == 401) {
                        vista.sesionExpirada()
                    } else {
                        vista.mostrarErrorLista(mensaje)
                    }
                }
            }
        )
    }

    // Agregar favorito
    fun agregarFavorito(idProducto: Int) {
        ejecutarAccion(idProducto, true)
    }

    // Eliminar favorito
    fun eliminarFavorito(idProducto: Int) {
        ejecutarAccion(idProducto, false)
    }

    // Ejecutar acción
    private fun ejecutarAccion(idProducto: Int, agregar: Boolean) {

        if (cargando) return

        if (idProducto <= 0) {
            vista.mostrarMensaje("Producto no válido.")
            return
        }

        cambiarCarga(true)

        val respuesta =
            object : clsFavoritosModelo.Respuesta<clsRespuestaFavoritoModelo> {

                override fun respuestaCorrecta(datos: clsRespuestaFavoritoModelo) {

                    cambiarCarga(false)

                    vista.mostrarMensaje(datos.message)

                    if (datos.status) {
                        obtenerFavoritos()
                    }
                }

                override fun respuestaIncorrecta(mensaje: String, codigo: Int) {

                    cambiarCarga(false)

                    if (codigo == 401) {
                        vista.sesionExpirada()
                    } else {
                        vista.mostrarMensaje(mensaje)
                    }
                }
            }

        if (agregar) {
            modelo.agregarFavorito(idProducto, respuesta)
        } else {
            modelo.eliminarFavorito(idProducto, respuesta)
        }
    }

    // Controlar carga
    private fun cambiarCarga(estado: Boolean) {
        cargando = estado
        vista.mostrarCargando(estado)
    }

    // Cancelar peticiones
    fun cancelarPeticiones() {
        modelo.cancelarPeticiones()
        cargando = false
    }
}