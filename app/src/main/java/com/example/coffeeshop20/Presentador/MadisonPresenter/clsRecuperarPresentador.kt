package com.example.coffeeshop20.Presentador.MadisonPresenter

import android.os.SystemClock
import android.util.Patterns
import com.example.coffeeshop20.Modelo.MadisonModel.clsRecuperarModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaRecuperarModelo

class clsRecuperarPresentador(
    private val vista: VistaRecuperar
) : clsRecuperarModelo.RespuestaRecuperar {

    private val modelo = clsRecuperarModelo()

    private var correoSolicitado = ""

    private var ultimoCorreo = ""

    private var ultimoEnvio = 0L

    private var cargando = false

    interface VistaRecuperar {

        fun mostrarMensaje(mensaje: String)

        fun errorCorreo(mensaje: String)

        fun mostrarCargando(cargando: Boolean)

        fun mostrarCorreoEnviado()
    }

    // Validar el correo electrónico
    fun recuperarContrasena(correo: String) {

        val correoUsuario = correo.trim()

        if (correoUsuario.isEmpty()) {

            vista.errorCorreo(
                "Ingresa tu correo electrónico."
            )

            return
        }

        if (
            !Patterns.EMAIL_ADDRESS.matcher(correoUsuario).matches() ||
            correoUsuario.toByteArray(Charsets.UTF_8).size > 120
        ) {

            vista.errorCorreo(
                "Ingresa un correo electrónico válido."
            )

            return
        }

        enviarSolicitud(correoUsuario)
    }

    // Enviar la solicitud de recuperación
    private fun enviarSolicitud(correo: String) {

        if (cargando) {
            return
        }

        val tiempoActual = SystemClock.elapsedRealtime()

        val tiempoTranscurrido = tiempoActual - ultimoEnvio

        // Evitar solicitudes repetidas
        if (
            correo.equals(ultimoCorreo, ignoreCase = true) &&
            tiempoTranscurrido < 60000
        ) {

            val segundosRestantes =
                (60000 - tiempoTranscurrido + 999) / 1000

            vista.mostrarMensaje(
                "Espera $segundosRestantes segundos para reenviar el código."
            )

            return
        }

        correoSolicitado = correo

        cargando = true

        vista.mostrarCargando(true)

        modelo.recuperarContrasena(
            correoSolicitado,
            this
        )
    }

    // Reenviar el código al mismo correo
    fun reenviarCodigo() {

        if (ultimoCorreo.isEmpty()) {

            vista.mostrarMensaje(
                "Primero debes solicitar un código."
            )

            return
        }

        enviarSolicitud(ultimoCorreo)
    }

    // Solicitud procesada correctamente
    override fun recuperacionCorrecta(
        respuesta: clsRespuestaRecuperarModelo
    ) {

        cargando = false

        ultimoCorreo = correoSolicitado

        ultimoEnvio = SystemClock.elapsedRealtime()

        vista.mostrarCargando(false)

        vista.mostrarCorreoEnviado()

        vista.mostrarMensaje(respuesta.message)
    }

    // Solicitud incorrecta
    override fun recuperacionIncorrecta(mensaje: String) {

        cargando = false

        vista.mostrarCargando(false)

        vista.mostrarMensaje(mensaje)
    }

    // Cancelar la petición
    fun cancelarPeticion() {

        modelo.cancelarPeticion()
    }
}