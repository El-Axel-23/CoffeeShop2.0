package com.example.coffeeshop20.Presentador.YeseniaPresenter

import com.example.coffeeshop20.Interface.ApiService
import com.example.coffeeshop20.Modelo.YeseniaModelo.BusquedaRespuesta
import com.example.coffeeshop20.Vista.YeseniaActivity.BuscarActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class BuscarPresenter(
    private val vista: BuscarActivity,
    private val apiService: ApiService
) {

    fun buscar(texto: String, idUsuario: Int = 1) {
        apiService.buscarProductos(query = texto.trim(), idUsuario = idUsuario)
            .enqueue(object : Callback<BusquedaRespuesta> {
                override fun onResponse(
                    call: Call<BusquedaRespuesta>,
                    response: Response<BusquedaRespuesta>
                ) {
                    val body = response.body()
                    if (response.isSuccessful && body != null && body.success) {
                        vista.mostrarResultados(body.resultados.orEmpty())
                    } else {
                        vista.mostrarMensaje(body?.error ?: "No se encontraron resultados")
                        vista.mostrarResultados(emptyList())
                    }
                }

                override fun onFailure(call: Call<BusquedaRespuesta>, t: Throwable) {
                    vista.mostrarMensaje("Error al buscar: ${t.localizedMessage ?: "sin red"}")
                }
            })
    }
}