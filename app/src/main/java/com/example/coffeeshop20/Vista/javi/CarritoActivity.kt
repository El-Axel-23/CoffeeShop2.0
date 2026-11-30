package com.example.coffeeshop20.Vista.javi

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.startActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat.enableEdgeToEdge
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.Adaptador.javi.CarritoAdaptador
import com.example.coffeeshop20.Modelo.javi.dataCarritoDetalle
import com.example.coffeeshop20.Modelo.javi.dataPedidoCreado
import com.example.coffeeshop20.Presentador.javi.clsCarritoPresentador
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Redes.Formato
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.card.MaterialCardView
import kotlin.collections.emptyList
import kotlin.jvm.java

class CarritoActivity : AppCompatActivity() {

    private lateinit var presenter: clsCarritoPresentador
    private lateinit var adaptador: CarritoAdaptador
    private lateinit var rvItems: RecyclerView
    private lateinit var scrollCarrito: View
    private lateinit var layoutVacio: LinearLayout
    private lateinit var tvSubtotal: TextView
    private lateinit var tvImpuestos: TextView
    private lateinit var tvTotal: TextView
    private lateinit var btnConfirmar: TextView
    private lateinit var bottomNav: LinearLayout
    private lateinit var tvBadgeCarrito: TextView
    private var hojaPago: BottomSheetDialog? = null
    private var botonConfirmarPedido: TextView? = null
    private var tipoEntrega = "en_cafeteria"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_carrito)

        rvItems = findViewById(R.id.rvItems)
        scrollCarrito = findViewById(R.id.scrollCarrito)
        layoutVacio = findViewById(R.id.layoutVacio)
        tvSubtotal = findViewById(R.id.tvSubtotal)
        tvImpuestos = findViewById(R.id.tvImpuestos)
        tvTotal = findViewById(R.id.tvTotal)
        btnConfirmar = findViewById(R.id.btnConfirmar)
        bottomNav = findViewById(R.id.bottomNav)
        tvBadgeCarrito = findViewById(R.id.tvBadgeCarrito)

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
        rvItems.layoutManager = LinearLayoutManager(this)
        adaptador = CarritoAdaptador(emptyList())
        rvItems.adapter = adaptador
        presenter = clsCarritoPresentador(this)
        configurarListeners()
    }

    // Se recarga cada vez que la pantalla vuelve a verse
    override fun onResume() {
        super.onResume()
        presenter.cargarCarrito()
    }
    private fun configurarListeners() {
        findViewById<ImageButton>(R.id.btnRegresar).setOnClickListener { finish() }
        btnConfirmar.setOnClickListener { presenter.abrirPago() }
        // Barra inferior (Carrito es la pestaña activa)
        findViewById<View>(R.id.navInicio).setOnClickListener { proximamente("Inicio") }
        findViewById<View>(R.id.navMenu).setOnClickListener { irAMenu() }
        findViewById<View>(R.id.navCarrito).setOnClickListener { /* ya estás en Carrito */ }
        findViewById<View>(R.id.navFavoritos).setOnClickListener { proximamente("Favoritos") }
        findViewById<View>(R.id.navPerfil).setOnClickListener { proximamente("Perfil") }
    }
    // Regresa al menú que ya estaba abierto (o lo abre si no estaba)
    private fun irAMenu() {
        val intent = Intent(this, MenuActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
    }
    private fun proximamente(pantalla: String) {
        Toast.makeText(this, pantalla + ": próximamente", Toast.LENGTH_SHORT).show()
    }
    private fun dp(valor: Int): Int {
        return (valor * resources.displayMetrics.density).toInt()
    }
    fun mostrarCarrito(carrito: dataCarritoDetalle) {
        adaptador.actualizarLista(carrito.items)
        tvSubtotal.text = Formato.precio(carrito.subtotal)
        tvImpuestos.text = Formato.precio(carrito.impuestos)
        tvTotal.text = Formato.precio(carrito.total)

        //Carrito vaci
        val hayProductos = carrito.items.isNotEmpty()
        scrollCarrito.visibility = if (hayProductos) View.VISIBLE else View.GONE
        btnConfirmar.visibility = if (hayProductos) View.VISIBLE else View.GONE
        layoutVacio.visibility = if (hayProductos) View.GONE else View.VISIBLE
        tvBadgeCarrito.text =
            if (carrito.cantidadTotal > 99) "99+" else carrito.cantidadTotal.toString()
        tvBadgeCarrito.visibility = if (carrito.cantidadTotal > 0) View.VISIBLE else View.GONE
    }

    @Suppress("DEPRECATION")
    fun mostrarOpcionesPago(total: Double) {
        tipoEntrega = "en_cafeteria" // opción elegida al abrir, igual que en el prototipo
        val hoja = BottomSheetDialog(this)
        val contenido = layoutInflater.inflate(R.layout.dialog_pago, null)
        hoja.setContentView(contenido)
        hoja.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        hoja.setOnShowListener {
            val contenedor =
                hoja.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            if (contenedor != null) {
                contenedor.setBackgroundColor(Color.TRANSPARENT)
                val comportamiento = BottomSheetBehavior.from(contenedor)
                comportamiento.skipCollapsed = true
                comportamiento.state = BottomSheetBehavior.STATE_EXPANDED
            }
        }
        val opcionCafeteria = contenido.findViewById<MaterialCardView>(R.id.opcionCafeteria)
        val opcionDomicilio = contenido.findViewById<MaterialCardView>(R.id.opcionDomicilio)
        val rbCafeteria = contenido.findViewById<RadioButton>(R.id.rbCafeteria)
        val rbDomicilio = contenido.findViewById<RadioButton>(R.id.rbDomicilio)
        val camposDomicilio = contenido.findViewById<LinearLayout>(R.id.camposDomicilio)
        val etDireccion = contenido.findViewById<EditText>(R.id.etDireccion)
        val etReferencias = contenido.findViewById<EditText>(R.id.etReferencias)

        contenido.findViewById<TextView>(R.id.tvTotalPago).text = Formato.precio(total)

        fun marcarOpcion(tarjeta: MaterialCardView, activa: Boolean) {
            tarjeta.strokeColor = ContextCompat.getColor(
                this, if (activa) R.color.carrito_borde_activo else R.color.carrito_borde_normal
            )
            tarjeta.strokeWidth = dp(if (activa) 2 else 1)
        }

        fun seleccionar(tipo: String) {
            tipoEntrega = tipo
            val esDomicilio = tipo == "domicilio"
            rbCafeteria.isChecked = !esDomicilio
            rbDomicilio.isChecked = esDomicilio
            marcarOpcion(opcionCafeteria, !esDomicilio)
            marcarOpcion(opcionDomicilio, esDomicilio)
            camposDomicilio.visibility = if (esDomicilio) View.VISIBLE else View.GONE
        }
        seleccionar("en_cafeteria")

        opcionCafeteria.setOnClickListener { seleccionar("en_cafeteria") }
        opcionDomicilio.setOnClickListener { seleccionar("domicilio") }

        val btnConfirmarPedido = contenido.findViewById<TextView>(R.id.btnConfirmarPedido)
        btnConfirmarPedido.setOnClickListener {
            presenter.confirmarPedido(
                tipoEntrega,
                etDireccion.text.toString(),
                etReferencias.text.toString()
            )
        }
        contenido.findViewById<TextView>(R.id.tvCancelar).setOnClickListener { hoja.dismiss() }

        hoja.setOnDismissListener {
            hojaPago = null
            botonConfirmarPedido = null
        }

        botonConfirmarPedido = btnConfirmarPedido
        hojaPago = hoja
        hoja.show()
    }

    // Mientras se crea el pedido el boton se desactiva para que no se mande dos veces
    fun mostrarEnviando(enviando: Boolean) {
        botonConfirmarPedido?.isEnabled = !enviando
        botonConfirmarPedido?.text =
            getString(if (enviando) R.string.btn_enviando else R.string.btn_confirmar_pedido)
    }
    fun irAConfirmacion(pedido: dataPedidoCreado) {
        hojaPago?.dismiss()

        val intent = Intent(this, PedidoConfirmadoActivity::class.java)
        intent.putExtra(PedidoConfirmadoActivity.EXTRA_ID_PEDIDO, pedido.idPedido)
        intent.putExtra(PedidoConfirmadoActivity.EXTRA_TIPO_ENTREGA, pedido.tipoEntrega)
        intent.putExtra(PedidoConfirmadoActivity.EXTRA_TOTAL, pedido.total)
        intent.putStringArrayListExtra(
            PedidoConfirmadoActivity.EXTRA_LINEAS,
            ArrayList(pedido.lineas)
        )
        startActivity(intent)
        finish() // el carrito ya quedó vacío, no tiene caso regresar a él
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
}
