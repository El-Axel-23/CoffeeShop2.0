package com.example.coffeeshop20.Presentador.MadisonPresenter

import android.util.Patterns
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosRegistroModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRegistroModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaRegistroModelo

class clsRegistroPresentador(
    private val vista: VistaRegistro
) : clsRegistroModelo.RespuestaRegistro {

    private val modelo = clsRegistroModelo()

    interface VistaRegistro {

        fun mostrarMensaje(mensaje: String)

        fun errorNombre(mensaje: String)

        fun errorCorreo(mensaje: String)

        fun errorContrasena(mensaje: String)

        fun errorConfirmarContrasena(mensaje: String)

        fun errorTerminos(mensaje: String)

        fun mostrarCargando(cargando: Boolean)

        fun registroCorrecto()
    }

    // Validar los datos del registro
    fun crearCuenta(
        nombreCompleto: String,
        correo: String,
        contrasena: String,
        confirmarContrasena: String,
        aceptoTerminos: Boolean
    ) {

        val nombre = nombreCompleto.trim()

        val correoUsuario = correo.trim()

        // Validar el nombre
        if (nombre.isEmpty()) {

            vista.errorNombre(
                "Ingresa tu nombre completo."
            )

            return
        }

        if (Character.codePointCount(nombre, 0, nombre.length) > 120) {

            vista.errorNombre(
                "El nombre completo es demasiado largo."
            )

            return
        }

        // Validar el correo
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

        // Validar la contraseña
        if (contrasena.isEmpty()) {

            vista.errorContrasena(
                "Ingresa tu contraseña."
            )

            return
        }

        if (
            Character.codePointCount(
                contrasena,
                0,
                contrasena.length
            ) < 8
        ) {

            vista.errorContrasena(
                "La contraseña debe contener al menos 8 caracteres."
            )

            return
        }

        // Validar el límite de bcrypt
        if (
            contrasena.toByteArray(Charsets.UTF_8).size > 72 ||
            contrasena.contains('\u0000')
        ) {

            vista.errorContrasena(
                "La longitud o el contenido de la contraseña no son válidos."
            )

            return
        }

        // Validar mayúsculas, minúsculas, números y símbolos
        if (
            !Regex("\\p{Lu}").containsMatchIn(contrasena) ||
            !Regex("\\p{Ll}").containsMatchIn(contrasena) ||
            !Regex("\\p{Nd}").containsMatchIn(contrasena) ||
            !Regex("[\\p{P}\\p{S}]").containsMatchIn(contrasena)
        ) {

            vista.errorContrasena(
                "Incluye una mayúscula, una minúscula, un número y un símbolo."
            )

            return
        }

        // Validar la confirmación
        if (confirmarContrasena.isEmpty()) {

            vista.errorConfirmarContrasena(
                "Confirma tu contraseña."
            )

            return
        }

        if (contrasena != confirmarContrasena) {

            vista.errorConfirmarContrasena(
                "Las contraseñas no coinciden."
            )

            return
        }

        // Validar términos y condiciones
        if (!aceptoTerminos) {

            vista.errorTerminos(
                "Debes aceptar los términos y condiciones."
            )

            return
        }

        // Preparar los datos
        val datos = clsDatosRegistroModelo(
            nombre_completo = nombre,
            correo = correoUsuario,
            contrasena = contrasena,
            acepto_terminos = aceptoTerminos
        )

        vista.mostrarCargando(true)

        modelo.crearCuenta(datos, this)
    }

    // Registro correcto
    override fun registroCorrecto(
        respuesta: clsRespuestaRegistroModelo
    ) {

        vista.mostrarCargando(false)

        vista.mostrarMensaje(respuesta.message)

        vista.registroCorrecto()
    }

    // Registro incorrecto
    override fun registroIncorrecto(mensaje: String) {

        vista.mostrarCargando(false)

        vista.mostrarMensaje(mensaje)
    }

    // Cancelar la petición
    fun cancelarPeticion() {

        modelo.cancelarPeticion()
    }
}