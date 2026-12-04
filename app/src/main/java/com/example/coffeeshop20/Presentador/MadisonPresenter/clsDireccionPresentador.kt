package com.example.coffeeshop20.Presentador.MadisonPresenter

import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosDireccionModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDireccionModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDireccionPrincipalModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaDireccionModelo

class clsDireccionPresentador(private val vista: VistaDireccion) : clsDireccionModelo.RespuestaDireccion {
    private val modelo = clsDireccionModelo()
    private val validar = ValidacionesPresentador
    private var cargando = false
    private var actualizando = false
    interface VistaDireccion {
        fun mostrarCargando(cargando: Boolean)
        fun errorDireccion(mensaje: String)
        fun errorReferencias(mensaje: String)
        fun direccionConsultada(domicilio: clsDireccionPrincipalModelo?)
        fun direccionActualizada(domicilio: clsDireccionPrincipalModelo, mensaje: String)
        fun direccionIncorrecta(mensaje: String, codigo: Int)
    }
    // Consultar dirección principal
    fun obtenerDireccion() {
        if (cargando) return
        actualizando = false
        cambiarCarga(true)
        modelo.obtenerDireccion(this)
    }
    // Validar dirección y referencias
    fun validarDireccion(
        direccion: String,
        referencias: String
    ): clsDatosDireccionModelo? {
        val domicilio = validar.limpiarDomicilio(direccion)
        val referencia = validar.limpiarDomicilio(referencias)
        val errorDireccion = validar.errorDireccion(domicilio)
        val errorReferencias = validar.errorReferencias(referencia)
        when {
            errorDireccion != null -> {
                vista.errorDireccion(errorDireccion)
                return null
            }
            errorReferencias != null -> {
                vista.errorReferencias(errorReferencias)
                return null
            }
            else -> {
                return clsDatosDireccionModelo(domicilio, referencia)
            }
        }
    }
    // Actualizar dirección principal
    fun actualizarDireccion(direccion: String, referencias: String) {
        if (cargando) return
        val datos = validarDireccion(direccion, referencias) ?: return
        actualizando = true
        cambiarCarga(true)
        modelo.actualizarDireccion(datos.direccion, datos.referencias, this)
    }
    // Dirección consultada o actualizada
    override fun direccionCorrecta(datos: clsRespuestaDireccionModelo) {
        val seActualizo = actualizando
        actualizando = false
        cambiarCarga(false)
        val domicilio = datos.data
        if (seActualizo) {
            if (domicilio != null) {
                vista.direccionActualizada(domicilio, datos.message)
            } else {
                vista.direccionIncorrecta("No se recibió la dirección actualizada.", 0)
            }
        } else {
            vista.direccionConsultada(domicilio)
        }
    }
    // Error de la petición
    override fun direccionIncorrecta(
        mensaje: String,
        codigo: Int) {
        actualizando = false
        cambiarCarga(false)
        vista.direccionIncorrecta(mensaje, codigo)
    }
    // Controlar carga
    private fun cambiarCarga(estado: Boolean) {
        cargando = estado
        vista.mostrarCargando(estado)
    }
    // Cancelar petición
    fun cancelarPeticion() {
        modelo.cancelarPeticion()
        cargando = false
        actualizando = false
    }
}