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
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.Adaptador.javi.CategoriasAdaptador
import com.example.coffeeshop20.Adaptador.javi.ProductosAdaptador
import com.example.coffeeshop20.Modelo.javi.dataCategoria
import com.example.coffeeshop20.Modelo.javi.dataProducto
import com.example.coffeeshop20.Presentador.javi.clsMenuPresentador
import com.example.coffeeshop20.Vista.MadisonView.clsAccesoVista
import com.example.coffeeshop20.Vista.MadisonView.clsPantallaVista
import com.example.coffeeshop20.R

class MenuActivity : AppCompatActivity(),
    View.OnClickListener {

    private lateinit var presenter: clsMenuPresentador

    private lateinit var etBuscar: EditText
    private lateinit var btnLimpiarMenu: ImageView

    private lateinit var cardBadgeCarrito: View
    private lateinit var txtBadgeCarrito: TextView
    private lateinit var tvBadgeCarrito: TextView

    private lateinit var rvCategorias: RecyclerView
    private lateinit var rvProductos: RecyclerView

    private lateinit var layoutVacio: LinearLayout
    private lateinit var txtVacio: TextView

    private lateinit var adaptadorCategorias: CategoriasAdaptador
    private lateinit var adaptadorProductos: ProductosAdaptador

    private var primeraVez = true

    // Recibir resultado de la búsqueda
    private val lanzadorBusqueda = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
        object : ActivityResultCallback<ActivityResult> {

            override fun onActivityResult(resultado: ActivityResult) {

                if (resultado.resultCode == RESULT_OK) {

                    val termino = resultado.data
                        ?.getStringExtra(BusquedaActivity.EXTRA_TERMINO)
                        .orEmpty()

                    aplicarBusqueda(termino)
                }
            }
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_menu)

        clsPantallaVista.ajustar(this)

        enlazarComponentes()

        presenter = clsMenuPresentador(this)

        configurarListas()

        configurarListeners()

        presenter.iniciar()

        procesarIntent(intent)
    }

    // Actualizar productos al regresar
    override fun onResume() {

        super.onResume()

        if (primeraVez) {

            primeraVez = false

        } else {

            presenter.refrescar()
        }
    }

    override fun onNewIntent(intent: Intent) {

        super.onNewIntent(intent)

        setIntent(intent)

        procesarIntent(intent)
    }

    // Procesar búsqueda desde otra pantalla
    private fun procesarIntent(intent: Intent) {

        if (intent.hasExtra(BusquedaActivity.EXTRA_TERMINO)) {

            aplicarBusqueda(
                intent.getStringExtra(
                    BusquedaActivity.EXTRA_TERMINO
                ).orEmpty()
            )

        } else if (
            intent.getBooleanExtra("abrir_busqueda", false)
        ) {

            abrirBusqueda()
        }

        intent.removeExtra("abrir_busqueda")

        intent.removeExtra(
            BusquedaActivity.EXTRA_TERMINO
        )
    }

    // Inicializar componentes
    private fun enlazarComponentes() {

        etBuscar = findViewById(R.id.etBuscar)

        btnLimpiarMenu = findViewById(R.id.btnLimpiarMenu)

        cardBadgeCarrito = findViewById(R.id.cardBadgeCarrito)

        txtBadgeCarrito = findViewById(R.id.txtBadgeCarrito)

        tvBadgeCarrito = findViewById(R.id.tvBadgeCarrito)

        rvCategorias = findViewById(R.id.rvCategorias)

        rvProductos = findViewById(R.id.rvProductos)

        layoutVacio = findViewById(R.id.layoutVacio)

        txtVacio = findViewById(R.id.txtVacio)
    }

    // Configurar categorías y productos
    private fun configurarListas() {

        rvCategorias.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.HORIZONTAL,
            false
        )

        adaptadorCategorias = CategoriasAdaptador(
            emptyList(),

            fun(categoria: dataCategoria) {

                presenter.seleccionarCategoria(
                    categoria.idCategoria
                )
            }
        )

        rvCategorias.adapter = adaptadorCategorias

        // Ajustar columnas según la pantalla
        val ancho = resources.configuration.screenWidthDp

        val columnas = when {

            ancho >= 840 -> 4
            ancho >= 600 -> 3
            ancho < 360 -> 1
            else -> 2
        }

        rvProductos.layoutManager = GridLayoutManager(
            this,
            columnas
        )

        adaptadorProductos = ProductosAdaptador(
            emptyList(),

            alAbrir = fun(producto: dataProducto) {

                abrirDetalle(producto)
            },

            alFavorito = fun(producto: dataProducto) {

                if (
                    clsAccesoVista.requerirSesion(
                        this@MenuActivity
                    )
                ) {

                    presenter.alternarFavorito(producto)
                }
            },

            alAgregar = fun(producto: dataProducto) {

                if (
                    clsAccesoVista.requerirSesion(
                        this@MenuActivity
                    )
                ) {

                    abrirDetalle(producto)
                }
            }
        )

        rvProductos.adapter = adaptadorProductos
    }

    // Configurar botones
    private fun configurarListeners() {

        clsAccesoVista.conectarBarra(this)

        val botones = intArrayOf(
            R.id.btnAtras,
            R.id.flCarrito,
            R.id.cardBuscador,
            R.id.etBuscar,
            R.id.btnLimpiarMenu
        )

        for (id in botones) {

            findViewById<View>(id)
                .setOnClickListener(this)
        }
    }

    // Eventos de botones
    override fun onClick(v: View) {

        when (v.id) {

            R.id.btnAtras -> finish()

            R.id.flCarrito -> abrirCarrito()

            R.id.cardBuscador,
            R.id.etBuscar -> abrirBusqueda()

            R.id.btnLimpiarMenu -> aplicarBusqueda("")
        }
    }

    // Abrir pantalla de búsqueda
    private fun abrirBusqueda() {

        val intent = Intent(
            this,
            BusquedaActivity::class.java
        )

        intent.putExtra(
            BusquedaActivity.EXTRA_TERMINO,
            etBuscar.text.toString()
        )

        lanzadorBusqueda.launch(intent)
    }

    // Aplicar filtro de búsqueda
    private fun aplicarBusqueda(termino: String) {

        val texto = termino.trim().take(60)

        etBuscar.setText(texto)

        btnLimpiarMenu.visibility =
            if (texto.isEmpty())
                View.GONE
            else
                View.VISIBLE

        if (texto.isEmpty()) {

            presenter.limpiarBusqueda()

        } else {

            presenter.buscar(texto)
        }
    }

    // Abrir detalle del producto
    private fun abrirDetalle(producto: dataProducto) {

        val intent = Intent(
            this,
            ProductoDetalleActivity::class.java
        )

        intent.putExtra(
            ProductoDetalleActivity.EXTRA_ID_PRODUCTO,
            producto.idProducto
        )

        startActivity(intent)
    }

    // Abrir carrito
    private fun abrirCarrito() {

        clsAccesoVista.abrir(
            this,
            CarritoActivity::class.java,
            true
        )
    }

    // Mostrar categorías
    fun mostrarCategorias(
        categorias: List<dataCategoria>
    ) {

        adaptadorCategorias.actualizarLista(categorias)
    }

    // Marcar categoría seleccionada
    fun marcarCategoria(categoriaId: Int) {

        adaptadorCategorias.seleccionar(categoriaId)

        rvCategorias.scrollToPosition(0)
    }

    // Mostrar productos
    fun mostrarProductos(
        productos: List<dataProducto>,
        hayBusqueda: Boolean
    ) {

        adaptadorProductos.actualizarLista(productos)

        if (productos.isEmpty()) {

            txtVacio.text = getString(

                if (hayBusqueda)
                    R.string.menu_vacio_busqueda
                else
                    R.string.menu_vacio_categoria
            )

            rvProductos.visibility = View.GONE

            layoutVacio.visibility = View.VISIBLE

        } else {

            layoutVacio.visibility = View.GONE

            rvProductos.visibility = View.VISIBLE
        }
    }

    // Actualizar favorito
    fun actualizarFavorito(
        idProducto: Int,
        esFavorito: Boolean
    ) {

        adaptadorProductos.actualizarFavorito(
            idProducto,
            esFavorito
        )
    }

    // Actualizar contador del carrito
    fun mostrarContadorCarrito(total: Int) {

        val texto =
            if (total > 99)
                "99+"
            else
                total.toString()

        val visibilidad =
            if (total > 0)
                View.VISIBLE
            else
                View.GONE

        txtBadgeCarrito.text = texto

        cardBadgeCarrito.visibility = visibilidad

        tvBadgeCarrito.text = texto

        tvBadgeCarrito.visibility = visibilidad
    }

    // Mostrar errores
    fun mostrarError(mensaje: String) {

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()
    }

    // Cancelar peticiones pendientes
    override fun onDestroy() {

        if (::presenter.isInitialized) {

            presenter.cancelarPeticiones()
        }

        super.onDestroy()
    }
}