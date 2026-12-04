package com.example.coffeeshop20.Presentador.MadisonPresenter

import com.example.coffeeshop20.Modelo.MadisonModel.clsGoogleModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsLoginModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsPerfilGoogleModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaLoginModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioLoginModelo

class clsLoginPresentador(private val vista: VistaLogin) : clsLoginModelo.RespuestaLogin {
    private val modelo = clsLoginModelo()
    private val validar = ValidacionesPresentador
    private var cargando = false
    interface VistaLogin {
        fun mostrarMensaje(mensaje: String)
        fun errorCorreo(mensaje: String)
        fun errorContrasena(mensaje: String)
        fun mostrarCargando(cargando: Boolean)
        fun inicioCorrecto(usuario: clsUsuarioLoginModelo)
    }
    // Campos del formulario de Google
    enum class CampoGoogle {
        NOMBRE,
        TELEFONO,
        DIRECCION,
        REFERENCIAS,
        CONTRASENA,
        CONFIRMACION,
        TERMINOS,
        PRIVACIDAD,
        GENERAL
    }
    // Error de validación
    data class ErrorGoogle(val campo: CampoGoogle, val mensaje: String)
    // Validar e iniciar sesión tradicional
    fun iniciarSesion(correo: String, contrasena: String) {
        if (cargando) return
        val correoUsuario = correo.trim()
        val errorCorreo = validar.errorCorreo(correoUsuario)
        val errorClave = validar.errorContrasena(contrasena, false)
        when {
            errorCorreo != null ->
                vista.errorCorreo(errorCorreo)
            errorClave != null ->
                vista.errorContrasena(errorClave)
            else -> {
                cambiarCarga(true)
                modelo.iniciarSesion(
                    correoUsuario,
                    contrasena,
                    this
                )
            }
        }
    }
    // Preparar inicio con Google
    fun prepararGoogle() {
        cambiarCarga(true)
    }
    // Solicitar código de seguridad
    fun solicitarNonceGoogle(respuesta: clsLoginModelo.RespuestaNonce) {
        modelo.solicitarNonceGoogle(respuesta)
    }
    // Autenticación con Google
    fun iniciarGoogle(datos: clsGoogleModelo,
        respuestaTerminos: clsLoginModelo.RespuestaTerminos? = null) {
        if (datos.id_token.isBlank()) {
            loginIncorrecto("No se recibió el token de Google.")
            return
        }
        cambiarCarga(true)
        val respuestaPendiente =
            if (respuestaTerminos != null) {
                object : clsLoginModelo.RespuestaTerminos {
                    override fun solicitarTerminos(
                        perfil: clsPerfilGoogleModelo) {
                        cambiarCarga(false)
                        respuestaTerminos.solicitarTerminos(perfil)
                    }
                }
            } else {
                null
            }
        modelo.iniciarGoogle(
            datos, this, respuestaPendiente)
    }
    // Validar y completar datos de Google
    fun completarGoogle(datos: clsGoogleModelo, perfil: clsPerfilGoogleModelo): ErrorGoogle? {
        if (cargando) {
            return ErrorGoogle(CampoGoogle.GENERAL, "Hay una solicitud en proceso.")
        }
        // Preparar datos
        val nombre = datos.nombre_completo.orEmpty().trim()
        val telefono = datos.telefono.orEmpty().trim()
        val direccion = validar.limpiarDomicilio(datos.direccion.orEmpty())
        val referencias = validar.limpiarDomicilio(datos.referencias.orEmpty())
        val contrasena = datos.contrasena.orEmpty()
        val confirmar = datos.confirmar_contrasena.orEmpty()
        // Validar nombre
        val errorNombre = validar.errorNombre(nombre)
        if (errorNombre != null) {
            return ErrorGoogle(CampoGoogle.NOMBRE, errorNombre)
        }
        // Validar teléfono
        val errorTelefono = validar.errorTelefono(telefono)
        if (errorTelefono != null) {
            return ErrorGoogle(
                CampoGoogle.TELEFONO,
                errorTelefono
            )
        }
        // Validar dirección
        val errorDireccion = validar.errorDireccion(direccion)
        if (errorDireccion != null) {
            return ErrorGoogle(
                CampoGoogle.DIRECCION,
                errorDireccion
            )
        }
        // Validar referencias
        val errorReferencias = validar.errorReferencias(referencias)
        if (errorReferencias != null) {
            return ErrorGoogle(
                CampoGoogle.REFERENCIAS,
                errorReferencias
            )
        }
        // Validar contraseña pendiente
        if (perfil.requiere_contrasena) {
            val errorClave = validar.errorContrasena(contrasena)
            if (errorClave != null) {
                return ErrorGoogle(
                    CampoGoogle.CONTRASENA,
                    errorClave
                )
            }
            val errorConfirmar = validar.errorConfirmacion(
                contrasena,
                confirmar
            )
            if (errorConfirmar != null) {

                return ErrorGoogle(
                    CampoGoogle.CONFIRMACION,
                    errorConfirmar
                )
            }
        }

        // Validar documentos legales
        if (perfil.requiere_terminos) {

            if (!datos.acepto_terminos) {

                return ErrorGoogle(
                    CampoGoogle.TERMINOS,
                    "Debes aceptar los términos y condiciones."
                )
            }

            if (!datos.leyo_privacidad) {

                return ErrorGoogle(
                    CampoGoogle.PRIVACIDAD,
                    "Debes confirmar la lectura del aviso de privacidad."
                )
            }
        }
        // Comprobar token
        if (datos.id_token.isBlank()) {
            return ErrorGoogle(
                CampoGoogle.GENERAL,
                "No se recibió el token de Google."
            )
        }

        // Preparar información validada
        val datosValidados = datos.copy(
            accion = "completar",
            nombre_completo = nombre,
            telefono = telefono,
            direccion = direccion,
            referencias = referencias,
            contrasena = if (perfil.requiere_contrasena)
                contrasena else null,
            confirmar_contrasena = if (perfil.requiere_contrasena)
                confirmar else null
        )
        // Enviar información al servidor
        iniciarGoogle(datosValidados)
        return null
    }
    // Inicio correcto
    override fun loginCorrecto(
        respuesta: clsRespuestaLoginModelo
    ) {
        cambiarCarga(false)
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
    // Inicio incorrecto
    override fun loginIncorrecto(mensaje: String) {
        cambiarCarga(false)
        vista.mostrarMensaje(mensaje)
    }
    // Controlar carga
    private fun cambiarCarga(estado: Boolean) {
        cargando = estado
        vista.mostrarCargando(estado)
    }
    // Cancelar peticiones
    fun cancelarPeticion() {
        modelo.cancelarPeticion()
        cargando = false
    }
}