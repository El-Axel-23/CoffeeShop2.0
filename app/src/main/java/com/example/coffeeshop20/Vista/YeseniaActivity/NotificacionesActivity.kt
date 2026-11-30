package com.example.coffeeshop20.Vista.YeseniaActivity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshop20.Modelo.YeseniaModelo.NotificacionItem
import com.example.coffeeshop20.Presentador.YeseniaPresenter.NotificacionesPresenter
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Redes.RetrofitCliente

class NotificacionesActivity : AppCompatActivity() {

    private lateinit var presenter: NotificacionesPresenter
    private val idUsuarioActual: Int = 1

    private var tvMensajeVacio: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_notificaciones)

        presenter = NotificacionesPresenter(
            vista = this,
            apiService = RetrofitCliente.apiService
        )

        tvMensajeVacio = findViewById(R.id.tvSinNotificaciones)

        findViewById<ImageButton>(R.id.ivVolver)?.setOnClickListener {
            finish()
        }

        presenter.cargarNotificaciones(idUsuarioActual)
    }

    fun mostrarNotificaciones(lista: List<NotificacionItem>) {
        tvMensajeVacio?.visibility = View.GONE
        // Aquí puedes conectar tu RecyclerView o mostrar los elementos recibidos
        mostrarMensaje("Notificaciones recibidas: ${lista.size}")
    }

    fun mostrarEstadoVacio(mensaje: String) {
        tvMensajeVacio?.let {
            it.text = mensaje
            it.visibility = View.VISIBLE
        }
    }

    fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}