package com.example.coffeeshop20.Presentador.MadisonPresenter

import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosRestablecerModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaRestablecerModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRestablecerModelo

class clsRestablecerPresentador(
    private val vista: VistaRestablecer
) : clsRestablecerModelo.RespuestaRestablecer {

    private val modelo = clsRestablecerModelo()

    private var cargando = false

    interface VistaRestablecer {

        fun mostrarMensaje(mensaje: String)

        fun errorCodigo(mensaje: String)

        fun errorContrasena(mensaje: String)

        fun errorConfirmarContrasena(mensaje: String)

        fun mostrarCargando(cargando: Boolean)

        fun restablecimientoCorrecto()
    }

    // Validar los datos ingresados
    fun restablecerContrasena(
        codigo: String,
        nuevaContrasena: String,
        confirmarContrasena: String
    ) {

        if (cargando) {
            return
        }

        val token = codigo.trim().lowercase()

        // Validar el código vacío
        if (token.isEmpty()) {

            vista.errorCodigo(
                "Ingresa el código de recuperación."
            )

            return
        }

        // Validar el formato del código
        if (!Regex("^[a-f0-9]{32}$").matches(token)) {

            vista.errorCodigo(
                "El código de recuperación no es válido."
            )

            return
        }

        // Validar la contraseña vacía
        if (nuevaContrasena.isEmpty()) {

            vista.errorContrasena(
                "Ingresa tu nueva contraseña."
            )

            return
        }

        // Validar la longitud mínima
        if (
            Character.codePointCount(
                nuevaContrasena,
                0,
                nuevaContrasena.length
            ) < 8
        ) {

            vista.errorContrasena(
                "La contraseña debe contener al menos 8 caracteres."
            )

            return
        }

        // Validar el límite de bcrypt
        if (
            nuevaContrasena.toByteArray(Charsets.UTF_8).size > 72 ||
            nuevaContrasena.contains('\u0000')
        ) {

            vista.errorContrasena(
                "La longitud o el contenido de la contraseña no son válidos."
            )

            return
        }

        // Validar la seguridad de la contraseña
        if (
            !Regex("\\p{Lu}").containsMatchIn(nuevaContrasena) ||
            !Regex("\\p{Ll}").containsMatchIn(nuevaContrasena) ||
            !Regex("\\p{Nd}").containsMatchIn(nuevaContrasena) ||
            !Regex("[\\p{P}\\p{S}]").containsMatchIn(nuevaContrasena)
        ) {

            vista.errorContrasena(
                "Incluye una mayúscula, una minúscula, un número y un símbolo."
            )

            return
        }

        // Validar la confirmación
        if (confirmarContrasena.isEmpty()) {

            vista.errorConfirmarContrasena(
                "Confirma tu nueva contraseña."
            )

            return
        }

        // Comprobar que las contraseñas coincidan
        if (nuevaContrasena != confirmarContrasena) {

            vista.errorConfirmarContrasena(
                "Las contraseñas no coinciden."
            )

            return
        }

        // Preparar los datos
        val datos = clsDatosRestablecerModelo(
            token = token,
            nueva_contrasena = nuevaContrasena,
            confirmar_contrasena = confirmarContrasena
        )

        cargando = true

        vista.mostrarCargando(true)

        modelo.restablecerContrasena(datos, this)
    }

    // Contraseña actualizada correctamente
    override fun restablecimientoCorrecto(
        respuesta: clsRespuestaRestablecerModelo
    ) {

        cargando = false

        vista.mostrarCargando(false)

        vista.mostrarMensaje(respuesta.message)

        vista.restablecimientoCorrecto()
    }

    // Error al actualizar la contraseña
    override fun restablecimientoIncorrecto(mensaje: String) {

        cargando = false

        vista.mostrarCargando(false)

        vista.mostrarMensaje(mensaje)
    }

    // Cancelar la petición
    fun cancelarPeticion() {

        modelo.cancelarPeticion()
    }
}