package com.example.coffeeshop20.Vista.javi

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import com.example.coffeeshop20.Modelo.javi.dataOpcion
import com.example.coffeeshop20.Modelo.javi.dataProductoDetalle
import com.example.coffeeshop20.Presentador.javi.clsDetallePresentador
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Redes.Formato
import com.example.coffeeshop20.Redes.RetrofitCliente
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class ProductoDetalleActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID_PRODUCTO = "id_producto"
    }

    private lateinit var presenter: clsDetallePresentador

    private lateinit var tvTituloProducto: TextView
    private lateinit var imgProducto: ImageView
    private lateinit var btnFavorito: ImageButton
    private lateinit var tvNombreProducto: TextView
    private lateinit var tvPrecioProducto: TextView
    private lateinit var tvDescripcionProducto: TextView
    private lateinit var contenedorPersonalizacion: View
    private lateinit var contenedorOpciones: LinearLayout
    private lateinit var contenedorBoton: View

    // Un grupo de chips por cada tipo de opción (Tamaño, Leche, Extra, Preparación)
    private val gruposOpciones = mutableListOf<ChipGroup>()
    private var armandoOpciones = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_producto_detalle)

        tvTituloProducto = findViewById(R.id.tvTituloProducto)
        imgProducto = findViewById(R.id.imgProducto)
        btnFavorito = findViewById(R.id.btnFavorito)
        tvNombreProducto = findViewById(R.id.tvNombreProducto)
        tvPrecioProducto = findViewById(R.id.tvPrecioProducto)
        tvDescripcionProducto = findViewById(R.id.tvDescripcionProducto)
        contenedorPersonalizacion = findViewById(R.id.contenedorPersonalizacion)
        contenedorOpciones = findViewById(R.id.contenedorOpciones)
        contenedorBoton = findViewById(R.id.contenedorBoton)

        // Respeta la barra de estado (arriba) y la de navegación (abajo, la lleva el botón)
        val paddingBotonBase = contenedorBoton.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            contenedorBoton.setPadding(
                contenedorBoton.paddingLeft,
                contenedorBoton.paddingTop,
                contenedorBoton.paddingRight,
                paddingBotonBase + systemBars.bottom
            )
            insets
        }

        presenter = clsDetallePresentador(this)

        findViewById<ImageButton>(R.id.btnRegresar).setOnClickListener { finish() }
        btnFavorito.setOnClickListener { presenter.alternarFavorito() }
        findViewById<View>(R.id.btnAgregarCarrito).setOnClickListener {
            presenter.agregarAlCarrito(opcionesSeleccionadas())
        }

        val idProducto = intent.getIntExtra(EXTRA_ID_PRODUCTO, 0)
        presenter.cargarProducto(idProducto)
    }

    // ---------- Métodos que llama el presentador ----------
    fun mostrarProducto(producto: dataProductoDetalle) {
        tvTituloProducto.text = getString(R.string.detalle_titulo, producto.nombre)
        tvNombreProducto.text = producto.nombre
        tvPrecioProducto.text = Formato.precio(producto.precio)
        tvDescripcionProducto.text = producto.descripcion ?: ""
        mostrarFavorito(producto.esFavorito)

        Glide.with(this)
            .load(RetrofitCliente.BASE_URL + producto.imagenUrl)
            .centerCrop()
            .placeholder(R.drawable.placeholder_producto)
            .error(R.drawable.placeholder_producto)
            .into(imgProducto)

        construirOpciones(producto.opciones)
    }

    fun mostrarPrecio(precio: Double) {
        tvPrecioProducto.text = Formato.precio(precio)
    }

    fun mostrarFavorito(esFavorito: Boolean) {
        btnFavorito.setImageResource(if (esFavorito) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_border)
    }

    fun productoAgregado(nombre: String) {
        Toast.makeText(this, getString(R.string.detalle_agregado, nombre), Toast.LENGTH_SHORT).show()
        finish() // regresa al menú, donde el numerito del carrito se actualiza solo
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }

    // ---------- Personalización ----------
    // Cada producto trae sus propias opciones: las bebidas Tamaño, Leche y Extra; la panadería, Preparación;
    // los postres, desayunos, snacks y combos no traen (y la sección se oculta)
    private fun construirOpciones(opciones: List<dataOpcion>) {
        contenedorOpciones.removeAllViews()
        gruposOpciones.clear()

        if (opciones.isEmpty()) {
            contenedorPersonalizacion.visibility = View.GONE
            return
        }
        contenedorPersonalizacion.visibility = View.VISIBLE

        armandoOpciones = true // mientras se arma no se recalcula el precio por cada chip
        val inflater = LayoutInflater.from(this)
        val secciones = listOf(
            "tamano" to R.string.detalle_seccion_tamano,
            "leche" to R.string.detalle_seccion_leche,
            "extra" to R.string.detalle_seccion_extra,
            "preparacion" to R.string.detalle_seccion_preparacion
        )

        for ((tipo, titulo) in secciones) {
            val delTipo = opciones.filter { it.tipo == tipo }
            if (delTipo.isEmpty()) continue

            val seccion = inflater.inflate(R.layout.item_seccion_opciones, contenedorOpciones, false)
            seccion.findViewById<TextView>(R.id.txtTituloSeccion).setText(titulo)
            val grupo = seccion.findViewById<ChipGroup>(R.id.grupoOpciones)

            // Tamaño, Leche y Preparación: se elige una. Extra: se pueden elegir varios
            val esUnica = tipo != "extra"
            grupo.isSingleSelection = esUnica
            grupo.isSelectionRequired = esUnica

            for ((indice, opcion) in delTipo.withIndex()) {
                val chip = inflater.inflate(R.layout.item_chip_opcion, grupo, false) as Chip
                chip.id = View.generateViewId()
                chip.text = opcion.nombre
                chip.tag = opcion
                grupo.addView(chip)
                if (esUnica && indice == 0) chip.isChecked = true // la primera viene elegida (Chico, Entera, Caliente)
                chip.setOnCheckedChangeListener { _, _ ->
                    if (!armandoOpciones) presenter.cambioSeleccion(opcionesSeleccionadas())
                }
            }

            contenedorOpciones.addView(seccion)
            gruposOpciones.add(grupo)
        }
        armandoOpciones = false

        presenter.cambioSeleccion(opcionesSeleccionadas())
    }

    // Ids de las opciones que tiene marcadas el usuario
    private fun opcionesSeleccionadas(): List<Int> {
        val ids = mutableListOf<Int>()
        for (grupo in gruposOpciones) {
            for (i in 0 until grupo.childCount) {
                val chip = grupo.getChildAt(i) as Chip
                if (chip.isChecked) {
                    ids.add((chip.tag as dataOpcion).idOpcion)
                }
            }
        }
        return ids
    }
}