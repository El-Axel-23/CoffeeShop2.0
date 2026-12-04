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

    // Validar y actualizar contraseña
    fun restablecerContrasena(
        codigo: String,
        nuevaContrasena: String,
        confirmarContrasena: String
    ) {

        if (cargando) return

        val token = codigo.trim().lowercase()

        when {

            token.isEmpty() ->
                vista.errorCodigo("Ingresa el código de recuperación.")

            !Regex("^[a-f0-9]{32}$").matches(token) ->
                vista.errorCodigo("El código de recuperación no es válido.")

            nuevaContrasena.isEmpty() ->
                vista.errorContrasena("Ingresa tu nueva contraseña.")

            Character.codePointCount(
                nuevaContrasena, 0, nuevaContrasena.length
            ) < 8 ->
                vista.errorContrasena(
                    "La contraseña debe contener al menos 8 caracteres."
                )

            nuevaContrasena.toByteArray(Charsets.UTF_8).size > 72 ||
                    nuevaContrasena.contains('\u0000') ->
                vista.errorContrasena(
                    "La longitud o el contenido de la contraseña no son válidos."
                )

            !Regex("\\p{Lu}").containsMatchIn(nuevaContrasena) ||
                    !Regex("\\p{Ll}").containsMatchIn(nuevaContrasena) ||
                    !Regex("\\p{Nd}").containsMatchIn(nuevaContrasena) ||
                    !Regex("[\\p{P}\\p{S}]").containsMatchIn(nuevaContrasena) ->
                vista.errorContrasena(
                    "Incluye una mayúscula, una minúscula, un número y un símbolo."
                )

            confirmarContrasena.isEmpty() ->
                vista.errorConfirmarContrasena(
                    "Confirma tu nueva contraseña."
                )

            nuevaContrasena != confirmarContrasena ->
                vista.errorConfirmarContrasena(
                    "Las contraseñas no coinciden."
                )

            else -> {

                val datos = clsDatosRestablecerModelo(
                    token = token,
                    nueva_contrasena = nuevaContrasena,
                    confirmar_contrasena = confirmarContrasena
                )

                cambiarCarga(true)
                modelo.restablecerContrasena(datos, this)
            }
        }
    }

    // Contraseña actualizada
    override fun restablecimientoCorrecto(
        respuesta: clsRespuestaRestablecerModelo
    ) {

        cambiarCarga(false)
        vista.mostrarMensaje(respuesta.message)
        vista.restablecimientoCorrecto()
    }

    // Error al actualizar contraseña
    override fun restablecimientoIncorrecto(mensaje: String) {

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