package com.example.coffeeshop20.Modelo.MadisonModel

object clsUsuarioSesionModelo {
    @Volatile private var usuario: clsUsuarioLoginModelo? = null
    fun guardar(datos: clsUsuarioLoginModelo) { usuario = datos }
    fun obtenerUsuario(): clsUsuarioLoginModelo? = usuario
    fun obtenerIdUsuario(): Int = usuario?.id_usuario ?: 0
    fun sesionActiva(): Boolean = obtenerIdUsuario() > 0
    fun cerrarSesion() { usuario = null }
}
