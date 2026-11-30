package com.example.coffeeshop20.Presentador.YeseniaPresenter

import com.example.coffeeshop20.Interface.ApiService
import com.example.coffeeshop20.Modelo.YeseniaModelo.NotificacionesRespuesta
import com.example.coffeeshop20.Vista.YeseniaActivity.NotificacionesActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class NotificacionesPresenter(
    private val vista: NotificacionesActivity,
    private val apiService: ApiService
) {

    fun cargarNotificaciones(idUsuario: Int = 1) {
        apiService.obtenerNotificaciones(idUsuario = idUsuario)
            .enqueue(object : Callback<NotificacionesRespuesta> {
                override fun onResponse(
                    call: Call<NotificacionesRespuesta>,
                    response: Response<NotificacionesRespuesta>
                ) {
                    val body = response.body()
                    if (response.isSuccessful && body != null && body.success) {
                        if (body.notificaciones.isEmpty()) {
                            vista.mostrarEstadoVacio("No tienes notificaciones por ahora")
                        } else {
                            vista.mostrarNotificaciones(body.notificaciones)
                        }
                    } else {
                        vista.mostrarMensaje(body?.error ?: "No se pudieron cargar las notificaciones")
                        vista.mostrarEstadoVacio("No se pudieron cargar las notificaciones")
                    }
                }

                override fun onFailure(call: Call<NotificacionesRespuesta>, t: Throwable) {
                    vista.mostrarMensaje("Error de conexión: ${t.localizedMessage ?: "sin red"}")
                    vista.mostrarEstadoVacio("Error al cargar notificaciones")
                }
            })
    }
}