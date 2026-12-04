package com.example.coffeeshop20.Vista.AxelActivity

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.Adaptador.AxelAdapter.PreguntaAdapter
import com.example.coffeeshop20.Modelo.AxelModels.PreguntaFrecuente
import com.example.coffeeshop20.Presentador.AxelPresenter.clsAyudaPresenter
import com.example.coffeeshop20.Vista.MadisonView.clsAccesoVista
import com.example.coffeeshop20.Vista.MadisonView.clsPantallaVista
import com.example.coffeeshop20.R

class clsAyudaActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var progressBar: ProgressBar
    private lateinit var tvError: TextView
    private lateinit var rvPreguntas: RecyclerView

    private lateinit var presenter: clsAyudaPresenter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ayuda)
        clsPantallaVista.ajustar(this)
        inicializarComponentes()
        presenter = clsAyudaPresenter(this)
        configurarEventos()
        presenter.cargarPreguntas()
    }

    private fun inicializarComponentes() {
        progressBar = findViewById(R.id.progressBar)
        tvError = findViewById(R.id.tvError)
        rvPreguntas = findViewById(R.id.rvPreguntas)
        rvPreguntas.layoutManager = LinearLayoutManager(this)
    }

    private fun configurarEventos() {
        clsAccesoVista.conectarBarra(this)
        findViewById<View>(R.id.btnAtras).setOnClickListener(this)
    }

    override fun onClick(v: View) {

        when (v.id) {
            R.id.btnAtras -> finish()
        }
    }

    fun mostrarCargando() {
        progressBar.visibility = View.VISIBLE
        tvError.visibility = View.GONE
        rvPreguntas.visibility = View.GONE
    }

    fun ocultarCargando() {
        progressBar.visibility = View.GONE
    }

    fun mostrarPreguntas(lista: List<PreguntaFrecuente>) {
        tvError.visibility = View.GONE
        rvPreguntas.visibility = View.VISIBLE
        rvPreguntas.adapter = PreguntaAdapter(lista)
    }

    fun mostrarError(mensaje: String) {
        tvError.text = mensaje
        tvError.visibility = View.VISIBLE
        rvPreguntas.visibility = View.GONE
    }
}