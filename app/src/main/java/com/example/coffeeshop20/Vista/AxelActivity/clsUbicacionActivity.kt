package com.example.coffeeshop20.Vista.AxelActivity

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshop20.Modelo.AxelModels.Cafeteria
import com.example.coffeeshop20.Presentador.AxelPresenter.clsUbicacionPresenter
import com.example.coffeeshop20.Vista.MadisonView.clsAccesoVista
import com.example.coffeeshop20.Vista.MadisonView.clsPantallaVista
import com.example.coffeeshop20.R
import org.json.JSONObject

class clsUbicacionActivity : AppCompatActivity(), View.OnClickListener {
    private lateinit var progressBar: ProgressBar
    private lateinit var tvError: TextView
    private lateinit var tvNombre: TextView
    private lateinit var tvDireccion: TextView
    private lateinit var tvHorario: TextView
    private lateinit var webMapa: WebView
    private lateinit var presenter: clsUbicacionPresenter
    private var latitud: Double? = null
    private var longitud: Double? = null
    private var mapaListo = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_ubicacion)
        clsPantallaVista.ajustar(this)
        inicializarComponentes()
        presenter = clsUbicacionPresenter(this)
        configurarEventos()
        configurarMapa()
        presenter.cargarCafeteria()
    }

    private fun inicializarComponentes() {
        progressBar = findViewById(R.id.progressBar)
        tvError = findViewById(R.id.tvError)
        tvNombre = findViewById(R.id.tvNombreCafeteria)
        tvDireccion = findViewById(R.id.tvDireccion)
        tvHorario = findViewById(R.id.tvHorario)
        webMapa = findViewById(R.id.webMapa)
    }

    private fun configurarEventos() {
        clsAccesoVista.conectarBarra(this)
        findViewById<View>(R.id.btnAtras).setOnClickListener(this)
        findViewById<View>(R.id.btnVerRuta).setOnClickListener(this)
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.btnAtras -> finish()
            R.id.btnVerRuta -> abrirRuta()
        }
    }

    private fun configurarMapa() {
        webMapa.settings.javaScriptEnabled = true
        webMapa.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                if (isDestroyed || isFinishing) return
                mapaListo = true
                actualizarMarcador()
            }
        }
        webMapa.loadUrl("file:///android_res/raw/mapa_ubicacion.html")
    }

    private fun actualizarMarcador() {
        if (isDestroyed || isFinishing) return
        val lat = latitud
        val lon = longitud
        if (mapaListo && lat != null && lon != null) {
            val nombreSeguro = JSONObject.quote(tvNombre.text.toString())
            val codigo = "actualizarUbicacion($lat, $lon, $nombreSeguro)"
            webMapa.evaluateJavascript(codigo, null)
        }
    }

    fun mostrarCargando() {
        progressBar.visibility = View.VISIBLE
        tvError.visibility = View.GONE
    }

    fun ocultarCargando() {
        progressBar.visibility = View.GONE
    }

    fun mostrarCafeteria(cafeteria: Cafeteria, horario: String) {

        if (isDestroyed || isFinishing) return
        tvError.visibility = View.GONE
        tvNombre.text = cafeteria.nombre
        tvDireccion.text = cafeteria.direccion
        tvHorario.text = horario
        latitud = cafeteria.latitud
        longitud = cafeteria.longitud
        actualizarMarcador()
    }

    private fun abrirRuta() {
        val lat = latitud
        val lon = longitud
        if (lat == null || lon == null) {
            mostrarError("Todavía no se han cargado las coordenadas.")
            return
        }

        val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lon")

        val intent = Intent(Intent.ACTION_VIEW, uri)

        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            mostrarError("No se encontró una aplicación para mostrar la ruta.")
        }
    }

    fun mostrarError(mensaje: String) {
        tvError.text = mensaje
        tvError.visibility = View.VISIBLE
    }

    override fun onResume() {
        super.onResume()
        webMapa.onResume()
    }

    override fun onPause() {
        webMapa.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        mapaListo = false
        webMapa.stopLoading()
        webMapa.destroy()
        super.onDestroy()
    }
}