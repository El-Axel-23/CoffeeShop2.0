package com.example.coffeeshop20.Vista.javi

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.Adaptador.javi.CategoriasAdaptador
import com.example.coffeeshop20.Adaptador.javi.ProductosAdaptador
import com.example.coffeeshop20.Modelo.javi.dataCategoria
import com.example.coffeeshop20.Modelo.javi.dataProducto
import com.example.coffeeshop20.Presentador.javi.clsMenuPresentador
import com.example.coffeeshop20.R

class MenuActivity : AppCompatActivity() {
    private lateinit var presenter: clsMenuPresentador
    private lateinit var btnAtras: ImageView
    private lateinit var flCarrito: View
    private lateinit var cardBadgeCarrito: View
    private lateinit var txtBadgeCarrito: TextView
    private lateinit var cardBuscador: View
    private lateinit var etBuscar: EditText
    private lateinit var btnLimpiarMenu: ImageView
    private lateinit var rvCategorias: RecyclerView
    private lateinit var rvProductos: RecyclerView
    private lateinit var layoutVacio: LinearLayout
    private lateinit var txtVacio: TextView
    private lateinit var bottomNav: LinearLayout
    private lateinit var cardBadgeNav: View
    private lateinit var txtBadgeNav: TextView
    private lateinit var adaptadorCategorias: CategoriasAdaptador
    private lateinit var adaptadorProductos: ProductosAdaptador
    private var primeraVez = true

    private val lanzadorBusqueda =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { resultado ->
            if (resultado.resultCode == RESULT_OK) {
                val termino = resultado.data?.getStringExtra(BusquedaActivity.EXTRA_TERMINO) ?: ""
                aplicarBusqueda(termino)
            }
        }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)
        enlazarComponentes()

        val paddingNavBase = bottomNav.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            bottomNav.setPadding(
                bottomNav.paddingLeft,
                bottomNav.paddingTop,
                bottomNav.paddingRight,
                paddingNavBase + systemBars.bottom
            )
            insets
        }
        configurarListas()
        presenter = clsMenuPresentador(this)
        configurarListeners()
        presenter.iniciar()
    }
    // Al volver del detalle o del carrito se actualizan los corazones y el numerito del carrito
    override fun onResume() {
        super.onResume()
        if (primeraVez) {
            primeraVez = false
        } else {
            presenter.refrescar()
        }
    }
    private fun enlazarComponentes() {
        btnAtras = findViewById(R.id.btnAtras)
        flCarrito = findViewById(R.id.flCarrito)
        cardBadgeCarrito = findViewById(R.id.cardBadgeCarrito)
        txtBadgeCarrito = findViewById(R.id.txtBadgeCarrito)
        cardBuscador = findViewById(R.id.cardBuscador)
        etBuscar = findViewById(R.id.etBuscar)
        btnLimpiarMenu = findViewById(R.id.btnLimpiarMenu)
        rvCategorias = findViewById(R.id.rvCategorias)
        rvProductos = findViewById(R.id.rvProductos)
        layoutVacio = findViewById(R.id.layoutVacio)
        txtVacio = findViewById(R.id.txtVacio)
        bottomNav = findViewById(R.id.bottomNav)
        cardBadgeNav = findViewById(R.id.cardBadgeNav)
        txtBadgeNav = findViewById(R.id.txtBadgeNav)
    }

    private fun configurarListas() {
        // Chips de categorías (horizontal)
        rvCategorias.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        adaptadorCategorias = CategoriasAdaptador(emptyList()) { categoria ->
            presenter.seleccionarCategoria(categoria.idCategoria)
        }
        rvCategorias.adapter = adaptadorCategorias
        // Productos en cuadrícula de 2 columnas
        rvProductos.layoutManager = GridLayoutManager(this, 2)
        adaptadorProductos = ProductosAdaptador(
            emptyList(),
            alAbrir = { producto -> abrirDetalle(producto) },
            alFavorito = { producto -> presenter.alternarFavorito(producto) }
        )
        rvProductos.adapter = adaptadorProductos
    }

    private fun configurarListeners() {
        btnAtras.setOnClickListener { finish() }
        flCarrito.setOnClickListener { abrirCarrito() }
        // El buscador del menú no se escribe aquí: al tocarlo se abre la pantalla de búsqueda
        cardBuscador.setOnClickListener { abrirBusqueda() }
        etBuscar.setOnClickListener { abrirBusqueda() }
        btnLimpiarMenu.setOnClickListener { aplicarBusqueda("") }
        // Barra inferior (las demás pantallas se conectan después)
        findViewById<View>(R.id.navInicio).setOnClickListener { proximamente("Inicio") }
        findViewById<View>(R.id.navMenu).setOnClickListener { /* ya estás en Menú */ }
        findViewById<View>(R.id.navCarrito).setOnClickListener { abrirCarrito() }
        findViewById<View>(R.id.navFavoritos).setOnClickListener { proximamente("Favoritos") }
        findViewById<View>(R.id.navPerfil).setOnClickListener { proximamente("Perfil") }
    }
    //Navegacion
    private fun abrirBusqueda() {
        val intent = Intent(this, BusquedaActivity::class.java)
        intent.putExtra(BusquedaActivity.EXTRA_TERMINO, etBuscar.text.toString())
        lanzadorBusqueda.launch(intent)
    }
    private fun aplicarBusqueda(termino: String) {
        etBuscar.setText(termino)
        btnLimpiarMenu.visibility = if (termino.isEmpty()) View.GONE else View.VISIBLE
        if (termino.isEmpty()) presenter.limpiarBusqueda() else presenter.buscar(termino)
    }
    private fun abrirDetalle(producto: dataProducto) {
        val intent = Intent(this, ProductoDetalleActivity::class.java)
        intent.putExtra(ProductoDetalleActivity.EXTRA_ID_PRODUCTO, producto.idProducto)
        startActivity(intent)
    }
    private fun abrirCarrito() {
        startActivity(Intent(this, CarritoActivity::class.java))
    }
    private fun proximamente(pantalla: String) {
        Toast.makeText(this, pantalla + ": próximamente", Toast.LENGTH_SHORT).show()
    }
    fun mostrarCategorias(categorias: List<dataCategoria>) {
        adaptadorCategorias.actualizarLista(categorias)
    }
    fun marcarCategoria(categoriaId: Int) {
        adaptadorCategorias.seleccionar(categoriaId)
        rvCategorias.scrollToPosition(0)
    }
    fun mostrarProductos(productos: List<dataProducto>, hayBusqueda: Boolean) {
        adaptadorProductos.actualizarLista(productos)
        if (productos.isEmpty()) {
            txtVacio.text =
                getString(if (hayBusqueda) R.string.menu_vacio_busqueda else R.string.menu_vacio_categoria)
            rvProductos.visibility = View.GONE
            layoutVacio.visibility = View.VISIBLE
        } else {
            layoutVacio.visibility = View.GONE
            rvProductos.visibility = View.VISIBLE
        }
    }
    fun actualizarFavorito(idProducto: Int, esFavorito: Boolean) {
        adaptadorProductos.actualizarFavorito(idProducto, esFavorito)
    }
    //El numerito del carrito
    fun mostrarContadorCarrito(total: Int) {
        val texto = if (total > 99) "99+" else total.toString()
        val visibilidad = if (total > 0) View.VISIBLE else View.GONE
        txtBadgeCarrito.text = texto
        cardBadgeCarrito.visibility = visibilidad
        txtBadgeNav.text = texto
        cardBadgeNav.visibility = visibilidad
    }
    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
}