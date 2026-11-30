package com.example.coffeeshop20.Vista.YeseniaActivity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshop20.Modelo.YeseniaModelo.CategoriaItem
import com.example.coffeeshop20.Modelo.YeseniaModelo.ProductoItem
import com.example.coffeeshop20.Presentador.YeseniaPresenter.InicioPresenter
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Redes.RetrofitCliente
import com.google.android.material.chip.ChipGroup

class InicioActivity : AppCompatActivity() {

    private lateinit var presenter: InicioPresenter
    private val idUsuarioActual: Int = 1

    private var tvBadgeCarrito: TextView? = null
    private var tvFeaturedTitle: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inicio)

        presenter = InicioPresenter(
            vista = this,
            apiService = RetrofitCliente.apiService
        )

        tvBadgeCarrito = findViewById(R.id.tvBadgeCarrito)
        tvFeaturedTitle = findViewById(R.id.tvFeaturedTitle)

        configurarNavegacion()
        configurarChips()

        presenter.cargarInicio(idUsuarioActual)
        presenter.cargarCantidadCarrito(idUsuarioActual)
    }

    override fun onResume() {
        super.onResume()
        presenter.cargarCantidadCarrito(idUsuarioActual)
    }

    private fun configurarNavegacion() {
        // Ir a búsqueda al tocar la barra completa
        findViewById<View>(R.id.btnBuscar)?.setOnClickListener {
            startActivity(Intent(this, BuscarActivity::class.java))
        }

        // Ir a notificaciones
        findViewById<View>(R.id.btnNotifications)?.setOnClickListener {
            startActivity(Intent(this, NotificacionesActivity::class.java))
        }

        // Refrescar datos si tocan Inicio estando ya aquí
        findViewById<View>(R.id.navInicio)?.setOnClickListener {
            presenter.cargarInicio(idUsuarioActual)
            presenter.cargarCantidadCarrito(idUsuarioActual)
        }
    }

    private fun configurarChips() {
        findViewById<ChipGroup>(R.id.chipGroupCategories)?.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            when (checkedId) {
                R.id.chipTodos -> presenter.cargarInicio(idUsuarioActual)
                R.id.chipCalientes -> presenter.filtrarPorCategoria(idCategoria = 1, idUsuario = idUsuarioActual)
                R.id.chipFrios -> presenter.filtrarPorCategoria(idCategoria = 2, idUsuario = idUsuarioActual)
                R.id.chipFrappes -> presenter.filtrarPorCategoria(idCategoria = 3, idUsuario = idUsuarioActual)
            }
        }
    }

    fun mostrarDatosInicio(
        categorias: List<CategoriaItem>,
        populares: List<ProductoItem>,
        recomendados: List<ProductoItem>
    ) {
        tvFeaturedTitle?.text = "CAFÉS DESTACADOS DE HOY (${populares.size})"

        pintarTarjeta(findViewById(R.id.cardItem1), populares.getOrNull(0))
        pintarTarjeta(findViewById(R.id.cardItem2), populares.getOrNull(1))

        pintarTarjeta(findViewById(R.id.cardMenu1), recomendados.getOrNull(0))
        pintarTarjeta(findViewById(R.id.cardMenu2), recomendados.getOrNull(1))
    }

    fun mostrarProductosCategoria(productos: List<ProductoItem>) {
        pintarTarjeta(findViewById(R.id.cardMenu1), productos.getOrNull(0))
        pintarTarjeta(findViewById(R.id.cardMenu2), productos.getOrNull(1))
    }

    private fun pintarTarjeta(tarjeta: View?, producto: ProductoItem?) {
        if (tarjeta == null) return
        if (producto == null) {
            tarjeta.visibility = View.GONE
            return
        }

        tarjeta.visibility = View.VISIBLE
        tarjeta.findViewById<TextView>(R.id.tvNombreProducto)?.text = producto.nombre
        tarjeta.findViewById<TextView>(R.id.tvDescripcionProducto)?.text = producto.descripcion ?: ""
        tarjeta.findViewById<TextView>(R.id.tvPrecio)?.text = "$${producto.precio.toInt()}"
        tarjeta.findViewById<ImageView>(R.id.ivProducto)?.setImageResource(R.drawable.ic_coffee)

        tarjeta.findViewById<ImageView>(R.id.ivFavorito)?.setImageResource(
            if (producto.esFavorito == 1) R.drawable.m_fav_ic_corazon_lleno
            else R.drawable.ic_favorite_border
        )

        tarjeta.findViewById<FrameLayout>(R.id.btnAgregar)?.setOnClickListener {
            presenter.agregarProducto(
                idProducto = producto.idProducto,
                cantidad = 1,
                idUsuario = idUsuarioActual
            )
        }

        tarjeta.setOnClickListener {
            mostrarMensaje(producto.nombre)
        }
    }

    fun actualizarBadgeCarrito(totalItems: Int) {
        tvBadgeCarrito?.let { badge ->
            if (totalItems > 0) {
                badge.text = totalItems.toString()
                badge.visibility = View.VISIBLE
            } else {
                badge.visibility = View.GONE
            }
        }
    }

    fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}