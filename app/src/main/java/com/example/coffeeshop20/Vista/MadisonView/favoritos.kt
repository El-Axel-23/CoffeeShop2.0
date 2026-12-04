package com.example.coffeeshop20.Vista.MadisonView

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Adaptador.MadisonAdapter.clsFavoritosAdaptador
import com.example.coffeeshop20.Modelo.MadisonModel.clsProductoFavoritoModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioSesionModelo
import com.example.coffeeshop20.Presentador.MadisonPresenter.clsFavoritosPresentador
import com.example.coffeeshop20.Redes.RetrofitCliente
import com.example.coffeeshop20.Vista.javi.MenuActivity
import com.example.coffeeshop20.Vista.javi.ProductoDetalleActivity

class favoritos : AppCompatActivity(),
    clsFavoritosPresentador.VistaFavoritos,
    clsFavoritosAdaptador.EventoFavorito,
    View.OnClickListener {

    private lateinit var presentador: clsFavoritosPresentador
    private lateinit var adaptador: clsFavoritosAdaptador

    private lateinit var rvFavoritos: RecyclerView
    private lateinit var layoutSinFavoritos: View
    private lateinit var progresoFavoritos: ProgressBar
    private lateinit var txtErrorFavoritos: TextView

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_favoritos)

        clsPantallaVista.ajustar(this)

        inicializarComponentes()
        configurarRecyclerView()

        presentador = clsFavoritosPresentador(this)

        configurarEventos()
    }

    // Inicializar componentes
    private fun inicializarComponentes() {

        rvFavoritos = findViewById(R.id.rvFavoritos)

        layoutSinFavoritos =
            findViewById(R.id.layoutSinFavoritos)

        progresoFavoritos =
            findViewById(R.id.progresoFavoritos)

        txtErrorFavoritos =
            findViewById(R.id.txtErrorFavoritos)
    }

    // Configurar lista de favoritos
    private fun configurarRecyclerView() {

        adaptador = clsFavoritosAdaptador(this)

        rvFavoritos.layoutManager =
            LinearLayoutManager(this)

        rvFavoritos.adapter = adaptador
    }

    // Configurar botones
    private fun configurarEventos() {

        clsAccesoVista.conectarBarra(this)

        val botones = intArrayOf(
            R.id.btnRegresarFavoritos,
            R.id.btnVerMenu,
            R.id.txtErrorFavoritos
        )

        for (id in botones) {

            findViewById<View>(id)
                .setOnClickListener(this)
        }
    }

    // Actualizar favoritos
    override fun onResume() {

        super.onResume()

        if (!clsUsuarioSesionModelo.sesionActiva()) {

            finish()
            return
        }

        presentador.obtenerFavoritos()
    }

    // Eventos de botones
    override fun onClick(v: View) {

        when (v.id) {

            R.id.btnRegresarFavoritos -> finish()

            R.id.btnVerMenu ->

                clsAccesoVista.abrir(
                    this,
                    MenuActivity::class.java
                )

            R.id.txtErrorFavoritos ->

                presentador.obtenerFavoritos()
        }
    }

    // Mostrar productos favoritos
    override fun mostrarFavoritos(
        favoritos: List<clsProductoFavoritoModelo>
    ) {

        adaptador.actualizarFavoritos(favoritos)

        rvFavoritos.visibility = View.VISIBLE
        layoutSinFavoritos.visibility = View.GONE
        txtErrorFavoritos.visibility = View.GONE
    }

    // Mostrar lista vacía
    override fun mostrarSinFavoritos() {

        adaptador.actualizarFavoritos(emptyList())

        rvFavoritos.visibility = View.GONE
        layoutSinFavoritos.visibility = View.VISIBLE
        txtErrorFavoritos.visibility = View.GONE
    }

    // Eliminar producto favorito
    override fun eliminarFavorito(idProducto: Int) {

        presentador.eliminarFavorito(idProducto)
    }

    // Abrir detalle del producto
    override fun abrirProducto(idProducto: Int) {

        val intent = Intent(
            this,
            ProductoDetalleActivity::class.java
        )

        intent.putExtra(
            ProductoDetalleActivity.EXTRA_ID_PRODUCTO,
            idProducto
        )

        startActivity(intent)
    }

    // Mostrar mensajes
    override fun mostrarMensaje(mensaje: String) {

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_SHORT
        ).show()
    }

    // Mostrar error
    override fun mostrarErrorLista(mensaje: String) {

        rvFavoritos.visibility = View.GONE
        layoutSinFavoritos.visibility = View.GONE

        txtErrorFavoritos.text = getString(
            R.string.m_fav_reintentar,
            mensaje
        )

        txtErrorFavoritos.visibility = View.VISIBLE
    }

    // Mostrar indicador de carga
    override fun mostrarCargando(cargando: Boolean) {

        progresoFavoritos.visibility =
            if (cargando)
                View.VISIBLE
            else
                View.GONE

        if (cargando) {

            txtErrorFavoritos.visibility = View.GONE
        }
    }

    // Controlar sesión expirada
    override fun sesionExpirada() {

        clsUsuarioSesionModelo.cerrarSesion()

        RetrofitCliente.limpiarSesion()

        mostrarMensaje(
            getString(R.string.m_fav_sesion_expirada)
        )

        val intent = Intent(
            this,
            iniciar_sesion::class.java
        )

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)

        finish()
    }

    // Cancelar peticiones pendientes
    override fun onDestroy() {

        presentador.cancelarPeticiones()

        super.onDestroy()
    }
}