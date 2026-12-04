package com.example.coffeeshop20.Vista.MadisonView

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioLoginModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioSesionModelo
import com.example.coffeeshop20.Presentador.MadisonPresenter.clsRegistroPresentador
import com.example.coffeeshop20.Presentador.MadisonPresenter.clsLoginPresentador
import com.example.coffeeshop20.Vista.YeseniaActivity.InicioActivity

class crear_cuenta : AppCompatActivity(),
    clsRegistroPresentador.VistaRegistro,
    clsLoginPresentador.VistaLogin,
    View.OnClickListener {

    private lateinit var btnRegresar: ImageButton
    private lateinit var txtNombreCompleto: EditText
    private lateinit var txtCorreoRegistro: EditText
    private lateinit var txtTelefonoRegistro: EditText
    private lateinit var txtDireccion: EditText
    private lateinit var txtReferencias: EditText
    private lateinit var txtContrasenaRegistro: EditText
    private lateinit var txtConfirmarContrasena: EditText

    private lateinit var btnVerContrasenaRegistro: ImageButton
    private lateinit var btnVerConfirmar: ImageButton
    private lateinit var chkTerminos: CheckBox
    private lateinit var btnCrearCuenta: Button
    private lateinit var btnRegistroGoogle: View
    private lateinit var txtIrLogin: TextView

    private lateinit var presentador: clsRegistroPresentador
    private lateinit var loginPresentador: clsLoginPresentador
    private lateinit var google: clsGoogleVista

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_crear_cuenta)

        clsPantallaVista.ajustar(this)

        presentador = clsRegistroPresentador(this)

        loginPresentador = clsLoginPresentador(this)

        google = clsGoogleVista(this, loginPresentador)

        inicializarComponentes()

        configurarEventos()
    }

    // Inicializar componentes
    private fun inicializarComponentes() {

        btnRegresar = findViewById(R.id.btnRegresar)

        txtNombreCompleto = findViewById(R.id.txtNombreCompleto)

        txtCorreoRegistro = findViewById(R.id.txtCorreoRegistro)

        txtTelefonoRegistro = findViewById(R.id.txtTelefonoRegistro)

        txtDireccion = findViewById(R.id.txtDatosDireccion)

        txtReferencias = findViewById(R.id.txtDatosReferencias)

        txtContrasenaRegistro = findViewById(R.id.txtContrasenaRegistro)

        txtConfirmarContrasena = findViewById(R.id.txtConfirmarContrasena)

        btnVerContrasenaRegistro = findViewById(R.id.btnVerContrasenaRegistro)

        btnVerConfirmar = findViewById(R.id.btnVerConfirmar)

        chkTerminos = findViewById(R.id.chkTerminos)

        btnCrearCuenta = findViewById(R.id.btnCrearCuenta)

        btnRegistroGoogle = findViewById(R.id.btnRegistroGoogle)

        txtIrLogin = findViewById(R.id.txtIrLogin)
    }

    // Configurar eventos
    private fun configurarEventos() {

        // Permitir únicamente letras en el nombre
        clsPantallaVista.filtrarNombre(txtNombreCompleto)

        // Configurar contraseñas
        clsPantallaVista.configurarContrasena(
            txtContrasenaRegistro,
            btnVerContrasenaRegistro
        )

        clsPantallaVista.configurarContrasena(
            txtConfirmarContrasena,
            btnVerConfirmar
        )

        // Configurar documentos legales
        clsPantallaVista.configurarDocumentos(
            this,
            findViewById<View>(R.id.main)
        )

        // Subrayar enlace
        txtIrLogin.paintFlags =
            txtIrLogin.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        // Conectar botones
        for (componente in arrayOf(
            btnRegresar,
            btnCrearCuenta,
            btnRegistroGoogle,
            txtIrLogin
        )) {

            componente.setOnClickListener(this)
        }
    }

    override fun onClick(v: View) {

        when (v.id) {

            R.id.btnRegresar -> finish()

            R.id.btnCrearCuenta -> registrarUsuario()

            R.id.txtIrLogin -> irInicioSesion()

            R.id.btnRegistroGoogle -> registrarGoogle()
        }
    }

    // Registro tradicional
    private fun registrarUsuario() {

        // Limpiar errores anteriores
        for (campo in arrayOf(
            txtNombreCompleto,
            txtCorreoRegistro,
            txtTelefonoRegistro,
            txtDireccion,
            txtReferencias,
            txtContrasenaRegistro,
            txtConfirmarContrasena
        )) {

            campo.error = null
        }

        chkTerminos.error = null

        // Enviar información al presentador
        presentador.crearCuenta(
            nombreCompleto = txtNombreCompleto.text.toString(),
            correo = txtCorreoRegistro.text.toString(),
            telefono = txtTelefonoRegistro.text.toString(),
            direccion = txtDireccion.text.toString(),
            referencias = txtReferencias.text.toString(),
            contrasena = txtContrasenaRegistro.text.toString(),
            confirmarContrasena = txtConfirmarContrasena.text.toString(),
            aceptoTerminos = chkTerminos.isChecked
        )
    }

    // Registro mediante Google
    private fun registrarGoogle() {

        chkTerminos.error = null

        google.iniciar()
    }

    // Mostrar mensajes
    override fun mostrarMensaje(mensaje: String) {

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_SHORT
        ).show()
    }

    // Error de nombre
    override fun errorNombre(mensaje: String) {

        clsPantallaVista.mostrarError(
            txtNombreCompleto,
            mensaje
        )
    }

    // Error de correo
    override fun errorCorreo(mensaje: String) {

        clsPantallaVista.mostrarError(
            txtCorreoRegistro,
            mensaje
        )
    }

    // Error de teléfono
    override fun errorTelefono(mensaje: String) {

        clsPantallaVista.mostrarError(
            txtTelefonoRegistro,
            mensaje
        )
    }

    // Error de dirección
    override fun errorDireccion(mensaje: String) {

        clsPantallaVista.mostrarError(
            txtDireccion,
            mensaje
        )
    }

    // Error de referencias
    override fun errorReferencias(mensaje: String) {

        clsPantallaVista.mostrarError(
            txtReferencias,
            mensaje
        )
    }

    // Error de contraseña
    override fun errorContrasena(mensaje: String) {

        clsPantallaVista.mostrarError(
            txtContrasenaRegistro,
            mensaje
        )
    }

    // Error de confirmación
    override fun errorConfirmarContrasena(
        mensaje: String
    ) {

        clsPantallaVista.mostrarError(
            txtConfirmarContrasena,
            mensaje
        )
    }

    // Error de documentos legales
    override fun errorTerminos(mensaje: String) {

        chkTerminos.requestFocus()

        chkTerminos.error = mensaje

        mostrarMensaje(mensaje)
    }

    // Controlar componentes durante la petición
    override fun mostrarCargando(cargando: Boolean) {

        for (componente in arrayOf(
            btnRegresar,
            btnCrearCuenta,
            btnRegistroGoogle,
            txtIrLogin,
            txtNombreCompleto,
            txtCorreoRegistro,
            txtTelefonoRegistro,
            txtDireccion,
            txtReferencias,
            txtContrasenaRegistro,
            txtConfirmarContrasena,
            btnVerContrasenaRegistro,
            btnVerConfirmar,
            chkTerminos
        )) {

            componente.isEnabled = !cargando
        }

        btnCrearCuenta.setText(
            if (cargando)
                R.string.m_reg_cargando
            else
                R.string.m_reg_crear_cuenta
        )

        // Controlar formulario de Google
        google.mostrarCargando(cargando)
    }

    // Registro tradicional correcto
    override fun registroCorrecto() {

        limpiarContrasenas()

        irInicioSesion()
    }

    // Registro con Google correcto
    override fun inicioCorrecto(
        usuario: clsUsuarioLoginModelo
    ) {

        google.cerrarFormulario()

        limpiarContrasenas()

        clsUsuarioSesionModelo.guardar(usuario)

        val inicio = Intent(
            this,
            InicioActivity::class.java
        )

        inicio.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(inicio)

        finish()
    }

    // Limpiar contraseñas
    private fun limpiarContrasenas() {

        txtContrasenaRegistro.text.clear()

        txtConfirmarContrasena.text.clear()
    }

    // Regresar al Login
    private fun irInicioSesion() {

        val login = Intent(
            this,
            iniciar_sesion::class.java
        )

        login.putExtra(
            "desde_navegacion",
            intent.getBooleanExtra(
                "desde_navegacion",
                false
            )
        )

        login.flags =
            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP

        startActivity(login)

        finish()
    }

    // Cancelar peticiones
    override fun onDestroy() {

        google.cancelar()

        presentador.cancelarPeticion()

        super.onDestroy()
    }
}