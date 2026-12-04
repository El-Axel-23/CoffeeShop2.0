package com.example.coffeeshop20.Presentador.YeseniaPresenter

import com.example.coffeeshop20.Interface.ApiService
import com.example.coffeeshop20.Vista.YeseniaActivity.BuscarActivity

class BuscarPresenter(
    private val vista: BuscarActivity,
    @Suppress("UNUSED_PARAMETER")
    apiService: ApiService? = null
) {

    // Abrir el buscador compartido
    fun buscar(
        texto: String,
        @Suppress("UNUSED_PARAMETER")
        idUsuario: Int = 0
    ) {

        vista.abrirBuscador(
            texto.trim().take(60)
        )
    }
}