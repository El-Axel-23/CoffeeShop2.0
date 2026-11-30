package com.example.coffeeshop20.Vista.YeseniaActivity

import android.content.Intent
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshop20.Modelo.YeseniaModelo.CategoriaItem
import com.example.coffeeshop20.Modelo.YeseniaModelo.ProductoItem
import com.example.coffeeshop20.Presentador.YeseniaPresenter.InicioPresenter
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Redes.RetrofitCliente
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class InicioActivity : AppCompatActivity() {

    private lateinit var presenter: InicioPresenter
    private lateinit var tvAvatar: TextView
    private lateinit var btnNotifications: ImageButton
    private lateinit var etSearch: EditText
    private lateinit var chipGroupCategories: ChipGroup
    private lateinit var tvFeaturedTitle: TextView
    private lateinit var bottomNav: BottomNavigationView

    private val idUsuarioActual: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inicio)

        inicializarVistas()
        configurarListeners()

        presenter = InicioPresenter(
            vista = this,
            apiService = RetrofitCliente.apiService
        )
        presenter.cargarInicio(idUsuarioActual)
    }

    override fun onResume() {
        super.onResume()
        if (::presenter.isInitialized) {
            presenter.cargarCantidadCarrito(idUsuarioActual)
        }
    }

    private fun inicializarVistas() {
        tvAvatar = findViewById(R.id.tvAvatar)
        btnNotifications = findViewById(R.id.btnNotifications)
        etSearch = findViewById(R.id.etSearch)
        chipGroupCategories = findViewById(R.id.chipGroupCategories)
        tvFeaturedTitle = findViewById(R.id.tvFeaturedTitle)
        bottomNav = findViewById(R.id.bottomNav)
    }

    private fun configurarListeners() {
        etSearch.isFocusable = false
        etSearch.isClickable = true
        etSearch.setOnClickListener {
            startActivity(Intent(this, BuscarActivity::class.java))
        }

        btnNotifications.setOnClickListener {
            startActivity(Intent(this, NotificacionesActivity::class.java))
        }

        chipGroupCategories.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            when (checkedId) {
                R.id.chipTodos -> presenter.cargarInicio(idUsuarioActual)
                R.id.chipCalientes -> presenter.filtrarPorCategoria(1, idUsuarioActual)
                R.id.chipFrios -> presenter.filtrarPorCategoria(2, idUsuarioActual)
                R.id.chipFrappes -> presenter.filtrarPorCategoria(3, idUsuarioActual)
            }
        }

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    presenter.cargarInicio(idUsuarioActual)
                    true
                }
                R.id.nav_menu -> {
                    mostrarMensaje("Menú")
                    true
                }
                R.id.nav_cart -> {
                    mostrarMensaje("Carrito")
                    true
                }
                R.id.nav_favorites -> {
                    mostrarMensaje("Favoritos")
                    true
                }
                R.id.nav_profile -> {
                    mostrarMensaje("Perfil")
                    true
                }
                else -> false
            }
        }
    }

    fun mostrarCategorias(categorias: List<CategoriaItem>) {
        chipGroupCategories.removeAllViews()

        val chipTodos = Chip(this).apply {
            text = "Todos"
            isCheckable = true
            isChecked = true
            setOnClickListener { presenter.cargarInicio(idUsuarioActual) }
        }
        chipGroupCategories.addView(chipTodos)

        categorias.forEach { categoria ->
            val chip = Chip(this).apply {
                text = categoria.nombre
                isCheckable = true
                setOnClickListener {
                    presenter.filtrarPorCategoria(categoria.idCategoria, idUsuarioActual)
                }
            }
            chipGroupCategories.addView(chip)
        }
    }

    fun mostrarDestacados(destacados: List<ProductoItem>) {
        tvFeaturedTitle.text = "CAFÉS DESTACADOS DE HOY (${destacados.size})"
    }

    fun mostrarMenuCompleto(productos: List<ProductoItem>) {
        // Aquí conectaremos cómo se pintan en cardItem1 / cardItem2 / cardMenu1 / cardMenu2 o en tu lista
    }

    fun actualizarBadgeCarrito(cantidad: Int) {
        val badge = bottomNav.getOrCreateBadge(R.id.nav_cart)
        if (cantidad > 0) {
            badge.isVisible = true
            badge.number = cantidad
        } else {
            badge.clearNumber()
            badge.isVisible = false
        }
    }

    fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}