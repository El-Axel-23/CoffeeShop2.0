package com.example.coffeeshop20.Presentador.MadisonPresenter

import android.util.Patterns
import com.example.coffeeshop20.Modelo.MadisonModel.clsLoginModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaLoginModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioLoginModelo

class clsLoginPresentador(
    private val vista: VistaLogin
) : clsLoginModelo.RespuestaLogin {

    private val modelo = clsLoginModelo()

    interface VistaLogin {

        fun mostrarMensaje(mensaje: String)

        fun errorCorreo(mensaje: String)

        fun errorContrasena(mensaje: String)

        fun mostrarCargando(cargando: Boolean)

        fun inicioCorrecto(usuario: clsUsuarioLoginModelo)
    }

    // Validar los datos del usuario
    fun iniciarSesion(
        correo: String,
        contrasena: String
    ) {

        val correoUsuario = correo.trim()

        if (correoUsuario.isEmpty()) {

            vista.errorCorreo(
                "Ingresa tu correo electrónico."
            )

            return
        }

        if (
            !Patterns.EMAIL_ADDRESS.matcher(correoUsuario).matches() ||
            correoUsuario.length > 120
        ) {

            vista.errorCorreo(
                "Ingresa un correo electrónico válido."
            )

            return
        }

        if (contrasena.isEmpty()) {

            vista.errorContrasena(
                "Ingresa tu contraseña."
            )

            return
        }

        if (contrasena.toByteArray(Charsets.UTF_8).size > 4096) {

            vista.errorContrasena(
                "La contraseña no es válida."
            )

            return
        }

        // Enviar los datos al modelo
        vista.mostrarCargando(true)

        modelo.iniciarSesion(
            correoUsuario,
            contrasena,
            this
        )
    }

    // Inicio de sesión correcto
    override fun loginCorrecto(
        respuesta: clsRespuestaLoginModelo
    ) {

        vista.mostrarCargando(false)

        val usuario = respuesta.data

        if (usuario != null) {

            vista.mostrarMensaje(respuesta.message)

            vista.inicioCorrecto(usuario)

        } else {

            vista.mostrarMensaje(
                "No se recibieron los datos del usuario."
            )
        }
    }

    // Inicio de sesión incorrecto
    override fun loginIncorrecto(mensaje: String) {

        vista.mostrarCargando(false)

        vista.mostrarMensaje(mensaje)
    }

    // Cancelar la petición
    fun cancelarPeticion() {

        modelo.cancelarPeticion()
    }
}