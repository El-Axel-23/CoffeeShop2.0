package com.example.coffeeshop20.Vista.YeseniaActivity

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.coffeeshop20.Modelo.YeseniaModelo.CategoriaItem
import com.example.coffeeshop20.Modelo.YeseniaModelo.ProductoItem
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioSesionModelo
import com.example.coffeeshop20.Presentador.YeseniaPresenter.InicioPresenter
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Redes.RetrofitCliente
import com.example.coffeeshop20.Redes.Imagenes
import com.example.coffeeshop20.Redes.Formato
import com.example.coffeeshop20.Vista.MadisonView.clsPantallaVista
import com.example.coffeeshop20.Vista.MadisonView.clsAccesoVista
import com.example.coffeeshop20.Vista.AxelActivity.clsPerfilActivity
import com.example.coffeeshop20.Vista.javi.MenuActivity
import com.example.coffeeshop20.Vista.javi.ProductoDetalleActivity
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class InicioActivity : AppCompatActivity(),
    View.OnClickListener {

    private lateinit var presenter: InicioPresenter

    private val idUsuarioActual: Int
        get() = clsUsuarioSesionModelo.obtenerIdUsuario()

    private var categoria = 0

    private var menu: List<ProductoItem> = emptyList()

    private var categoriasActuales: List<CategoriaItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_inicio)

        clsPantallaVista.ajustar(this)

        presenter = InicioPresenter(
            this,
            RetrofitCliente.apiService
        )

        clsAccesoVista.conectarBarra(this)

        configurarEventos()
    }

    // Configurar botones
    private fun configurarEventos() {

        val botones = intArrayOf(
            R.id.btnBuscar,
            R.id.etSearch,
            R.id.btnNotifications,
            R.id.tvAvatar,
            R.id.btnVerMenuInicio,
            R.id.btnReintentarInicio
        )

        for (id in botones) {

            findViewById<View>(id)
                .setOnClickListener(this)
        }
    }

    // Actualizar al regresar a Inicio
    override fun onResume() {

        super.onResume()

        actualizarInicio()
    }

    // Actualizar información de Inicio
    private fun actualizarInicio() {

        val usuario = clsUsuarioSesionModelo.obtenerUsuario()

        findViewById<TextView>(R.id.tvAvatar).text =
            if (usuario != null)
                obtenerIniciales(usuario.nombre_completo)
            else
                "IN"

        val estado = findViewById<TextView>(
            R.id.tvEstadoInicio
        )

        estado.text = "Cargando productos..."

        estado.visibility = View.VISIBLE

        findViewById<View>(
            R.id.btnReintentarInicio
        ).visibility = View.GONE

        presenter.cargarInicio(idUsuarioActual)

        if (idUsuarioActual > 0) {

            presenter.cargarCantidadCarrito(
                idUsuarioActual
            )

        } else {

            actualizarBadgeCarrito(0)
        }
    }

    // Obtener iniciales del usuario
    private fun obtenerIniciales(nombre: String): String {

        val nombreLimpio = nombre.trim()

        if (nombreLimpio.isEmpty()) return "IN"

        val partes = nombreLimpio.split(
            Regex("\\s+")
        )

        if (partes.size >= 2) {

            return (
                    partes.first().take(1) +
                            partes.last().take(1)
                    ).uppercase()
        }

        return nombreLimpio.take(2).uppercase()
    }

    // Eventos de botones
    override fun onClick(v: View) {

        when (v.id) {

            R.id.btnBuscar,
            R.id.etSearch -> abrirBusqueda()

            R.id.btnNotifications ->

                clsAccesoVista.abrir(
                    this,
                    NotificacionesActivity::class.java,
                    true
                )

            R.id.btnReintentarInicio ->

                actualizarInicio()

            R.id.tvAvatar ->

                clsAccesoVista.abrir(
                    this,
                    clsPerfilActivity::class.java,
                    true
                )

            R.id.btnVerMenuInicio ->

                clsAccesoVista.abrir(
                    this,
                    MenuActivity::class.java
                )
        }
    }

    // Abrir el buscador compartido desde Menú
    private fun abrirBusqueda() {

        val intent = Intent(
            this,
            MenuActivity::class.java
        )

        intent.putExtra(
            "abrir_busqueda",
            true
        )

        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP

        startActivity(intent)
    }

    // Mostrar categorías y productos
    fun mostrarDatosInicio(
        categorias: List<CategoriaItem>,
        populares: List<ProductoItem>,
        recomendados: List<ProductoItem>
    ) {

        findViewById<View>(
            R.id.tvEstadoInicio
        ).visibility = View.GONE

        findViewById<View>(
            R.id.btnReintentarInicio
        ).visibility = View.GONE

        menu = recomendados

        val grupo = findViewById<ChipGroup>(
            R.id.chipGroupCategories
        )

        if (
            categoriasActuales != categorias ||
            grupo.childCount == 0
        ) {

            categoriasActuales = categorias

            construirCategorias(categorias)
        }

        findViewById<TextView>(
            R.id.tvFeaturedTitle
        ).text = "CAFÉS DESTACADOS DE HOY (${populares.size})"

        pintarLista(
            R.id.gridFeatured,
            populares
        )

        if (categoria == 0) {

            pintarLista(
                R.id.gridMenuInicio,
                menu
            )

        } else {

            presenter.filtrarPorCategoria(
                categoria,
                idUsuarioActual
            )
        }
    }

    // Crear categorías dinámicamente
    private fun construirCategorias(
        categorias: List<CategoriaItem>
    ) {

        val grupo = findViewById<ChipGroup>(
            R.id.chipGroupCategories
        )

        grupo.setOnCheckedStateChangeListener(null)

        grupo.removeAllViews()

        grupo.setSingleSelection(true)

        grupo.setSelectionRequired(true)

        var categoriaExiste = categoria == 0

        for (item in categorias) {

            if (item.idCategoria == categoria) {

                categoriaExiste = true

                break
            }
        }

        if (!categoriaExiste) {

            categoria = 0
        }

        val estados = arrayOf(
            intArrayOf(android.R.attr.state_checked),
            intArrayOf()
        )

        // Colores iguales a las categorías de Menú
        val fondos = ColorStateList(
            estados,
            intArrayOf(
                ContextCompat.getColor(this, R.color.cafe),
                ContextCompat.getColor(this, R.color.tarjeta)
            )
        )

        val textos = ColorStateList(
            estados,
            intArrayOf(
                ContextCompat.getColor(this, R.color.white),
                ContextCompat.getColor(this, R.color.cafe)
            )
        )

        val listaCategorias =
            listOf(CategoriaItem(0, "Todos")) + categorias

        for (item in listaCategorias) {

            val chip = Chip(this)

            chip.id = View.generateViewId()

            chip.text = item.nombre

            chip.tag = item.idCategoria

            chip.isCheckable = true

            chip.isCheckedIconVisible = false

            chip.chipBackgroundColor = fondos

            chip.setTextColor(textos)

            chip.chipStrokeWidth = 0f

            chip.textSize = 14f

            chip.setEnsureMinTouchTargetSize(true)

            grupo.addView(chip)

            if (item.idCategoria == categoria) {

                grupo.check(chip.id)
            }
        }

        // Detectar categoría seleccionada
        grupo.setOnCheckedStateChangeListener(
            object : ChipGroup.OnCheckedStateChangeListener {

                override fun onCheckedChanged(
                    group: ChipGroup,
                    checkedIds: List<Int>
                ) {

                    val id = checkedIds.firstOrNull()
                        ?: return

                    categoria =
                        group.findViewById<Chip>(id).tag as Int

                    if (categoria == 0) {

                        presenter.cancelarFiltro()

                        pintarLista(
                            R.id.gridMenuInicio,
                            menu
                        )

                    } else {

                        presenter.filtrarPorCategoria(
                            categoria,
                            idUsuarioActual
                        )
                    }
                }
            }
        )
    }

    // Mostrar productos de la categoría
    fun mostrarProductosCategoria(
        productos: List<ProductoItem>
    ) {

        if (categoria != 0) {

            pintarLista(
                R.id.gridMenuInicio,
                productos
            )
        }
    }

    // Obtener columnas según el ancho de pantalla
    private fun obtenerColumnas(): Int {

        val ancho = resources.configuration.screenWidthDp

        return when {

            ancho >= 840 -> 4

            ancho >= 600 -> 3

            ancho < 360 -> 1

            else -> 2
        }
    }

    // Mostrar lista de productos
    private fun pintarLista(
        id: Int,
        productos: List<ProductoItem>
    ) {

        val lista = findViewById<LinearLayout>(id)

        lista.removeAllViews()

        if (productos.isEmpty()) {

            val texto = TextView(this)

            texto.text = "No hay productos disponibles."

            texto.textSize = 14f

            texto.setTextColor(
                ContextCompat.getColor(
                    this,
                    R.color.gris
                )
            )

            lista.addView(texto)

            return
        }

        val columnas = obtenerColumnas()

        val margen =
            (6 * resources.displayMetrics.density).toInt()

        for (i in productos.indices step columnas) {

            val fila = LinearLayout(this)

            fila.orientation = LinearLayout.HORIZONTAL

            lista.addView(
                fila,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )

            for (j in i until i + columnas) {

                val tarjeta = if (j < productos.size) {

                    layoutInflater.inflate(
                        R.layout.item_producto_inicio,
                        fila,
                        false
                    )

                } else {

                    View(this)
                }

                val parametros = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )

                parametros.setMargins(
                    margen,
                    margen,
                    margen,
                    margen
                )

                fila.addView(
                    tarjeta,
                    parametros
                )

                if (j < productos.size) {

                    pintarTarjeta(
                        tarjeta,
                        productos[j]
                    )
                }
            }
        }
    }

    // Mostrar información del producto
    private fun pintarTarjeta(
        tarjeta: View,
        producto: ProductoItem
    ) {

        tarjeta.findViewById<TextView>(
            R.id.tvNombreProducto
        ).text = producto.nombre

        tarjeta.findViewById<TextView>(
            R.id.tvDescripcionProducto
        ).text = producto.descripcion.orEmpty()

        tarjeta.findViewById<TextView>(
            R.id.tvPrecio
        ).text = Formato.precio(producto.precio)

        Imagenes.cargar(
            tarjeta.findViewById(R.id.ivProducto),
            producto.imagenUrl
        )

        val favorito = tarjeta.findViewById<ImageView>(
            R.id.ivFavorito
        )

        val esFavorito =
            idUsuarioActual > 0 && producto.esFavorito == 1

        favorito.setImageResource(
            if (esFavorito)
                R.drawable.ic_favorite_filled
            else
                R.drawable.ic_favorite_border
        )

        favorito.contentDescription =
            if (esFavorito)
                "Eliminar de favoritos"
            else
                "Agregar a favoritos"

        // Agregar o eliminar favorito
        favorito.setOnClickListener(
            object : View.OnClickListener {

                override fun onClick(v: View) {

                    if (
                        clsAccesoVista.requerirSesion(
                            this@InicioActivity
                        )
                    ) {

                        presenter.alternarFavorito(
                            producto.idProducto,
                            idUsuarioActual
                        )
                    }
                }
            }
        )

        // Agregar al carrito
        tarjeta.findViewById<View>(
            R.id.btnAgregar
        ).setOnClickListener(
            object : View.OnClickListener {

                override fun onClick(v: View) {

                    if (
                        clsAccesoVista.requerirSesion(
                            this@InicioActivity
                        )
                    ) {

                        abrirDetalle(producto.idProducto)
                    }
                }
            }
        )

        // Abrir detalle del producto
        tarjeta.setOnClickListener(
            object : View.OnClickListener {

                override fun onClick(v: View) {

                    abrirDetalle(producto.idProducto)
                }
            }
        )
    }

    // Abrir detalle
    private fun abrirDetalle(id: Int) {

        val intent = Intent(
            this,
            ProductoDetalleActivity::class.java
        )

        intent.putExtra(
            ProductoDetalleActivity.EXTRA_ID_PRODUCTO,
            id
        )

        startActivity(intent)
    }

    // Actualizar contador del carrito
    fun actualizarBadgeCarrito(totalItems: Int) {

        val badge = findViewById<TextView>(
            R.id.tvBadgeCarrito
        )

        badge.text =
            if (totalItems > 99)
                "99+"
            else
                totalItems.toString()

        badge.visibility =
            if (totalItems > 0)
                View.VISIBLE
            else
                View.GONE
    }

    // Mostrar error al cargar Inicio
    fun mostrarErrorInicio(mensaje: String) {

        val estado = findViewById<TextView>(
            R.id.tvEstadoInicio
        )

        estado.text = mensaje

        estado.visibility = View.VISIBLE

        findViewById<View>(
            R.id.btnReintentarInicio
        ).visibility = View.VISIBLE
    }

    // Mostrar mensajes
    fun mostrarMensaje(mensaje: String) {

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_SHORT
        ).show()
    }

    // Cancelar peticiones pendientes
    override fun onDestroy() {

        if (::presenter.isInitialized) {

            presenter.cancelar()
        }

        super.onDestroy()
    }
}