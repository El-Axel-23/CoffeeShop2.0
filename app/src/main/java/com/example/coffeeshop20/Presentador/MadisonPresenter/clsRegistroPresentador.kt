package com.example.coffeeshop20.Presentador.MadisonPresenter

import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosRegistroModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRegistroModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaRegistroModelo

class clsRegistroPresentador(
    private val vista: VistaRegistro
) : clsRegistroModelo.RespuestaRegistro {

    private val modelo = clsRegistroModelo()
    private val validar = ValidacionesPresentador

    private var cargando = false

    interface VistaRegistro {

        fun mostrarMensaje(mensaje: String)
        fun errorNombre(mensaje: String)
        fun errorCorreo(mensaje: String)
        fun errorTelefono(mensaje: String)
        fun errorDireccion(mensaje: String)
        fun errorReferencias(mensaje: String)
        fun errorContrasena(mensaje: String)
        fun errorConfirmarContrasena(mensaje: String)
        fun errorTerminos(mensaje: String)
        fun mostrarCargando(cargando: Boolean)
        fun registroCorrecto()
    }

    // Validar y registrar usuario
    fun crearCuenta(
        nombreCompleto: String,
        correo: String,
        telefono: String,
        direccion: String,
        referencias: String,
        contrasena: String,
        confirmarContrasena: String,
        aceptoTerminos: Boolean
    ) {

        if (cargando) return

        // Preparar datos
        val nombre = nombreCompleto.trim()
        val correoUsuario = correo.trim()
        val telefonoUsuario = telefono.trim()

        val domicilio = validar.limpiarDomicilio(direccion)
        val referencia = validar.limpiarDomicilio(referencias)

        // Validar campos
        val errorNombre = validar.errorNombre(nombre)

        val errorCorreo = validar.errorCorreo(correoUsuario)

        val errorTelefono = validar.errorTelefono(
            telefonoUsuario,
            obligatorio = false
        )

        val errorDireccion = validar.errorDireccion(domicilio)

        val errorReferencias = validar.errorReferencias(referencia)

        val errorClave = validar.errorContrasena(contrasena)

        val errorConfirmar = validar.errorConfirmacion(
            contrasena,
            confirmarContrasena
        )

        when {

            errorNombre != null ->
                vista.errorNombre(errorNombre)

            errorCorreo != null ->
                vista.errorCorreo(errorCorreo)

            errorTelefono != null ->
                vista.errorTelefono(errorTelefono)

            errorDireccion != null ->
                vista.errorDireccion(errorDireccion)

            errorReferencias != null ->
                vista.errorReferencias(errorReferencias)

            errorClave != null ->
                vista.errorContrasena(errorClave)

            errorConfirmar != null ->
                vista.errorConfirmarContrasena(errorConfirmar)

            !aceptoTerminos ->
                vista.errorTerminos(
                    "Debes aceptar los términos y confirmar la lectura del aviso de privacidad."
                )

            else -> {

                // Preparar datos del usuario
                val datos = clsDatosRegistroModelo(
                    nombre_completo = nombre,
                    correo = correoUsuario,
                    contrasena = contrasena,
                    acepto_terminos = aceptoTerminos,

                    telefono = if (telefonoUsuario.isEmpty())
                        null else telefonoUsuario,

                    direccion = domicilio,
                    referencias = referencia
                )

                cambiarCarga(true)

                modelo.crearCuenta(datos, this)
            }
        }
    }

    // Registro correcto
    override fun registroCorrecto(
        respuesta: clsRespuestaRegistroModelo
    ) {

        cambiarCarga(false)

        vista.mostrarMensaje(respuesta.message)

        vista.registroCorrecto()
    }

    // Registro incorrecto
    override fun registroIncorrecto(mensaje: String) {

        cambiarCarga(false)

        vista.mostrarMensaje(mensaje)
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
    }
}