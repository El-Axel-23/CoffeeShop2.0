package com.example.coffeeshop20.Vista.MadisonView

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Presentador.MadisonPresenter.clsRegistroPresentador

class crear_cuenta : AppCompatActivity(),
    clsRegistroPresentador.VistaRegistro,
    View.OnClickListener {

    private lateinit var btnRegresar: ImageButton
    private lateinit var txtNombreCompleto: EditText
    private lateinit var txtCorreoRegistro: EditText
    private lateinit var txtContrasenaRegistro: EditText
    private lateinit var txtConfirmarContrasena: EditText
    private lateinit var btnVerContrasenaRegistro: ImageButton
    private lateinit var btnVerConfirmar: ImageButton
    private lateinit var chkTerminos: CheckBox
    private lateinit var btnCrearCuenta: Button
    private lateinit var btnRegistroGoogle: View
    private lateinit var btnRegistroApple: View
    private lateinit var txtIrLogin: TextView

    private lateinit var presentador: clsRegistroPresentador

    private var contrasenaVisible = false

    private var confirmarVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_crear_cuenta)

        // Inicializar el presentador
        presentador = clsRegistroPresentador(this)

        inicializarComponentes()

        configurarEventos()
    }

    // Obtener los componentes del XML
    private fun inicializarComponentes() {

        btnRegresar = findViewById(R.id.btnRegresar)

        txtNombreCompleto = findViewById(R.id.txtNombreCompleto)

        txtCorreoRegistro = findViewById(R.id.txtCorreoRegistro)

        txtContrasenaRegistro = findViewById(R.id.txtContrasenaRegistro)

        txtConfirmarContrasena = findViewById(R.id.txtConfirmarContrasena)

        btnVerContrasenaRegistro = findViewById(
            R.id.btnVerContrasenaRegistro
        )

        btnVerConfirmar = findViewById(R.id.btnVerConfirmar)

        chkTerminos = findViewById(R.id.chkTerminos)

        btnCrearCuenta = findViewById(R.id.btnCrearCuenta)

        btnRegistroGoogle = findViewById(R.id.btnRegistroGoogle)

        btnRegistroApple = findViewById(R.id.btnRegistroApple)

        txtIrLogin = findViewById(R.id.txtIrLogin)
    }

    // Configurar los eventos
    private fun configurarEventos() {

        btnRegresar.setOnClickListener(this)

        btnCrearCuenta.setOnClickListener(this)

        btnVerContrasenaRegistro.setOnClickListener(this)

        btnVerConfirmar.setOnClickListener(this)

        btnRegistroGoogle.setOnClickListener(this)

        btnRegistroApple.setOnClickListener(this)

        txtIrLogin.setOnClickListener(this)
    }

    // Eventos de los botones
    override fun onClick(v: View) {

        when (v.id) {

            R.id.btnRegresar -> {

                finish()
            }

            R.id.btnCrearCuenta -> {

                registrarUsuario()
            }

            R.id.btnVerContrasenaRegistro -> {

                mostrarOcultarContrasena()
            }

            R.id.btnVerConfirmar -> {

                mostrarOcultarConfirmacion()
            }

            R.id.btnRegistroGoogle -> {

                mostrarMensaje(
                    "Registro con Google pendiente."
                )
            }

            R.id.btnRegistroApple -> {

                mostrarMensaje(
                    "Registro con Apple pendiente."
                )
            }

            R.id.txtIrLogin -> {

                irInicioSesion()
            }
        }
    }

    // Obtener los datos ingresados
    private fun registrarUsuario() {

        txtNombreCompleto.error = null

        txtCorreoRegistro.error = null

        txtContrasenaRegistro.error = null

        txtConfirmarContrasena.error = null

        chkTerminos.error = null

        val nombre = txtNombreCompleto.text.toString()

        val correo = txtCorreoRegistro.text.toString()

        val contrasena = txtContrasenaRegistro.text.toString()

        val confirmarContrasena =
            txtConfirmarContrasena.text.toString()

        val aceptoTerminos = chkTerminos.isChecked

        presentador.crearCuenta(
            nombre,
            correo,
            contrasena,
            confirmarContrasena,
            aceptoTerminos
        )
    }

    // Mostrar u ocultar la contraseña
    private fun mostrarOcultarContrasena() {

        if (contrasenaVisible) {

            txtContrasenaRegistro.transformationMethod =
                PasswordTransformationMethod.getInstance()

            btnVerContrasenaRegistro.setImageResource(
                R.drawable.m_login_ic_ojo_cerrado
            )

            btnVerContrasenaRegistro.contentDescription =
                getString(R.string.m_reg_mostrar_contrasena)

            contrasenaVisible = false

        } else {

            txtContrasenaRegistro.transformationMethod =
                HideReturnsTransformationMethod.getInstance()

            btnVerContrasenaRegistro.setImageResource(
                R.drawable.m_login_ic_ojo
            )

            btnVerContrasenaRegistro.contentDescription =
                getString(R.string.m_reg_ocultar_contrasena)

            contrasenaVisible = true
        }

        txtContrasenaRegistro.setSelection(
            txtContrasenaRegistro.text.length
        )
    }

    // Mostrar u ocultar la confirmación
    private fun mostrarOcultarConfirmacion() {

        if (confirmarVisible) {

            txtConfirmarContrasena.transformationMethod =
                PasswordTransformationMethod.getInstance()

            btnVerConfirmar.setImageResource(
                R.drawable.m_login_ic_ojo_cerrado
            )

            btnVerConfirmar.contentDescription =
                getString(R.string.m_reg_mostrar_confirmar)

            confirmarVisible = false

        } else {

            txtConfirmarContrasena.transformationMethod =
                HideReturnsTransformationMethod.getInstance()

            btnVerConfirmar.setImageResource(
                R.drawable.m_login_ic_ojo
            )

            btnVerConfirmar.contentDescription =
                getString(R.string.m_reg_ocultar_confirmar)

            confirmarVisible = true
        }

        txtConfirmarContrasena.setSelection(
            txtConfirmarContrasena.text.length
        )
    }

    // Mostrar mensajes
    override fun mostrarMensaje(mensaje: String) {

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_SHORT
        ).show()
    }

    // Mostrar error en el nombre
    override fun errorNombre(mensaje: String) {

        txtNombreCompleto.error = mensaje

        txtNombreCompleto.requestFocus()
    }

    // Mostrar error en el correo
    override fun errorCorreo(mensaje: String) {

        txtCorreoRegistro.error = mensaje

        txtCorreoRegistro.requestFocus()
    }

    // Mostrar error en la contraseña
    override fun errorContrasena(mensaje: String) {

        txtContrasenaRegistro.error = mensaje

        txtContrasenaRegistro.requestFocus()
    }

    // Mostrar error en la confirmación
    override fun errorConfirmarContrasena(mensaje: String) {

        txtConfirmarContrasena.error = mensaje

        txtConfirmarContrasena.requestFocus()
    }

    // Mostrar error en los términos
    override fun errorTerminos(mensaje: String) {

        chkTerminos.error = mensaje

        mostrarMensaje(mensaje)
    }

    // Controlar el botón durante la petición
    override fun mostrarCargando(cargando: Boolean) {

        btnCrearCuenta.isEnabled = !cargando

        txtNombreCompleto.isEnabled = !cargando

        txtCorreoRegistro.isEnabled = !cargando

        txtContrasenaRegistro.isEnabled = !cargando

        txtConfirmarContrasena.isEnabled = !cargando

        chkTerminos.isEnabled = !cargando

        if (cargando) {

            btnCrearCuenta.setText(
                R.string.m_reg_cargando
            )

        } else {

            btnCrearCuenta.setText(
                R.string.m_reg_crear_cuenta
            )
        }
    }

    // Registro correcto
    override fun registroCorrecto() {

        irInicioSesion()
    }

    // Regresar al inicio de sesión
    private fun irInicioSesion() {

        val intent = Intent(
            this,
            iniciar_sesion::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP

        startActivity(intent)

        finish()
    }

    // Cancelar la petición al cerrar la vista
    override fun onDestroy() {

        presentador.cancelarPeticion()

        super.onDestroy()
    }
}