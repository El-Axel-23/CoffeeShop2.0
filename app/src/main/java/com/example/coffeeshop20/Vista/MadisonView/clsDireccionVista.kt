package com.example.coffeeshop20.Vista.MadisonView

import android.app.Activity
import android.view.View
import android.view.WindowManager
import android.widget.EditText
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosDireccionModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsDireccionPrincipalModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioLoginModelo
import com.example.coffeeshop20.Presentador.MadisonPresenter.clsDireccionPresentador

class clsDireccionVista(
    private val vista: Activity,
    private val eventos: Eventos
) : clsDireccionPresentador.VistaDireccion {

    private val presentador = clsDireccionPresentador(this)

    private var dialogo: AlertDialog? = null
    private var contenido: View? = null

    private var consultando = false

    interface Eventos {

        fun principalActualizada(
            domicilio: clsDireccionPrincipalModelo
        ) {}

        fun temporalSeleccionada(
            domicilio: clsDatosDireccionModelo
        ) {}

        fun sesionExpirada()
    }

    // Mostrar datos personales del perfil
    fun mostrarDatosPersonales(
        usuario: clsUsuarioLoginModelo
    ) {

        cerrar()

        val formulario = vista.layoutInflater.inflate(
            R.layout.m_layout_datos_personales,
            null
        )

        formulario.findViewById<TextView>(
            R.id.txtDatosTitulo
        ).text = "Mis datos personales"

        formulario.findViewById<TextView>(
            R.id.txtDatosDescripcion
        ).text = "Consulta tus datos y actualiza tu domicilio."

        // Mostrar datos personales
        val nombre = formulario.findViewById<EditText>(
            R.id.txtDatosNombre
        )

        val correo = formulario.findViewById<EditText>(
            R.id.txtDatosCorreo
        )

        val telefono = formulario.findViewById<EditText>(
            R.id.txtDatosTelefono
        )

        nombre.setText(usuario.nombre_completo)
        correo.setText(usuario.correo)
        telefono.setText(usuario.telefono.orEmpty())

        telefono.hint = "No registrado"

        // Datos personales de solo lectura
        clsPantallaVista.soloLectura(nombre)
        clsPantallaVista.soloLectura(correo)
        clsPantallaVista.soloLectura(telefono)

        // Ocultar elementos exclusivos del registro
        for (id in intArrayOf(
            R.id.txtCorreoVerificado,
            R.id.grupoDatosContrasena,
            R.id.grupoDatosTerminos,
            R.id.btnDatosGuardar,
            R.id.btnDatosCancelar
        )) {

            formulario.findViewById<View>(id).visibility =
                View.GONE
        }

        clsPantallaVista.configurarDocumentos(
            vista,
            formulario
        )

        abrirFormulario(
            formulario,
            formulario,
            temporal = false
        )

        // Consultar domicilio desde la base de datos
        consultando = true

        presentador.obtenerDireccion()
    }

    // Actualizar dirección principal desde el carrito
    fun mostrarPrincipal() {

        cerrar()

        val formulario = vista.layoutInflater.inflate(
            R.layout.m_layout_direccion,
            null
        )

        configurarDescripcion(formulario, false)

        abrirFormulario(
            formulario,
            crearContenedor(formulario),
            temporal = false
        )

        consultando = true

        presentador.obtenerDireccion()
    }

    // Cambiar dirección únicamente para el pedido
    fun mostrarTemporal(
        direccion: String,
        referencias: String
    ) {

        cerrar()

        val formulario = vista.layoutInflater.inflate(
            R.layout.m_layout_direccion,
            null
        )

        configurarDescripcion(formulario, true)

        formulario.findViewById<EditText>(
            R.id.txtDatosDireccion
        ).setText(direccion)

        formulario.findViewById<EditText>(
            R.id.txtDatosReferencias
        ).setText(referencias)

        abrirFormulario(
            formulario,
            crearContenedor(formulario),
            temporal = true
        )
    }

    // Configurar título y descripción
    private fun configurarDescripcion(
        formulario: View,
        temporal: Boolean
    ) {

        formulario.findViewById<TextView>(
            R.id.txtTituloDomicilio
        ).setText(
            if (temporal)
                R.string.m_direccion_editar
            else
                R.string.m_direccion_titulo
        )

        formulario.findViewById<TextView>(
            R.id.txtDescripcionDomicilio
        ).setText(
            if (temporal)
                R.string.m_direccion_temporal
            else
                R.string.m_direccion_permanente
        )
    }

    // Permitir desplazamiento del formulario
    private fun crearContenedor(
        formulario: View
    ): ScrollView {

        val margen = (
                20 * vista.resources.displayMetrics.density
                ).toInt()

        return ScrollView(vista).apply {

            setPadding(margen, margen, margen, margen)

            addView(formulario)
        }
    }

    // Abrir formulario de domicilio
    private fun abrirFormulario(
        formulario: View,
        contenedor: View,
        temporal: Boolean
    ) {

        contenido = formulario

        val ventana = AlertDialog.Builder(vista)
            .setView(contenedor)
            .setCancelable(false)
            .setPositiveButton(
                if (temporal)
                    R.string.m_direccion_guardar
                else
                    R.string.m_direccion_actualizar,
                null
            )
            .setNegativeButton("Cerrar", null)
            .create()

        dialogo = ventana

        ventana.show()

        ventana.window?.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
        )

        // Guardar dirección
        ventana.getButton(
            AlertDialog.BUTTON_POSITIVE
        ).setOnClickListener(

            object : View.OnClickListener {

                override fun onClick(v: View) {

                    guardarDireccion(temporal)
                }
            }
        )

        // Cerrar formulario
        ventana.getButton(
            AlertDialog.BUTTON_NEGATIVE
        ).setOnClickListener(

            object : View.OnClickListener {

                override fun onClick(v: View) {

                    cerrar()
                }
            }
        )
    }

    // Validar y guardar domicilio
    private fun guardarDireccion(temporal: Boolean) {

        val formulario = contenido ?: return

        val direccion = formulario.findViewById<EditText>(
            R.id.txtDatosDireccion
        )

        val referencias = formulario.findViewById<EditText>(
            R.id.txtDatosReferencias
        )

        direccion.error = null
        referencias.error = null

        if (temporal) {

            // No modificar la base de datos
            val datos = presentador.validarDireccion(
                direccion.text.toString(),
                referencias.text.toString()
            ) ?: return

            cerrar()

            eventos.temporalSeleccionada(datos)

        } else {

            // Actualizar domicilio principal
            presentador.actualizarDireccion(
                direccion.text.toString(),
                referencias.text.toString()
            )
        }
    }

    // Mostrar estado de carga
    override fun mostrarCargando(cargando: Boolean) {

        val formulario = contenido ?: return

        formulario.findViewById<EditText>(
            R.id.txtDatosDireccion
        ).isEnabled = !cargando

        formulario.findViewById<EditText>(
            R.id.txtDatosReferencias
        ).isEnabled = !cargando

        dialogo?.getButton(
            AlertDialog.BUTTON_POSITIVE
        )?.isEnabled = !cargando

        dialogo?.getButton(
            AlertDialog.BUTTON_NEGATIVE
        )?.isEnabled = !cargando
    }

    // Mostrar error de dirección
    override fun errorDireccion(mensaje: String) {

        val campo = contenido?.findViewById<EditText>(
            R.id.txtDatosDireccion
        ) ?: return

        clsPantallaVista.mostrarError(campo, mensaje)
    }

    // Mostrar error de referencias
    override fun errorReferencias(mensaje: String) {

        val campo = contenido?.findViewById<EditText>(
            R.id.txtDatosReferencias
        ) ?: return

        clsPantallaVista.mostrarError(campo, mensaje)
    }

    // Cargar dirección registrada
    override fun direccionConsultada(
        domicilio: clsDireccionPrincipalModelo?
    ) {

        consultando = false

        val formulario = contenido ?: return

        formulario.findViewById<EditText>(
            R.id.txtDatosDireccion
        ).setText(domicilio?.direccion.orEmpty())

        formulario.findViewById<EditText>(
            R.id.txtDatosReferencias
        ).setText(domicilio?.referencias.orEmpty())

        if (domicilio == null) {

            mostrarMensaje(
                vista.getString(
                    R.string.m_direccion_no_registrada
                )
            )
        }
    }

    // Confirmar actualización
    override fun direccionActualizada(
        domicilio: clsDireccionPrincipalModelo,
        mensaje: String
    ) {

        cerrar()

        mostrarMensaje(mensaje)

        eventos.principalActualizada(domicilio)
    }

    // Mostrar error del servidor
    override fun direccionIncorrecta(
        mensaje: String,
        codigo: Int
    ) {

        if (codigo == 401) {

            cerrar()

            eventos.sesionExpirada()

            return
        }

        if (consultando) {
            cerrar()
        }

        mostrarMensaje(mensaje)
    }

    // Mostrar mensajes
    private fun mostrarMensaje(mensaje: String) {

        Toast.makeText(
            vista,
            mensaje,
            Toast.LENGTH_SHORT
        ).show()
    }

    // Cerrar formulario y cancelar petición
    fun cerrar() {

        presentador.cancelarPeticion()

        consultando = false

        dialogo?.dismiss()

        dialogo = null
        contenido = null
    }
}