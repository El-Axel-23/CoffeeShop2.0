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

    private val tiempoEspera = 60_000L

    interface VistaRecuperar {
        fun mostrarMensaje(mensaje: String)
        fun errorCorreo(mensaje: String)
        fun mostrarCargando(cargando: Boolean)
        fun mostrarCorreoEnviado()
    }

    // Validar correo electrónico
    fun recuperarContrasena(correo: String) {

        val correoUsuario = correo.trim()

        when {

            correoUsuario.isEmpty() ->
                vista.errorCorreo("Ingresa tu correo electrónico.")

            correoUsuario.toByteArray(Charsets.UTF_8).size > 120 ||
                    !Patterns.EMAIL_ADDRESS.matcher(correoUsuario).matches() ->
                vista.errorCorreo("Ingresa un correo electrónico válido.")

            else -> enviarSolicitud(correoUsuario)
        }
    }

    // Enviar solicitud
    private fun enviarSolicitud(correo: String) {

        if (cargando) return

        val transcurrido =
            SystemClock.elapsedRealtime() - ultimoEnvio

        if (
            correo.equals(ultimoCorreo, ignoreCase = true) &&
            transcurrido < tiempoEspera
        ) {

            val segundos =
                (tiempoEspera - transcurrido + 999) / 1000

            vista.mostrarMensaje(
                "Espera $segundos segundos para reenviar el código."
            )

            return
        }

        correoSolicitado = correo

        cambiarCarga(true)
        modelo.recuperarContrasena(correo, this)
    }

    // Reenviar código
    fun reenviarCodigo() {

        if (ultimoCorreo.isEmpty()) {
            vista.mostrarMensaje("Primero debes solicitar un código.")
            return
        }

        enviarSolicitud(ultimoCorreo)
    }

    // Solicitud correcta
    override fun recuperacionCorrecta(
        respuesta: clsRespuestaRecuperarModelo
    ) {

        ultimoCorreo = correoSolicitado
        ultimoEnvio = SystemClock.elapsedRealtime()

        cambiarCarga(false)

        vista.mostrarCorreoEnviado()
        vista.mostrarMensaje(respuesta.message)
    }

    // Solicitud incorrecta
    override fun recuperacionIncorrecta(mensaje: String) {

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