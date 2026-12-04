package com.example.coffeeshop20.Vista.javi

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.Adaptador.javi.ProductosAdaptador
import com.example.coffeeshop20.Modelo.javi.dataProducto
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioSesionModelo
import com.example.coffeeshop20.Presentador.javi.clsBusquedaPresentador
import com.example.coffeeshop20.Vista.MadisonView.clsAccesoVista
import com.example.coffeeshop20.Vista.MadisonView.clsPantallaVista
import com.example.coffeeshop20.R
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup

class BusquedaActivity : AppCompatActivity(),
    View.OnClickListener,
    TextWatcher,
    TextView.OnEditorActionListener {

    companion object {

        const val EXTRA_TERMINO = "termino"
    }

    private lateinit var presenter: clsBusquedaPresentador
    private lateinit var adaptador: ProductosAdaptador

    private lateinit var etBuscarProducto: EditText
    private lateinit var btnLimpiarBusqueda: ImageButton

    private lateinit var contenedorRecientes: LinearLayout
    private lateinit var chipGroupPopulares: ChipGroup

    private lateinit var layoutSugerencias: View
    private lateinit var layoutRecientes: View
    private lateinit var layoutResultados: View
    private lateinit var layoutSinResultados: View

    private lateinit var txtSinRecientes: TextView
    private lateinit var txtSinPopulares: TextView
    private lateinit var txtCantidadResultados: TextView
    private lateinit var txtSinResultados: TextView
    private lateinit var txtErrorBusqueda: TextView

    private lateinit var progresoBusqueda: View
    private lateinit var rvResultadosBusqueda: RecyclerView

    private var primeraVez = true

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_busqueda)

        clsPantallaVista.ajustar(this)

        inicializarComponentes()

        presenter = clsBusquedaPresentador(this)

        configurarRecyclerView()

        // Recuperar búsqueda anterior
        val terminoActual = intent.getStringExtra(
            EXTRA_TERMINO
        ).orEmpty().take(60)

        etBuscarProducto.setText(terminoActual)

        etBuscarProducto.setSelection(
            etBuscarProducto.text.length
        )

        configurarEventos()

        actualizarBotonLimpiar()

        window.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE or
                    WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )

        etBuscarProducto.requestFocus()

        presenter.buscar(terminoActual)
    }

    // Inicializar componentes
    private fun inicializarComponentes() {

        etBuscarProducto =
            findViewById(R.id.etBuscarProducto)

        btnLimpiarBusqueda =
            findViewById(R.id.btnLimpiarBusqueda)

        contenedorRecientes =
            findViewById(R.id.contenedorRecientes)

        chipGroupPopulares =
            findViewById(R.id.chipGroupPopulares)

        layoutSugerencias =
            findViewById(R.id.layoutSugerencias)

        layoutRecientes =
            findViewById(R.id.layoutRecientes)

        layoutResultados =
            findViewById(R.id.layoutResultados)

        layoutSinResultados =
            findViewById(R.id.layoutSinResultados)

        txtSinRecientes =
            findViewById(R.id.txtSinRecientes)

        txtSinPopulares =
            findViewById(R.id.txtSinPopulares)

        txtCantidadResultados =
            findViewById(R.id.txtCantidadResultados)

        txtSinResultados =
            findViewById(R.id.txtSinResultados)

        txtErrorBusqueda =
            findViewById(R.id.txtErrorBusqueda)

        progresoBusqueda =
            findViewById(R.id.progresoBusqueda)

        rvResultadosBusqueda =
            findViewById(R.id.rvResultadosBusqueda)
    }

    // Configurar lista de productos
    private fun configurarRecyclerView() {

        val ancho = resources.configuration.screenWidthDp

        val columnas = when {

            ancho >= 840 -> 4
            ancho >= 600 -> 3
            ancho < 360 -> 1
            else -> 2
        }

        rvResultadosBusqueda.layoutManager =
            GridLayoutManager(this, columnas)

        adaptador = ProductosAdaptador(
            emptyList(),

            alAbrir = fun(producto: dataProducto) {

                presenter.confirmarProducto(producto)
            },

            alFavorito = fun(producto: dataProducto) {

                if (
                    clsAccesoVista.requerirSesion(
                        this@BusquedaActivity
                    )
                ) {

                    presenter.alternarFavorito(producto)
                }
            },

            alAgregar = fun(producto: dataProducto) {

                if (
                    clsAccesoVista.requerirSesion(
                        this@BusquedaActivity
                    )
                ) {

                    presenter.confirmarProducto(producto)
                }
            }
        )

        rvResultadosBusqueda.adapter = adaptador
    }

    // Configurar eventos
    private fun configurarEventos() {

        val botones = intArrayOf(
            R.id.btnRegresar,
            R.id.btnLimpiarBusqueda,
            R.id.btnVerMenuBusqueda,
            R.id.txtErrorBusqueda
        )

        for (id in botones) {

            findViewById<View>(id)
                .setOnClickListener(this)
        }

        etBuscarProducto.addTextChangedListener(this)

        etBuscarProducto.setOnEditorActionListener(this)
    }

    // Eventos de botones
    override fun onClick(v: View) {

        when (v.id) {

            R.id.btnRegresar -> finish()

            R.id.btnLimpiarBusqueda -> {

                etBuscarProducto.text.clear()

                etBuscarProducto.requestFocus()
            }

            R.id.btnVerMenuBusqueda -> {

                presenter.confirmarBusqueda("")
            }

            R.id.txtErrorBusqueda -> {

                presenter.reintentar()
            }
        }
    }

    // Antes de cambiar el texto
    override fun beforeTextChanged(
        s: CharSequence?,
        start: Int,
        count: Int,
        after: Int
    ) {
    }

    // Detectar cambios en el buscador
    override fun onTextChanged(
        s: CharSequence?,
        start: Int,
        before: Int,
        count: Int
    ) {

        actualizarBotonLimpiar()

        presenter.buscar(
            s?.toString().orEmpty()
        )
    }

    // Después de cambiar el texto
    override fun afterTextChanged(s: Editable?) {
    }

    // Confirmar búsqueda desde el teclado
    override fun onEditorAction(
        v: TextView,
        actionId: Int,
        event: KeyEvent?
    ): Boolean {

        if (
            actionId == EditorInfo.IME_ACTION_SEARCH ||
            actionId == EditorInfo.IME_ACTION_DONE
        ) {

            presenter.confirmarBusqueda(
                etBuscarProducto.text.toString()
            )

            return true
        }

        return false
    }

    // Mostrar botón de limpiar
    private fun actualizarBotonLimpiar() {

        btnLimpiarBusqueda.visibility =
            if (etBuscarProducto.text.isEmpty())
                View.GONE
            else
                View.VISIBLE
    }

    // Mostrar únicamente el estado correspondiente
    private fun mostrarEstado(estado: View) {

        val componentes = arrayOf(
            layoutSugerencias,
            layoutResultados,
            layoutSinResultados,
            progresoBusqueda,
            txtErrorBusqueda
        )

        for (componente in componentes) {

            componente.visibility =
                if (componente == estado)
                    View.VISIBLE
                else
                    View.GONE
        }
    }

    // Mostrar historial y populares
    fun mostrarSugerencias() {

        mostrarEstado(layoutSugerencias)

        layoutRecientes.visibility =
            if (clsUsuarioSesionModelo.sesionActiva())
                View.VISIBLE
            else
                View.GONE

        adaptador.actualizarLista(emptyList())
    }

    // Mostrar búsquedas de la base de datos
    fun mostrarBusquedas(
        recientes: List<String>,
        populares: List<String>
    ) {

        val inflater = LayoutInflater.from(this)

        contenedorRecientes.removeAllViews()

        chipGroupPopulares.removeAllViews()

        layoutRecientes.visibility =
            if (clsUsuarioSesionModelo.sesionActiva())
                View.VISIBLE
            else
                View.GONE

        txtSinRecientes.visibility =
            if (recientes.isEmpty())
                View.VISIBLE
            else
                View.GONE

        txtSinPopulares.visibility =
            if (populares.isEmpty())
                View.VISIBLE
            else
                View.GONE

        // Mostrar búsquedas recientes
        for (termino in recientes) {

            val fila = inflater.inflate(
                R.layout.item_busqueda_reciente,
                contenedorRecientes,
                false
            )

            fila.findViewById<TextView>(
                R.id.txtTermino
            ).text = termino

            fila.setOnClickListener(
                object : View.OnClickListener {

                    override fun onClick(v: View) {

                        presenter.confirmarBusqueda(termino)
                    }
                }
            )

            contenedorRecientes.addView(fila)
        }

        // Mostrar búsquedas populares
        for (termino in populares) {

            val chip = inflater.inflate(
                R.layout.item_chip_popular,
                chipGroupPopulares,
                false
            ) as Chip

            chip.text = termino

            chip.setOnClickListener(
                object : View.OnClickListener {

                    override fun onClick(v: View) {

                        presenter.confirmarBusqueda(termino)
                    }
                }
            )

            chipGroupPopulares.addView(chip)
        }
    }

    // Mostrar indicador de carga
    fun mostrarCargandoBusqueda() {

        mostrarEstado(progresoBusqueda)
    }

    // Mostrar productos encontrados
    fun mostrarResultados(
        termino: String,
        productos: List<dataProducto>
    ) {

        adaptador.actualizarLista(productos)

        if (productos.isEmpty()) {

            txtSinResultados.text =
                "No encontramos \"$termino\""

            mostrarEstado(layoutSinResultados)

        } else {

            txtCantidadResultados.text =
                "Resultados (${productos.size})"

            mostrarEstado(layoutResultados)

            rvResultadosBusqueda.scrollToPosition(0)
        }
    }

    // Mostrar error
    fun mostrarErrorBusqueda(mensaje: String) {

        txtErrorBusqueda.text =
            "$mensaje\n\nPresiona para reintentar."

        mostrarEstado(txtErrorBusqueda)
    }

    // Actualizar favorito
    fun actualizarFavorito(
        idProducto: Int,
        esFavorito: Boolean
    ) {

        adaptador.actualizarFavorito(
            idProducto,
            esFavorito
        )
    }

    // Habilitar o deshabilitar búsqueda
    fun habilitarBusqueda(habilitar: Boolean) {

        etBuscarProducto.isEnabled = habilitar

        btnLimpiarBusqueda.isEnabled = habilitar
    }

    // Abrir detalle de producto
    fun abrirProducto(idProducto: Int) {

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

    // Enviar búsqueda al menú
    fun devolverTermino(termino: String) {

        val datos = Intent()

        datos.putExtra(
            EXTRA_TERMINO,
            termino
        )

        setResult(RESULT_OK, datos)

        finish()
    }

    // Mostrar mensajes
    fun mostrarError(mensaje: String) {

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()
    }

    // Actualizar al regresar a la pantalla
    override fun onResume() {

        super.onResume()

        if (primeraVez) {

            primeraVez = false

        } else {

            presenter.buscar(
                etBuscarProducto.text.toString()
            )
        }
    }

    // Cancelar peticiones pendientes
    override fun onDestroy() {

        if (::presenter.isInitialized) {

            presenter.cancelarPeticiones()
        }

        super.onDestroy()
    }
}