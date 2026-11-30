package com.example.coffeeshop20.Vista.YeseniaActivity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import com.example.coffeeshop20.Modelo.YeseniaModelo.ProductoItem
import com.example.coffeeshop20.Presentador.YeseniaPresenter.BuscarPresenter
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Redes.RetrofitCliente

class BuscarActivity : AppCompatActivity() {

    private lateinit var presenter: BuscarPresenter
    private lateinit var etBuscarProducto: EditText
    private lateinit var btnLimpiarBusqueda: ImageButton
    private lateinit var btnRegresar: ImageButton

    private val idUsuarioActual: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_busqueda)

        presenter = BuscarPresenter(
            vista = this,
            apiService = RetrofitCliente.apiService
        )

        etBuscarProducto = findViewById(R.id.etBuscarProducto)
        btnLimpiarBusqueda = findViewById(R.id.btnLimpiarBusqueda)
        btnRegresar = findViewById(R.id.btnRegresar)

        configurarListeners()
    }

    private fun configurarListeners() {
        btnRegresar.setOnClickListener {
            finish()
        }

        etBuscarProducto.doOnTextChanged { texto, _, _, _ ->
            btnLimpiarBusqueda.visibility = if (texto.isNullOrEmpty()) View.GONE else View.VISIBLE
        }

        btnLimpiarBusqueda.setOnClickListener {
            etBuscarProducto.text.clear()
        }

        etBuscarProducto.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                val termino = etBuscarProducto.text.toString().trim()
                if (termino.isEmpty()) {
                    mostrarMensaje("Escribe un producto para buscar")
                } else {
                    presenter.buscar(termino, idUsuarioActual)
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