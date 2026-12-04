package com.example.coffeeshop20.Presentador.AxelPresenter

import android.util.Log
import com.example.coffeeshop20.Modelo.AxelModels.RespuestaApi
import com.example.coffeeshop20.Modelo.AxelModels.Usuario
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioSesionModelo
import com.example.coffeeshop20.Redes.RetrofitCliente
import com.example.coffeeshop20.Vista.AxelActivity.clsPerfilActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class clsPerfilPresenter(
    private val view: clsPerfilActivity
) {

    private var peticion: Call<RespuestaApi<Usuario>>? = null

    fun cargarPerfil() {

        cancelarPeticiones()

        val usuarioSesion = clsUsuarioSesionModelo.obtenerUsuario()

        if (usuarioSesion == null) {
            view.sesionExpirada()
            return
        }

        val usuario = Usuario(
            id_usuario = usuarioSesion.id_usuario,
            nombre_completo = usuarioSesion.nombre_completo,
            correo = usuarioSesion.correo,
            telefono = usuarioSesion.telefono
        )

        view.mostrarPerfil(
            usuario,
            obtenerIniciales(usuario.nombre_completo)
        )

        view.mostrarCargando()

        val idUsuario = usuarioSesion.id_usuario

        peticion = RetrofitCliente.apiService.obtenerPerfil()

        peticion?.enqueue(
            object : Callback<RespuestaApi<Usuario>> {

                override fun onResponse(call: Call<RespuestaApi<Usuario>>, response: Response<RespuestaApi<Usuario>>) {

                    if (call.isCanceled) return

                    if (clsUsuarioSesionModelo.obtenerIdUsuario() != idUsuario) {
                        return
                    }

                    view.ocultarCargando()

                    when {

                        response.code() == 401 -> {
                            Log.e("PERFIL_DEBUG", "La API obtener_perfil.php devolvió HTTP 401")
                            view.sesionExpirada()
                        }

                        response.isSuccessful -> {
                            procesarRespuesta(response.body())
                        }

                        else -> {
                            view.mostrarError("No fue posible actualizar el perfil.")
                        }
                    }
                }

                override fun onFailure(call: Call<RespuestaApi<Usuario>>, t: Throwable) {

                    if (call.isCanceled) return

                    if (clsUsuarioSesionModelo.obtenerIdUsuario() != idUsuario) {
                        return
                    }
                    view.ocultarCargando()
                    view.mostrarError("Sin conexión. Presiona para reintentar.")
                }
            }
        )
    }

    fun procesarRespuesta(respuesta: RespuestaApi<Usuario>?) {

        if (respuesta == null) {
            view.mostrarError("No se recibió respuesta.")
            return
        }

        if (respuesta.status != "success") {
            view.mostrarError(respuesta.message)
            return
        }

        val usuario = respuesta.data

        if (usuario == null) {
            view.mostrarError("No se encontró el usuario.")
            return
        }

        val sesion = clsUsuarioSesionModelo.obtenerUsuario() ?: return
        if (usuario.id_usuario != sesion.id_usuario) {
            view.mostrarError("Los datos del usuario no coinciden.")
            return
        }

        clsUsuarioSesionModelo.guardar(
            sesion.copy(
                nombre_completo = usuario.nombre_completo,
                correo = usuario.correo,
                telefono = usuario.telefono
            )
        )

        view.mostrarPerfil(usuario, obtenerIniciales(usuario.nombre_completo))
    }

    fun cancelarPeticiones() {

        peticion?.cancel()
        peticion = null
    }

    companion object {

        fun obtenerIniciales(nombre: String): String {

            val partes = nombre.trim().split(Regex("\\s+"))
            if (partes.size >= 2) {
                return (partes.first().take(1) + partes.last().take(1)).uppercase()
            }

            return nombre.trim().take(2).uppercase()
        }
    }
}