package com.example.coffeeshop20.Vista.YeseniaActivity

import com.example.coffeeshop20.Adaptador.YeseniaAdapter.NotificacionAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.Vista.MadisonView.clsPantallaVista
import androidx.activity.enableEdgeToEdge
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioSesionModelo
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
    private val idUsuarioActual: Int
        get() = clsUsuarioSesionModelo.obtenerIdUsuario()

    private var tvMensajeVacio: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notificaciones)
        clsPantallaVista.ajustar(this)

        presenter = NotificacionesPresenter(
            vista = this,
            apiService = RetrofitCliente.apiService
        )

        tvMensajeVacio = findViewById(R.id.tvSinNotificaciones)

        findViewById<ImageButton>(R.id.ivVolver)?.setOnClickListener {
            finish()
        }

        if (idUsuarioActual <= 0) { finish(); return }
        presenter.cargarNotificaciones(idUsuarioActual)
    }

    fun mostrarNotificaciones(lista: List<NotificacionItem>) {
        tvMensajeVacio?.visibility = View.GONE
        findViewById<RecyclerView>(R.id.rvNotificaciones).adapter = NotificacionAdapter(lista)
        if (lista.isEmpty()) mostrarEstadoVacio("No tienes notificaciones por ahora")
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