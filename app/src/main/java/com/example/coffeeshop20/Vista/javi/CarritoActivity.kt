package com.example.coffeeshop20.Vista.javi

import android.content.DialogInterface
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Adaptador.javi.CarritoAdaptador
import com.example.coffeeshop20.Modelo.javi.dataCarritoDetalle
import com.example.coffeeshop20.Modelo.javi.dataCarritoItem
import com.example.coffeeshop20.Modelo.javi.dataPedidoCreado
import com.example.coffeeshop20.Modelo.javi.dataSolicitudPedido
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosDireccionModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDireccionPrincipalModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioSesionModelo
import com.example.coffeeshop20.Presentador.javi.clsCarritoPresentador
import com.example.coffeeshop20.Presentador.MadisonPresenter.clsDireccionPresentador
import com.example.coffeeshop20.Vista.MadisonView.clsAccesoVista
import com.example.coffeeshop20.Vista.MadisonView.clsPantallaVista
import com.example.coffeeshop20.Vista.MadisonView.clsDireccionVista
import com.example.coffeeshop20.Vista.MadisonView.iniciar_sesion
import com.example.coffeeshop20.Redes.Formato
import com.example.coffeeshop20.Redes.RetrofitCliente
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.card.MaterialCardView

class CarritoActivity : AppCompatActivity(),
    View.OnClickListener,
    clsDireccionPresentador.VistaDireccion,
    clsDireccionVista.Eventos,
    CarritoAdaptador.Eventos {

    private lateinit var presenter: clsCarritoPresentador
    private lateinit var adaptador: CarritoAdaptador

    private lateinit var direccionPresentador: clsDireccionPresentador
    private lateinit var direccionVista: clsDireccionVista

    private lateinit var rvItems: RecyclerView
    private lateinit var scrollCarrito: View
    private lateinit var layoutVacio: LinearLayout

    private lateinit var tvSubtotal: TextView
    private lateinit var tvImpuestos: TextView
    private lateinit var tvTotal: TextView
    private lateinit var btnConfirmar: TextView
    private lateinit var tvBadgeCarrito: TextView

    private var hojaPago: BottomSheetDialog? = null
    private var contenidoPago: View? = null

    private var dialogoEliminar: AlertDialog? = null

    private var tipoEntrega = "en_cafeteria"

    // Dirección seleccionada
    private var domicilioPrincipal: clsDireccionPrincipalModelo? = null
    private var domicilioTemporal: clsDatosDireccionModelo? = null

    private var domicilioConsultado = false
    private var errorConsulta = false
    private var cargandoDireccion = false
    private var enviandoPedido = false

    // Controlar operaciones del carrito
    private var carritoBloqueado = false

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_carrito)

        clsPantallaVista.ajustar(this)

        inicializarComponentes()

        configurarRecyclerView()

        presenter = clsCarritoPresentador(this)

        direccionPresentador = clsDireccionPresentador(this)

        direccionVista = clsDireccionVista(this, this)

        configurarListeners()
    }

    // Inicializar componentes
    private fun inicializarComponentes() {

        rvItems = findViewById(R.id.rvItems)

        scrollCarrito = findViewById(R.id.scrollCarrito)

        layoutVacio = findViewById(R.id.layoutVacio)

        tvSubtotal = findViewById(R.id.tvSubtotal)

        tvImpuestos = findViewById(R.id.tvImpuestos)

        tvTotal = findViewById(R.id.tvTotal)

        btnConfirmar = findViewById(R.id.btnConfirmar)

        tvBadgeCarrito = findViewById(R.id.tvBadgeCarrito)
    }

    // Configurar lista de productos
    private fun configurarRecyclerView() {

        rvItems.layoutManager = LinearLayoutManager(this)

        adaptador = CarritoAdaptador(
            emptyList(),
            this
        )

        rvItems.adapter = adaptador
    }

    // Actualizar carrito
    override fun onResume() {

        super.onResume()

        if (!clsUsuarioSesionModelo.sesionActiva()) {

            finish()

            return
        }

        if (hojaPago?.isShowing != true) {

            presenter.cargarCarrito()
        }
    }

    // Configurar botones
    private fun configurarListeners() {

        clsAccesoVista.conectarBarra(this)

        findViewById<View>(
            R.id.btnRegresar
        ).setOnClickListener(this)

        btnConfirmar.setOnClickListener(this)
    }

    // Eventos de los botones
    override fun onClick(v: View) {

        if (enviandoPedido) return

        when (v.id) {

            R.id.btnRegresar -> finish()

            R.id.btnConfirmar -> {

                if (!carritoBloqueado) {

                    presenter.abrirPago()
                }
            }

            R.id.opcionCafeteria,
            R.id.rbCafeteria ->

                seleccionarEntrega("en_cafeteria")

            R.id.opcionDomicilio,
            R.id.rbDomicilio ->

                seleccionarEntrega("domicilio")

            R.id.btnUsarPrincipal ->

                consultarPrincipal()

            R.id.btnEditarTemporal ->

                editarTemporal()

            R.id.btnActualizarPrincipal ->

                direccionVista.mostrarPrincipal()

            R.id.btnConfirmarPedido ->

                confirmarPedido()

            R.id.tvCancelar -> cerrarPago()
        }
    }

    // Convertir dp a pixeles
    private fun dp(valor: Int): Int {

        return (
                valor * resources.displayMetrics.density
                ).toInt()
    }

    // Mostrar productos del carrito
    fun mostrarCarrito(carrito: dataCarritoDetalle) {

        adaptador.actualizarLista(carrito.items)

        tvSubtotal.text = Formato.precio(carrito.subtotal)

        tvImpuestos.text = Formato.precio(carrito.impuestos)

        tvTotal.text = Formato.precio(carrito.total)

        val hayProductos = carrito.items.isNotEmpty()

        scrollCarrito.visibility =
            if (hayProductos) View.VISIBLE else View.GONE

        btnConfirmar.visibility =
            if (hayProductos) View.VISIBLE else View.GONE

        layoutVacio.visibility =
            if (hayProductos) View.GONE else View.VISIBLE

        // Mostrar contador
        tvBadgeCarrito.text =
            if (carrito.cantidadTotal > 99)
                "99+"
            else
                carrito.cantidadTotal.toString()

        tvBadgeCarrito.visibility =
            if (carrito.cantidadTotal > 0)
                View.VISIBLE
            else
                View.GONE
    }

    // Confirmar eliminación de un producto
    override fun eliminarProducto(item: dataCarritoItem) {

        if (carritoBloqueado ||
            enviandoPedido ||
            hojaPago?.isShowing == true ||
            dialogoEliminar?.isShowing == true
        ) return

        dialogoEliminar = AlertDialog.Builder(this)

            .setTitle(R.string.m_carrito_eliminar)

            .setMessage(
                item.cantidad.toString() + " " +
                        item.nombre + "\n\n" +
                        getString(R.string.m_carrito_confirmar_eliminar)
            )

            .setNegativeButton(
                R.string.m_carrito_cancelar_eliminar,
                null
            )

            .setPositiveButton(
                R.string.m_carrito_eliminar,

                object : DialogInterface.OnClickListener {

                    override fun onClick(
                        dialog: DialogInterface,
                        which: Int
                    ) {

                        presenter.eliminarProducto(
                            item.idItem
                        )
                    }
                }
            )

            .show()
    }

    // Bloquear acciones mientras se actualiza el carrito
    fun mostrarEliminandoProducto(estado: Boolean) {

        carritoBloqueado = estado

        actualizarAccionesCarrito()
    }

    // Controlar botones del carrito
    private fun actualizarAccionesCarrito() {

        val bloqueado =
            carritoBloqueado || enviandoPedido

        adaptador.bloquearEliminacion(bloqueado)

        btnConfirmar.isEnabled = !bloqueado
    }

    // Mostrar resultado de la eliminación
    fun mostrarMensajeEliminacion(idMensaje: Int) {

        Toast.makeText(
            this,
            getString(idMensaje),
            Toast.LENGTH_SHORT
        ).show()
    }

    // Mostrar opciones de pago
    @Suppress("DEPRECATION")
    fun mostrarOpcionesPago(total: Double) {

        if (hojaPago?.isShowing == true ||
            carritoBloqueado ||
            enviandoPedido
        ) return

        limpiarDireccion()

        tipoEntrega = "en_cafeteria"

        val hoja = BottomSheetDialog(this)

        val contenido = layoutInflater.inflate(
            R.layout.dialog_pago,
            null
        )

        hoja.setContentView(contenido)

        hoja.window?.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
        )

        hojaPago = hoja

        contenidoPago = contenido

        // Expandir ventana de pago
        hoja.setOnShowListener(

            object : DialogInterface.OnShowListener {

                override fun onShow(dialog: DialogInterface) {

                    val contenedor = hoja.findViewById<FrameLayout>(
                        com.google.android.material.R.id.design_bottom_sheet
                    ) ?: return

                    contenedor.setBackgroundColor(
                        Color.TRANSPARENT
                    )

                    val comportamiento =
                        BottomSheetBehavior.from(contenedor)

                    comportamiento.skipCollapsed = true

                    comportamiento.state =
                        BottomSheetBehavior.STATE_EXPANDED
                }
            }
        )

        contenido.findViewById<TextView>(
            R.id.tvTotalPago
        ).text = Formato.precio(total)

        // Conectar eventos de pago
        val botones = intArrayOf(
            R.id.opcionCafeteria,
            R.id.opcionDomicilio,
            R.id.rbCafeteria,
            R.id.rbDomicilio,
            R.id.btnUsarPrincipal,
            R.id.btnEditarTemporal,
            R.id.btnActualizarPrincipal,
            R.id.btnConfirmarPedido,
            R.id.tvCancelar
        )

        for (id in botones) {

            contenido.findViewById<View>(
                id
            ).setOnClickListener(this)
        }

        // Limpiar información al cerrar
        hoja.setOnDismissListener(

            object : DialogInterface.OnDismissListener {

                override fun onDismiss(dialog: DialogInterface) {

                    if (hojaPago !== hoja) return

                    direccionPresentador.cancelarPeticion()

                    direccionVista.cerrar()

                    hojaPago = null
                    contenidoPago = null

                    limpiarDireccion()
                }
            }
        )

        seleccionarEntrega("en_cafeteria")

        hoja.show()
    }

    // Marcar tarjeta seleccionada
    private fun marcarOpcion(
        tarjeta: MaterialCardView,
        activa: Boolean
    ) {

        tarjeta.strokeColor = ContextCompat.getColor(
            this,
            if (activa)
                R.color.carrito_borde_activo
            else
                R.color.carrito_borde_normal
        )

        tarjeta.strokeWidth =
            dp(if (activa) 2 else 1)
    }

    // Seleccionar tipo de entrega
    private fun seleccionarEntrega(tipo: String) {

        val contenido = contenidoPago ?: return

        tipoEntrega = tipo

        val esDomicilio = tipo == "domicilio"

        contenido.findViewById<RadioButton>(
            R.id.rbCafeteria
        ).isChecked = !esDomicilio

        contenido.findViewById<RadioButton>(
            R.id.rbDomicilio
        ).isChecked = esDomicilio

        marcarOpcion(
            contenido.findViewById(R.id.opcionCafeteria),
            !esDomicilio
        )

        marcarOpcion(
            contenido.findViewById(R.id.opcionDomicilio),
            esDomicilio
        )

        contenido.findViewById<View>(
            R.id.camposDomicilio
        ).visibility =
            if (esDomicilio)
                View.VISIBLE
            else
                View.GONE

        // Consultar dirección automáticamente
        if (esDomicilio &&
            !domicilioConsultado &&
            !cargandoDireccion &&
            domicilioTemporal == null
        ) {

            consultarPrincipal()
        }

        actualizarPago()
    }

    // Consultar dirección principal
    private fun consultarPrincipal() {

        if (cargandoDireccion ||
            enviandoPedido ||
            contenidoPago == null
        ) return

        domicilioPrincipal = null
        domicilioTemporal = null

        domicilioConsultado = false
        errorConsulta = false

        direccionPresentador.obtenerDireccion()
    }

    // Obtener dirección seleccionada
    private fun direccionSeleccionada(): String {

        return domicilioTemporal?.direccion
            ?: domicilioPrincipal?.direccion.orEmpty()
    }

    // Obtener referencias seleccionadas
    private fun referenciasSeleccionadas(): String {

        return domicilioTemporal?.referencias
            ?: domicilioPrincipal?.referencias.orEmpty()
    }

    // Editar dirección temporal
    private fun editarTemporal() {

        if (cargandoDireccion || enviandoPedido) return

        direccionVista.mostrarTemporal(
            direccionSeleccionada(),
            referenciasSeleccionadas()
        )
    }

    // Mostrar dirección y estado del pago
    private fun actualizarPago() {

        val contenido = contenidoPago ?: return

        val direccion = direccionSeleccionada()

        val referencias = referenciasSeleccionadas()

        val direccionValida = presenter.domicilioValido(
            direccion,
            referencias
        ) && (
                domicilioTemporal != null ||
                        (domicilioPrincipal?.id_direccion ?: 0) > 0
                )

        // Mostrar dirección seleccionada
        contenido.findViewById<TextView>(
            R.id.tvDireccionEntrega
        ).text =
            if (direccion.isEmpty())
                getString(R.string.m_carrito_sin_datos)
            else
                direccion

        // Mostrar referencias seleccionadas
        contenido.findViewById<TextView>(
            R.id.tvReferenciasEntrega
        ).text =
            if (referencias.isEmpty())
                getString(R.string.m_carrito_sin_datos)
            else
                referencias

        // Mostrar estado del domicilio
        contenido.findViewById<TextView>(
            R.id.tvEstadoDomicilio
        ).setText(

            when {

                cargandoDireccion ->
                    R.string.m_carrito_domicilio_cargando

                domicilioTemporal != null ->
                    R.string.m_carrito_domicilio_temporal

                errorConsulta ->
                    R.string.m_carrito_domicilio_error

                !direccionValida ->
                    R.string.m_carrito_domicilio_incompleto

                else ->
                    R.string.m_carrito_domicilio_principal
            }
        )

        // Controlar botones de dirección
        for (id in intArrayOf(
            R.id.btnUsarPrincipal,
            R.id.btnEditarTemporal,
            R.id.btnActualizarPrincipal
        )) {

            contenido.findViewById<View>(id).isEnabled =
                !cargandoDireccion && !enviandoPedido
        }

        // Controlar opciones de entrega
        for (id in intArrayOf(
            R.id.opcionCafeteria,
            R.id.opcionDomicilio,
            R.id.rbCafeteria,
            R.id.rbDomicilio,
            R.id.tvCancelar
        )) {

            contenido.findViewById<View>(id).isEnabled =
                !enviandoPedido
        }

        // Habilitar confirmación
        val boton = contenido.findViewById<TextView>(
            R.id.btnConfirmarPedido
        )

        boton.isEnabled =
            !enviandoPedido &&
                    !carritoBloqueado &&
                    (
                            tipoEntrega == "en_cafeteria" ||
                                    (!cargandoDireccion && direccionValida)
                            )

        boton.setText(
            if (enviandoPedido)
                R.string.btn_enviando
            else
                R.string.btn_confirmar_pedido
        )
    }

    // Confirmar pedido según el domicilio seleccionado
    private fun confirmarPedido() {

        if (enviandoPedido || carritoBloqueado) return

        val datos: dataSolicitudPedido

        if (tipoEntrega == "en_cafeteria") {

            datos = dataSolicitudPedido(
                tipo_entrega = "en_cafeteria"
            )

        } else {

            if (cargandoDireccion) return

            if (!presenter.domicilioValido(
                    direccionSeleccionada(),
                    referenciasSeleccionadas()
                )
            ) {

                mostrarError(
                    "Selecciona una dirección y referencias válidas."
                )

                return
            }

            val temporal = domicilioTemporal

            if (temporal != null) {

                // Dirección exclusiva del pedido
                datos = dataSolicitudPedido(
                    tipo_entrega = "domicilio",
                    modo_direccion = "temporal",
                    direccion = temporal.direccion,
                    referencias = temporal.referencias
                )

            } else {

                val principal = domicilioPrincipal

                if (principal == null ||
                    principal.id_direccion <= 0
                ) {

                    mostrarError(
                        "No tienes un domicilio principal registrado."
                    )

                    return
                }

                // Utilizar dirección registrada
                datos = dataSolicitudPedido(
                    tipo_entrega = "domicilio",
                    modo_direccion = "principal",
                    id_direccion = principal.id_direccion
                )
            }
        }

        presenter.confirmarPedido(datos)
    }

    // Estado de consulta del domicilio
    override fun mostrarCargando(cargando: Boolean) {

        cargandoDireccion = cargando

        actualizarPago()
    }

    // Domicilio obtenido desde MySQL
    override fun direccionConsultada(
        domicilio: clsDireccionPrincipalModelo?
    ) {

        domicilioPrincipal = domicilio
        domicilioTemporal = null

        domicilioConsultado = true
        errorConsulta = false

        actualizarPago()
    }

    // Actualización confirmada por el presentador
    override fun direccionActualizada(
        domicilio: clsDireccionPrincipalModelo,
        mensaje: String
    ) {

        principalActualizada(domicilio)

        mostrarError(mensaje)
    }

    // Domicilio principal actualizado desde el formulario
    override fun principalActualizada(
        domicilio: clsDireccionPrincipalModelo
    ) {

        domicilioPrincipal = domicilio
        domicilioTemporal = null

        domicilioConsultado = true
        errorConsulta = false

        actualizarPago()
    }

    // Seleccionar dirección exclusiva del pedido
    override fun temporalSeleccionada(
        domicilio: clsDatosDireccionModelo
    ) {

        domicilioTemporal = domicilio

        actualizarPago()
    }

    // Mostrar error de dirección
    override fun errorDireccion(mensaje: String) {

        mostrarError(mensaje)
    }

    // Mostrar error de referencias
    override fun errorReferencias(mensaje: String) {

        mostrarError(mensaje)
    }

    // Error al consultar domicilio
    override fun direccionIncorrecta(
        mensaje: String,
        codigo: Int
    ) {

        if (codigo == 401) {

            sesionExpirada()

            return
        }

        domicilioConsultado = false
        errorConsulta = true

        actualizarPago()

        mostrarError(mensaje)
    }

    // Evitar pulsaciones duplicadas durante el pedido
    fun mostrarEnviando(enviando: Boolean) {

        enviandoPedido = enviando

        hojaPago?.setCancelable(!enviando)

        actualizarAccionesCarrito()

        actualizarPago()
    }

    // Limpiar datos de dirección
    private fun limpiarDireccion() {

        domicilioPrincipal = null
        domicilioTemporal = null

        domicilioConsultado = false
        errorConsulta = false
        cargandoDireccion = false
    }

    // Cerrar ventana de pago
    fun cerrarPago() {

        direccionPresentador.cancelarPeticion()

        direccionVista.cerrar()

        val hoja = hojaPago

        hojaPago = null
        contenidoPago = null

        hoja?.dismiss()

        limpiarDireccion()
    }

    // Mostrar confirmación del pedido
    fun irAConfirmacion(pedido: dataPedidoCreado) {

        cerrarPago()

        val intent = Intent(
            this,
            PedidoConfirmadoActivity::class.java
        )

        intent.putExtra(
            PedidoConfirmadoActivity.EXTRA_ID_PEDIDO,
            pedido.idPedido
        )

        intent.putExtra(
            PedidoConfirmadoActivity.EXTRA_TIPO_ENTREGA,
            pedido.tipoEntrega
        )

        intent.putExtra(
            PedidoConfirmadoActivity.EXTRA_TOTAL,
            pedido.total
        )

        intent.putStringArrayListExtra(
            PedidoConfirmadoActivity.EXTRA_LINEAS,
            ArrayList(pedido.lineas)
        )

        startActivity(intent)

        finish()
    }

    // Controlar sesión expirada
    override fun sesionExpirada() {

        presenter.cancelarPeticiones()

        dialogoEliminar?.dismiss()
        dialogoEliminar = null

        cerrarPago()

        clsUsuarioSesionModelo.cerrarSesion()

        RetrofitCliente.limpiarSesion()

        mostrarError(
            "Tu sesión ha expirado. Inicia sesión nuevamente."
        )

        val intent = Intent(
            this,
            iniciar_sesion::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)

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

    // Cancelar peticiones al cerrar la pantalla
    override fun onDestroy() {

        presenter.cancelarPeticiones()

        dialogoEliminar?.dismiss()
        dialogoEliminar = null

        cerrarPago()

        super.onDestroy()
    }
}