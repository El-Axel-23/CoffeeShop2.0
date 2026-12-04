package com.example.coffeeshop20.Vista.javi

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.CompoundButton
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.OnApplyWindowInsetsListener
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Modelo.javi.dataOpcion
import com.example.coffeeshop20.Modelo.javi.dataProductoDetalle
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioSesionModelo
import com.example.coffeeshop20.Presentador.javi.clsDetallePresentador
import com.example.coffeeshop20.Redes.Formato
import com.example.coffeeshop20.Redes.Imagenes
import com.example.coffeeshop20.Vista.MadisonView.clsAccesoVista
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class ProductoDetalleActivity : AppCompatActivity(),
    View.OnClickListener {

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

    private lateinit var btnAgregarCarrito: View
    private lateinit var btnDisminuirCantidad: View
    private lateinit var btnAumentarCantidad: View

    private lateinit var tvCantidadProducto: TextView
    private lateinit var tvTotalProducto: TextView

    private val gruposOpciones = mutableListOf<ChipGroup>()

    private var armandoOpciones = false
    private var usuarioCargado = 0

    private var cantidad = 1
    private var precioUnitario = 0.0
    private var productoCargado = false
    private var agregando = false

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_producto_detalle)

        inicializarComponentes()

        ajustarPantalla()

        presenter = clsDetallePresentador(this)

        configurarEventos()

        actualizarCantidad()

        val idProducto = intent.getIntExtra(
            EXTRA_ID_PRODUCTO,
            0
        )

        if (idProducto <= 0) {

            finish()

            return
        }

        usuarioCargado =
            clsUsuarioSesionModelo.obtenerIdUsuario()

        presenter.cargarProducto(idProducto)
    }

    // Inicializar componentes
    private fun inicializarComponentes() {

        tvTituloProducto = findViewById(R.id.tvTituloProducto)

        imgProducto = findViewById(R.id.imgProducto)

        btnFavorito = findViewById(R.id.btnFavorito)

        tvNombreProducto = findViewById(R.id.tvNombreProducto)

        tvPrecioProducto = findViewById(R.id.tvPrecioProducto)

        tvDescripcionProducto =
            findViewById(R.id.tvDescripcionProducto)

        contenedorPersonalizacion =
            findViewById(R.id.contenedorPersonalizacion)

        contenedorOpciones =
            findViewById(R.id.contenedorOpciones)

        contenedorBoton =
            findViewById(R.id.contenedorBoton)

        btnAgregarCarrito =
            findViewById(R.id.btnAgregarCarrito)

        btnDisminuirCantidad =
            findViewById(R.id.btnDisminuirCantidad)

        btnAumentarCantidad =
            findViewById(R.id.btnAumentarCantidad)

        tvCantidadProducto =
            findViewById(R.id.tvCantidadProducto)

        tvTotalProducto =
            findViewById(R.id.tvTotalProducto)
    }

    // Ajustar pantalla a las barras del dispositivo
    private fun ajustarPantalla() {

        val paddingBotonBase =
            contenedorBoton.paddingBottom

        val principal = findViewById<View>(R.id.main)

        ViewCompat.setOnApplyWindowInsetsListener(
            principal,

            object : OnApplyWindowInsetsListener {

                override fun onApplyWindowInsets(
                    v: View,
                    insets: WindowInsetsCompat
                ): WindowInsetsCompat {

                    val barras = insets.getInsets(
                        WindowInsetsCompat.Type.systemBars()
                    )

                    v.setPadding(
                        barras.left,
                        barras.top,
                        barras.right,
                        0
                    )

                    contenedorBoton.setPadding(
                        contenedorBoton.paddingLeft,
                        contenedorBoton.paddingTop,
                        contenedorBoton.paddingRight,
                        paddingBotonBase + barras.bottom
                    )

                    return insets
                }
            }
        )

        ViewCompat.requestApplyInsets(principal)
    }

    // Configurar eventos de los botones
    private fun configurarEventos() {

        val botones = intArrayOf(
            R.id.btnRegresar,
            R.id.btnFavorito,
            R.id.btnAgregarCarrito,
            R.id.btnDisminuirCantidad,
            R.id.btnAumentarCantidad
        )

        for (id in botones) {

            findViewById<View>(id)
                .setOnClickListener(this)
        }
    }

    // Eventos de los botones
    override fun onClick(v: View) {

        if (agregando) return

        when (v.id) {

            R.id.btnRegresar -> finish()

            R.id.btnFavorito -> alternarFavorito()

            R.id.btnAgregarCarrito -> agregarAlCarrito()

            R.id.btnDisminuirCantidad -> {

                if (productoCargado && cantidad > 1) {

                    cantidad--

                    actualizarCantidad()
                }
            }

            R.id.btnAumentarCantidad -> {

                if (productoCargado && cantidad < 99) {

                    cantidad++

                    actualizarCantidad()
                }
            }
        }
    }

    // Actualizar información al cambiar de usuario
    override fun onResume() {

        super.onResume()

        val usuario =
            clsUsuarioSesionModelo.obtenerIdUsuario()

        if (usuario != usuarioCargado &&
            ::presenter.isInitialized
        ) {

            usuarioCargado = usuario

            productoCargado = false

            actualizarCantidad()

            presenter.cargarProducto(
                intent.getIntExtra(EXTRA_ID_PRODUCTO, 0)
            )
        }
    }

    // Agregar o eliminar favorito
    private fun alternarFavorito() {

        if (!productoCargado) return

        if (clsAccesoVista.requerirSesion(this)) {

            presenter.alternarFavorito()
        }
    }

    // Agregar producto al carrito
    private fun agregarAlCarrito() {

        if (!productoCargado || agregando) return

        if (clsAccesoVista.requerirSesion(this)) {

            presenter.agregarAlCarrito(
                opcionesSeleccionadas(),
                cantidad
            )
        }
    }

    // Actualizar cantidad e importe
    private fun actualizarCantidad() {

        tvCantidadProducto.text = cantidad.toString()

        tvTotalProducto.text = Formato.precio(
            precioUnitario * cantidad
        )

        btnDisminuirCantidad.isEnabled =
            productoCargado && !agregando && cantidad > 1

        btnAumentarCantidad.isEnabled =
            productoCargado && !agregando && cantidad < 99

        btnAgregarCarrito.isEnabled =
            productoCargado && !agregando

        btnFavorito.isEnabled =
            productoCargado && !agregando
    }

    // Mostrar información del producto
    fun mostrarProducto(producto: dataProductoDetalle) {

        tvTituloProducto.text = getString(
            R.string.detalle_titulo,
            producto.nombre
        )

        tvNombreProducto.text = producto.nombre

        tvDescripcionProducto.text =
            producto.descripcion.orEmpty()

        mostrarPrecio(producto.precio)

        mostrarFavorito(producto.esFavorito)

        Imagenes.cargar(
            imgProducto,
            producto.imagenUrl
        )

        construirOpciones(producto.opciones)

        productoCargado = true

        actualizarCantidad()
    }

    // Mostrar precio con las personalizaciones
    fun mostrarPrecio(precio: Double) {

        precioUnitario = precio

        tvPrecioProducto.text = Formato.precio(precio)

        actualizarCantidad()
    }

    // Mostrar estado de favorito
    fun mostrarFavorito(esFavorito: Boolean) {

        btnFavorito.setImageResource(
            if (esFavorito)
                R.drawable.ic_favorite_filled
            else
                R.drawable.ic_favorite_border
        )
    }

    // Controlar componentes durante la petición
    fun mostrarAgregando(estado: Boolean) {

        if (isFinishing || isDestroyed) return

        agregando = estado

        actualizarCantidad()

        findViewById<View>(
            R.id.btnRegresar
        ).isEnabled = !estado

        // Bloquear las personalizaciones durante el envío
        for (grupo in gruposOpciones) {

            for (i in 0 until grupo.childCount) {

                grupo.getChildAt(i).isEnabled = !estado
            }
        }
    }

    // Confirmar producto agregado
    fun productoAgregado(nombre: String) {

        Toast.makeText(
            this,
            getString(R.string.detalle_agregado, nombre),
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }

    // Mostrar mensajes de error
    fun mostrarError(mensaje: String) {

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()
    }

    // Construir personalizaciones del producto
    private fun construirOpciones(
        opciones: List<dataOpcion>
    ) {

        contenedorOpciones.removeAllViews()

        gruposOpciones.clear()

        if (opciones.isEmpty()) {

            contenedorPersonalizacion.visibility =
                View.GONE

            return
        }

        contenedorPersonalizacion.visibility =
            View.VISIBLE

        armandoOpciones = true

        val inflater = LayoutInflater.from(this)

        val secciones = listOf(
            "tamano" to R.string.detalle_seccion_tamano,
            "leche" to R.string.detalle_seccion_leche,
            "extra" to R.string.detalle_seccion_extra,
            "preparacion" to R.string.detalle_seccion_preparacion
        )

        for ((tipo, titulo) in secciones) {

            val opcionesTipo = mutableListOf<dataOpcion>()

            // Obtener opciones correspondientes al tipo
            for (opcion in opciones) {

                if (opcion.tipo == tipo) {

                    opcionesTipo.add(opcion)
                }
            }

            if (opcionesTipo.isEmpty()) continue

            val seccion = inflater.inflate(
                R.layout.item_seccion_opciones,
                contenedorOpciones,
                false
            )

            seccion.findViewById<TextView>(
                R.id.txtTituloSeccion
            ).setText(titulo)

            val grupo = seccion.findViewById<ChipGroup>(
                R.id.grupoOpciones
            )

            // Permitir una opción por tipo, excepto extras
            val esUnica = tipo != "extra"

            grupo.isSingleSelection = esUnica

            grupo.isSelectionRequired = esUnica

            for ((indice, opcion) in opcionesTipo.withIndex()) {

                val chip = inflater.inflate(
                    R.layout.item_chip_opcion,
                    grupo,
                    false
                ) as Chip

                chip.id = View.generateViewId()

                chip.text = opcion.nombre

                chip.tag = opcion

                grupo.addView(chip)

                // Seleccionar la primera opción por defecto
                if (esUnica && indice == 0) {

                    chip.isChecked = true
                }

                // Actualizar precio al cambiar una opción
                chip.setOnCheckedChangeListener(

                    object : CompoundButton.OnCheckedChangeListener {

                        override fun onCheckedChanged(
                            buttonView: CompoundButton,
                            isChecked: Boolean
                        ) {

                            if (!armandoOpciones && !agregando) {

                                presenter.cambioSeleccion(
                                    opcionesSeleccionadas()
                                )
                            }
                        }
                    }
                )
            }

            contenedorOpciones.addView(seccion)

            gruposOpciones.add(grupo)
        }

        armandoOpciones = false

        presenter.cambioSeleccion(
            opcionesSeleccionadas()
        )
    }

    // Obtener identificadores de opciones seleccionadas
    private fun opcionesSeleccionadas(): List<Int> {

        val ids = mutableListOf<Int>()

        for (grupo in gruposOpciones) {

            for (i in 0 until grupo.childCount) {

                val chip = grupo.getChildAt(i) as Chip

                if (chip.isChecked) {

                    val opcion = chip.tag as dataOpcion

                    ids.add(opcion.idOpcion)
                }
            }
        }

        return ids
    }

    // Cancelar peticiones al cerrar la pantalla
    override fun onDestroy() {

        if (::presenter.isInitialized) {

            presenter.cancelarPeticiones()
        }

        super.onDestroy()
    }
}