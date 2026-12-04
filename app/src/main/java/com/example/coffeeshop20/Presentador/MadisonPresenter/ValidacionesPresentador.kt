package com.example.coffeeshop20.Presentador.MadisonPresenter

import android.util.Patterns

internal object ValidacionesPresentador {
    // Validar nombre completo
    fun errorNombre(nombre: String): String? {
        return when {
            nombre.isBlank() ->
                "Ingresa tu nombre completo."
            Character.codePointCount(nombre, 0, nombre.length) > 120 ->
                "El nombre completo es demasiado largo."
            !Regex("""\p{L}+( \p{L}+)*""").matches(nombre) ->
                "El nombre solo debe contener letras y espacios."
            else -> null
        }
    }
    // Validar correo electrónico
    fun errorCorreo(correo: String): String? {
        return when {
            correo.isBlank() ->
                "Ingresa tu correo electrónico."

            correo.toByteArray(Charsets.UTF_8).size > 120 ||
                    !Patterns.EMAIL_ADDRESS.matcher(correo).matches() ->
                "Ingresa un correo electrónico válido."
            else -> null
        }
    }
    // Validar número de teléfono
    fun errorTelefono(
        telefono: String,
        obligatorio: Boolean = true
    ): String? {
        if (telefono.isEmpty()) {
            return if (obligatorio)
                "Ingresa tu número de teléfono."
            else
                null
        }
        if (!Regex("[0-9]{10}").matches(telefono)) {
            return "El teléfono debe contener exactamente 10 dígitos."
        }
        return null
    }
    // Validar contraseña
    fun errorContrasena(
        contrasena: String,
        nueva: Boolean = true
    ): String? {
        return when {
            contrasena.isEmpty() ->
                "Ingresa tu contraseña."
            contrasena.toByteArray(Charsets.UTF_8).size > 72 ||
                    contrasena.contains('\u0000') ->
                "La contraseña no es válida."
            nueva && Character.codePointCount(
                contrasena, 0, contrasena.length
            ) < 8 ->
                "La contraseña debe contener al menos 8 caracteres."
            nueva && (
                    !Regex("""\p{Lu}""").containsMatchIn(contrasena) ||
                            !Regex("""\p{Ll}""").containsMatchIn(contrasena) ||
                            !Regex("""\p{Nd}""").containsMatchIn(contrasena) ||
                            !Regex("""[\p{P}\p{S}]""").containsMatchIn(contrasena)
                    ) ->
                "Incluye una mayúscula, una minúscula, un número y un símbolo."
            else -> null
        }
    }
    // Validar confirmación de contraseña
    fun errorConfirmacion(
        contrasena: String,
        confirmar: String
    ): String? {
        return when {
            confirmar.isEmpty() ->
                "Confirma tu contraseña."
            contrasena != confirmar ->
                "Las contraseñas no coinciden."
            else -> null
        }
    }
    // Limpiar saltos de línea
    fun limpiarDomicilio(valor: String): String {
        return valor.replace(
            Regex("""[\r\n]+"""), " "
        ).trim()
    }
    // Comprobar domicilio
    private fun domicilioValido(valor: String): Boolean {
        return Character.codePointCount(
            valor, 0, valor.length
        ) <= 200 &&
                Regex("""[\p{L}\p{N}]""").containsMatchIn(valor) &&
                !Regex("""\p{Cc}""").containsMatchIn(valor)
    }
    // Validar dirección
    fun errorDireccion(direccion: String): String? {
        return when {
            direccion.isBlank() ->
                "Ingresa tu dirección."
            !domicilioValido(direccion) ->
                "Ingresa una dirección válida, máximo 200 caracteres."
            else -> null
        }
    }
    // Validar referencias
    fun errorReferencias(referencias: String): String? {
        return when {
            referencias.isBlank() ->
                "Ingresa las referencias de tu domicilio."
            !domicilioValido(referencias) ->
                "Ingresa referencias válidas, máximo 200 caracteres."
            else -> null
        }
    }
}