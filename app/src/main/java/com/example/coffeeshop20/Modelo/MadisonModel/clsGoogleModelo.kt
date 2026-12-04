package com.example.coffeeshop20.Modelo.MadisonModel

import kotlinx.serialization.Serializable

// Datos enviados a la API de Google
@Serializable
data class clsGoogleModelo(
    val id_token: String,
    val acepto_terminos: Boolean = false,
    val accion: String = "iniciar",
    val nombre_completo: String? = null,
    val telefono: String? = null,
    val direccion: String? = null,
    val referencias: String? = null,
    val contrasena: String? = null,
    val confirmar_contrasena: String? = null,
    val leyo_privacidad: Boolean = false
)

// Datos pendientes del usuario
@Serializable
data class clsPerfilGoogleModelo(
    val nombre_completo: String,
    val correo: String,
    val telefono: String,
    val direccion: String,
    val referencias: String,
    val requiere_contrasena: Boolean,
    val requiere_terminos: Boolean
)
// Solicitar nonce
@Serializable
data class clsSolicitudNonceModelo(
    val accion: String
)
// Recibir nonce
@Serializable
data class clsNonceModelo(
    val nonce: String
)