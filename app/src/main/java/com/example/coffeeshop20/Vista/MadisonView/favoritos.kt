package com.example.coffeeshop20.Vista.MadisonView

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Adaptador.MadisonAdapter.clsFavoritosAdaptador
import com.example.coffeeshop20.Modelo.MadisonModel.clsProductoFavoritoModelo
import com.example.coffeeshop20.Presentador.MadisonPresenter.clsFavoritosPresentador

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
        setContentView(R.layout.activity_favoritos)

        inicializarComponentes()
        configurarRecyclerView()
        configurarEventos()

        presentador = clsFavoritosPresentador(this)
    }

    // Inicializar componentes
    private fun inicializarComponentes() {

        rvFavoritos = findViewById(R.id.rvFavoritos)
        layoutSinFavoritos = findViewById(R.id.layoutSinFavoritos)
        progresoFavoritos = findViewById(R.id.progresoFavoritos)
        txtErrorFavoritos = findViewById(R.id.txtErrorFavoritos)

        layoutSinFavoritos.visibility = View.GONE

        findViewById<View>(R.id.navFavoritos).isSelected = true
    }

    // Configurar lista
    private fun configurarRecyclerView() {

        adaptador = clsFavoritosAdaptador(
            this,
            "http://192.168.1.69/"
        )

        rvFavoritos.layoutManager = LinearLayoutManager(this)
        rvFavoritos.adapter = adaptador
    }

    // Configurar botones
    private fun configurarEventos() {

        val botones = intArrayOf(
            R.id.btnRegresarFavoritos,
            R.id.btnVerMenu,
            R.id.navInicio,
            R.id.navMenu,
            R.id.navCarrito,
            R.id.navFavoritos,
            R.id.navPerfil,
            R.id.txtErrorFavoritos
        )

        for (id in botones) {
            findViewById<View>(id).setOnClickListener(this)
        }
    }

    // Actualizar favoritos
    override fun onResume() {
        super.onResume()
        presentador.obtenerFavoritos()
    }

    // Eventos de botones
    override fun onClick(v: View) {

        when (v.id) {

            R.id.btnRegresarFavoritos -> finish()

            R.id.navInicio ->
                abrirPantalla(".Vista.MainActivity")

            R.id.btnVerMenu, R.id.navMenu ->
                abrirPantalla(".Vista.menu")

            R.id.navCarrito ->
                abrirPantalla(".Vista.carrito")

            R.id.navPerfil ->
                abrirPantalla(".Vista.perfil")

            R.id.navFavoritos, R.id.txtErrorFavoritos ->
                presentador.obtenerFavoritos()
        }
    }

    // Mostrar productos
    override fun mostrarFavoritos(favoritos: List<clsProductoFavoritoModelo>) {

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

    // Eliminar producto
    override fun eliminarFavorito(idProducto: Int) {
        presentador.eliminarFavorito(idProducto)
    }

    // Mostrar mensaje
    override fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }

    // Mostrar error
    override fun mostrarErrorLista(mensaje: String) {

        rvFavoritos.visibility = View.GONE
        layoutSinFavoritos.visibility = View.GONE

        txtErrorFavoritos.text = getString(R.string.m_fav_reintentar, mensaje)
        txtErrorFavoritos.visibility = View.VISIBLE
    }

    // Mostrar carga
    override fun mostrarCargando(cargando: Boolean) {

        progresoFavoritos.visibility =
            if (cargando) View.VISIBLE else View.GONE

        if (cargando) {
            txtErrorFavoritos.visibility = View.GONE
        }
    }

    // Controlar sesión expirada
    override fun sesionExpirada() {

        mostrarMensaje(getString(R.string.m_fav_sesion_expirada))

        val intent = Intent(this, iniciar_sesion::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }

    // Abrir pantalla
    private fun abrirPantalla(pantalla: String) {

        try {
            val intent = Intent()
            intent.setClassName(this, packageName + pantalla)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)

        } catch (e: ActivityNotFoundException) {
            mostrarMensaje(getString(R.string.m_fav_pantalla_no_disponible))
        }
    }

    // Cancelar peticiones
    override fun onDestroy() {
        presentador.cancelarPeticiones()
        super.onDestroy()
    }
}