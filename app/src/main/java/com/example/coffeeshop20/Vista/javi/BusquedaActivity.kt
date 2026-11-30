package com.example.coffeeshop20.Vista.javi

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doOnTextChanged
import com.example.coffeeshop20.Presentador.javi.clsBusquedaPresentador
import com.example.coffeeshop20.R
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class BusquedaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TERMINO = "termino"
    }
    private lateinit var presenter: clsBusquedaPresentador
    private lateinit var etBuscarProducto: EditText
    private lateinit var btnLimpiarBusqueda: ImageButton
    private lateinit var contenedorRecientes: LinearLayout
    private lateinit var chipGroupPopulares: ChipGroup

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_busqueda)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        etBuscarProducto = findViewById(R.id.etBuscarProducto)
        btnLimpiarBusqueda = findViewById(R.id.btnLimpiarBusqueda)
        contenedorRecientes = findViewById(R.id.contenedorRecientes)
        chipGroupPopulares = findViewById(R.id.chipGroupPopulares)

        presenter = clsBusquedaPresentador(this)

        // Si ya habia una busqueda en el menu aparece escrita para poder cambiarla
        val terminoActual = intent.getStringExtra(EXTRA_TERMINO) ?: ""
        etBuscarProducto.setText(terminoActual)
        etBuscarProducto.setSelection(terminoActual.length)
        btnLimpiarBusqueda.visibility = if (terminoActual.isEmpty()) View.GONE else View.VISIBLE

        configurarListeners()

        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE)
        etBuscarProducto.requestFocus()
        presenter.cargarBusquedas()
    }
    private fun configurarListeners() {
        findViewById<ImageButton>(R.id.btnRegresar).setOnClickListener { finish() }
        etBuscarProducto.doOnTextChanged { texto, _, _, _ ->
            btnLimpiarBusqueda.visibility = if (texto.isNullOrEmpty()) View.GONE else View.VISIBLE
        }
        etBuscarProducto.setOnEditorActionListener { _, accion, _ ->
            if (accion == EditorInfo.IME_ACTION_SEARCH) {
                presenter.confirmarBusqueda(etBuscarProducto.text.toString())
                true
            } else {
                false
            }
        }
        btnLimpiarBusqueda.setOnClickListener { etBuscarProducto.text.clear() }
    }
    fun mostrarBusquedas(recientes: List<String>, populares: List<String>) {
        val inflater = LayoutInflater.from(this)
        contenedorRecientes.removeAllViews()
        for (termino in recientes) {
            val fila = inflater.inflate(R.layout.item_busqueda_reciente, contenedorRecientes, false)
            fila.findViewById<TextView>(R.id.txtTermino).text = termino
            fila.setOnClickListener { presenter.confirmarBusqueda(termino) }
            contenedorRecientes.addView(fila)
        }
        chipGroupPopulares.removeAllViews()
        for (termino in populares) {
            val chip = inflater.inflate(R.layout.item_chip_popular, chipGroupPopulares, false) as Chip
            chip.text = termino
            chip.setOnClickListener { presenter.confirmarBusqueda(termino) }
            chipGroupPopulares.addView(chip)
        }
    }
    fun devolverTermino(termino: String) {
        val datos = Intent()
        datos.putExtra(EXTRA_TERMINO, termino)
        setResult(RESULT_OK, datos)
        finish()
    }
    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
}
