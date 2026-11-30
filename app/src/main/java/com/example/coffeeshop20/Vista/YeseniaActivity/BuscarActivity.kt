package com.example.coffeeshop20.Vista.YeseniaActivity

import android.content.Intent
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshop20.Modelo.YeseniaModelo.ProductoItem
import com.example.coffeeshop20.Presentador.YeseniaPresenter.BuscarPresenter
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Redes.RetrofitCliente

class BuscarActivity : AppCompatActivity() {

    private lateinit var presenter: BuscarPresenter
    private lateinit var etBuscar: EditText
    private val idUsuarioActual: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_busqueda)

        presenter = BuscarPresenter(
            vista = this,
            apiService = RetrofitCliente.apiService
        )

        // Ajusta R.id.etBuscar al ID real de tu EditText en activity_busqueda.xml
        etBuscar = findViewById(R.id.etBuscarProducto)
        etBuscar.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                val texto = etBuscar.text.toString().trim()
                if (texto.isNotEmpty()) {
                    presenter.buscar(texto, idUsuarioActual)
                } else {
                    mostrarMensaje("Escribe algo para buscar")
                }
                true
            } else {
                false
            }
        }
    }

    fun mostrarResultados(resultados: List<ProductoItem>) {
        if (resultados.isEmpty()) {
            startActivity(Intent(this, Sin_ResultadosActivity::class.java))
        } else {
            mostrarMensaje("Resultados encontrados: ${resultados.size}")
        }
    }

    fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}