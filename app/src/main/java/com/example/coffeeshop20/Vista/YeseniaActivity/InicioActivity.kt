package com.example.coffeeshop20.Vista.YeseniaActivity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.Adaptador.YeseniaAdapter.ProductoAdapter
import com.example.coffeeshop20.Interface.ApiService
import com.example.coffeeshop20.Modelo.YeseniaModelo.CategoriaItem
import com.example.coffeeshop20.Modelo.YeseniaModelo.ProductoItem
import com.example.coffeeshop20.Presentador.YeseniaPresenter.InicioPresenter
import com.example.coffeeshop20.R
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class InicioActivity : AppCompatActivity() {

    private lateinit var presentador: InicioPresenter
    private lateinit var destacadosAdapter: ProductoAdapter
    private lateinit var menuAdapter: ProductoAdapter
    private lateinit var bottomNav: BottomNavigationView
    private lateinit var chipGroup: ChipGroup
    private val idUsuarioActual = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inicio)

        val rvDestacados = findViewById<RecyclerView>(R.id.rvDestacados)
        val rvMenuCompleto = findViewById<RecyclerView>(R.id.rvMenuCompleto)
        val etSearch = findViewById<EditText>(R.id.etSearch)
        chipGroup = findViewById(R.id.chipGroupCategories)
        bottomNav = findViewById(R.id.bottomNav)

        // Si ya tienes una clase en Redes (ej. RetrofitClient), cámbiala aquí por la tuya
        val apiService = Retrofit.Builder()
            .baseUrl("http://10.0.2.2/coffee_shop_api/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

        presentador = InicioPresenter(this, apiService)

        destacadosAdapter = ProductoAdapter(
            items = emptyList(),
            onFavoritoClick = { presentador.toggleFavorito(it, idUsuarioActual) },
            onAgregarClick = { presentador.agregarAlCarrito(it, idUsuarioActual) },
            onProductoClick = { /* Abrir detalle del producto si lo necesitas */ }
        )
        rvDestacados.layoutManager = GridLayoutManager(this, 2)
        rvDestacados.adapter = destacadosAdapter

        menuAdapter = ProductoAdapter(
            items = emptyList(),
            onFavoritoClick = { presentador.toggleFavorito(it, idUsuarioActual) },
            onAgregarClick = { presentador.agregarAlCarrito(it, idUsuarioActual) },
            onProductoClick = { /* Abrir detalle del producto si lo necesitas */ }
        )
        rvMenuCompleto.layoutManager = GridLayoutManager(this, 2)
        rvMenuCompleto.adapter = menuAdapter

        etSearch.setOnClickListener {
            startActivity(Intent(this, BusquedaActivity::class.java))
        }

        presentador.cargarInicio(idUsuarioActual)
    }

    fun mostrarCategorias(categorias: List<CategoriaItem>) {
        // Conserva el chip "Todos" (id 0) y agrega las categorías que vienen de MySQL
        for (i in chipGroup.childCount - 1 downTo 1) {
            chipGroup.removeViewAt(i)
        }

        categorias.forEach { cat ->
            val chip = Chip(this).apply {
                text = cat.nombre
                id = View.generateViewId()
                isCheckable = true
                setChipBackgroundColorResource(R.color.chip_background_selector)
                setTextColor(resources.getColorStateList(R.color.chip_text_selector, theme))
                chipStrokeWidth = 0f
                chipCornerRadius = 40f
                setOnClickListener {
                    presentador.filtrarPorCategoria(cat.idCategoria, idUsuarioActual)
                }
            }
            chipGroup.addView(chip)
        }
    }

    fun mostrarDestacados(destacados: List<ProductoItem>) {
        destacadosAdapter.actualizarLista(destacados.take(2))
    }

    fun mostrarMenuCompleto(productos: List<ProductoItem>) {
        menuAdapter.actualizarLista(productos)
    }

    fun actualizarBadgeCarrito(cantidad: Int) {
        val badge = bottomNav.getOrCreateBadge(R.id.nav_cart)
        badge.isVisible = cantidad > 0
        badge.number = cantidad
        badge.backgroundColor = getColor(R.color.cafe)
        badge.badgeTextColor = getColor(R.color.white)
    }

    fun mostrarMensaje(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
    }
}