package com.example.coffeeshop20.Vista.MadisonView

import android.content.Intent
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioLoginModelo
import com.example.coffeeshop20.Presentador.MadisonPresenter.clsLoginPresentador
import com.example.coffeeshop20.Vista.MainActivity

class iniciar_sesion : AppCompatActivity(),
    clsLoginPresentador.VistaLogin,
    View.OnClickListener {

    private lateinit var txtCorreo: EditText
    private lateinit var txtContrasena: EditText
    private lateinit var btnVerContrasena: ImageButton
    private lateinit var btnIniciarSesion: Button
    private lateinit var txtOlvidasteContrasena: TextView
    private lateinit var txtRegistrate: TextView
    private lateinit var btnGoogle: View
    private lateinit var btnApple: View

    private lateinit var presentador: clsLoginPresentador

    private var contrasenaVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_iniciar_sesion)

        // Inicializar el presentador
        presentador = clsLoginPresentador(this)

        inicializarComponentes()

        configurarEventos()
    }

    // Obtener los componentes del XML
    private fun inicializarComponentes() {

        txtCorreo = findViewById(R.id.txtCorreo)

        txtContrasena = findViewById(R.id.txtContrasena)

        btnVerContrasena = findViewById(
            R.id.btnVerContrasena
        )

        btnIniciarSesion = findViewById(
            R.id.btnIniciarSesion
        )

        txtOlvidasteContrasena = findViewById(
            R.id.txtOlvidasteContrasena
        )

        txtRegistrate = findViewById(R.id.txtRegistrate)

        btnGoogle = findViewById(R.id.btnGoogle)

        btnApple = findViewById(R.id.btnApple)
    }

    // Configurar los eventos
    private fun configurarEventos() {

        btnIniciarSesion.setOnClickListener(this)

        btnVerContrasena.setOnClickListener(this)

        txtOlvidasteContrasena.setOnClickListener(this)

        txtRegistrate.setOnClickListener(this)

        btnGoogle.setOnClickListener(this)

        btnApple.setOnClickListener(this)
    }

    // Eventos de los botones
    override fun onClick(v: View) {

        when (v.id) {

            R.id.btnIniciarSesion -> {

                iniciarSesion()
            }

            R.id.btnVerContrasena -> {

                mostrarOcultarContrasena()
            }

            R.id.txtOlvidasteContrasena -> {

                val intent = Intent(
                    this,
                    recuperar_contrasena::class.java
                )

                startActivity(intent)
            }
            R.id.txtRegistrate -> {

                val intent = Intent(
                    this,
                    crear_cuenta::class.java
                )

                startActivity(intent)
            }

            R.id.btnGoogle -> {

                mostrarMensaje(
                    "Inicio con Google pendiente."
                )
            }

            R.id.btnApple -> {

                mostrarMensaje(
                    "Inicio con Apple pendiente."
                )
            }
        }
    }

    // Obtener los datos ingresados
    private fun iniciarSesion() {

        txtCorreo.error = null
        txtContrasena.error = null

        val correo = txtCorreo.text.toString()

        val contrasena = txtContrasena.text.toString()

        presentador.iniciarSesion(
            correo,
            contrasena
        )
    }

    // Mostrar u ocultar la contraseña
    private fun mostrarOcultarContrasena() {

        if (contrasenaVisible) {

            txtContrasena.transformationMethod =
                PasswordTransformationMethod.getInstance()

            btnVerContrasena.setImageResource(
                R.drawable.m_login_ic_ojo_cerrado
            )

            btnVerContrasena.contentDescription =
                getString(R.string.login_mostrar_contrasena)

            contrasenaVisible = false

        } else {

            txtContrasena.transformationMethod =
                HideReturnsTransformationMethod.getInstance()

            btnVerContrasena.setImageResource(
                R.drawable.m_login_ic_ojo
            )

            btnVerContrasena.contentDescription =
                "Ocultar contraseña"

            contrasenaVisible = true
        }

        txtContrasena.setSelection(
            txtContrasena.text.length
        )
    }

    // Mostrar mensajes al usuario
    override fun mostrarMensaje(mensaje: String) {

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_SHORT
        ).show()
    }

    // Mostrar error en el correo
    override fun errorCorreo(mensaje: String) {

        txtCorreo.error = mensaje

        txtCorreo.requestFocus()
    }

    // Mostrar error en la contraseña
    override fun errorContrasena(mensaje: String) {

        txtContrasena.error = mensaje

        txtContrasena.requestFocus()
    }

    // Controlar el botón durante la petición
    override fun mostrarCargando(cargando: Boolean) {

        btnIniciarSesion.isEnabled = !cargando

        if (cargando) {

            btnIniciarSesion.text = "Iniciando sesión..."

        } else {

            btnIniciarSesion.setText(
                R.string.login_iniciar_sesion
            )
        }
    }

    // Abrir la pantalla principal
    override fun inicioCorrecto(
        usuario: clsUsuarioLoginModelo
    ) {

        val intent = Intent(
            this,
            MainActivity::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)

        finish()
    }

    // Cancelar la petición al cerrar la vista
    override fun onDestroy() {

        presentador.cancelarPeticion()

        super.onDestroy()
    }
}