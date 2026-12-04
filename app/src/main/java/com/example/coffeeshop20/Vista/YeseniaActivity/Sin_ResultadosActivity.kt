package com.example.coffeeshop20.Vista.YeseniaActivity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Vista.MadisonView.clsPantallaVista
import com.example.coffeeshop20.Vista.MadisonView.clsAccesoVista
import com.example.coffeeshop20.Vista.javi.MenuActivity
import com.example.coffeeshop20.Vista.javi.BusquedaActivity

class Sin_ResultadosActivity : AppCompatActivity(),
    View.OnClickListener {

    private lateinit var campo: EditText

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_sin_resultados)

        clsPantallaVista.ajustar(this)

        clsAccesoVista.conectarBarra(this)

        campo = findViewById(R.id.etSearchQuery)

        mostrarTermino()

        configurarEventos()
    }

    // Mostrar el término recibido
    private fun mostrarTermino() {

        val termino = intent.getStringExtra(
            BusquedaActivity.EXTRA_TERMINO
        ).orEmpty().trim().take(60)

        campo.setText(termino)

        findViewById<TextView>(
            R.id.tvNoResultsTitle
        ).text =
            if (termino.isEmpty())
                "No encontramos productos"
            else
                "No encontramos \"$termino\""

        findViewById<View>(
            R.id.btnClearQuery
        ).visibility =
            if (termino.isEmpty())
                View.GONE
            else
                View.VISIBLE
    }

    // Configurar botones
    private fun configurarEventos() {

        val botones = intArrayOf(
            R.id.btnBack,
            R.id.btnVerMenu,
            R.id.btnClearQuery,
            R.id.etSearchQuery,
            R.id.searchBox
        )

        for (id in botones) {

            findViewById<View>(id)
                .setOnClickListener(this)
        }
    }

    // Eventos de botones
    override fun onClick(v: View) {

        when (v.id) {

            R.id.btnBack -> regresarInicio()

            R.id.btnVerMenu -> abrirMenu()

            R.id.btnClearQuery -> abrirBusqueda("")

            R.id.etSearchQuery,
            R.id.searchBox ->

                abrirBusqueda(
                    campo.text.toString()
                )
        }
    }

    // Abrir el buscador compartido
    private fun abrirBusqueda(termino: String) {

        val intent = Intent(
            this,
            BuscarActivity::class.java
        )

        intent.putExtra(
            BusquedaActivity.EXTRA_TERMINO,
            termino
        )

        startActivity(intent)

        finish()
    }

    // Abrir Menú sin filtros
    private fun abrirMenu() {

        val intent = Intent(
            this,
            MenuActivity::class.java
        )

        intent.putExtra(
            BusquedaActivity.EXTRA_TERMINO,
            ""
        )

        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP

        startActivity(intent)

        finish()
    }

    // Regresar a Inicio
    private fun regresarInicio() {

        val intent = Intent(
            this,
            InicioActivity::class.java
        )

        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP

        startActivity(intent)

        finish()
    }
}