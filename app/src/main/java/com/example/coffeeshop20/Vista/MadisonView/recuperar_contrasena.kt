package com.example.coffeeshop20.Vista.MadisonView

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Presentador.MadisonPresenter.clsRecuperarPresentador

class recuperar_contrasena : AppCompatActivity(),
    clsRecuperarPresentador.VistaRecuperar,
    View.OnClickListener {

    private lateinit var btnRegresar: ImageButton
    private lateinit var pantallaRecuperar: ScrollView
    private lateinit var pantallaCorreoEnviado: ScrollView
    private lateinit var txtCorreoRecuperar: EditText
    private lateinit var txtErrorCorreo: TextView
    private lateinit var btnEnviarEnlace: Button
    private lateinit var txtVolverLogin: TextView
    private lateinit var btnVolverIniciarSesion: Button
    private lateinit var txtReenviarCorreo: TextView
    private lateinit var btnIngresarCodigo: Button

    private lateinit var presentador: clsRecuperarPresentador

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_recuperar_contrasena)

        // Inicializar el presentador
        presentador = clsRecuperarPresentador(this)

        inicializarComponentes()

        configurarEventos()
    }

    // Obtener los componentes del XML
    private fun inicializarComponentes() {

        btnRegresar = findViewById(R.id.btnRegresar)

        pantallaRecuperar = findViewById(
            R.id.pantallaRecuperar
        )

        pantallaCorreoEnviado = findViewById(
            R.id.pantallaCorreoEnviado
        )

        txtCorreoRecuperar = findViewById(
            R.id.txtCorreoRecuperar
        )

        txtErrorCorreo = findViewById(
            R.id.txtErrorCorreo
        )

        btnEnviarEnlace = findViewById(
            R.id.btnEnviarEnlace
        )

        txtVolverLogin = findViewById(
            R.id.txtVolverLogin
        )

        btnVolverIniciarSesion = findViewById(
            R.id.btnVolverIniciarSesion
        )

        txtReenviarCorreo = findViewById(
            R.id.txtReenviarCorreo
        )

        btnIngresarCodigo = findViewById(R.id.btnIngresarCodigo)
    }

    // Configurar los eventos
    private fun configurarEventos() {

        btnRegresar.setOnClickListener(this)

        btnEnviarEnlace.setOnClickListener(this)

        txtVolverLogin.setOnClickListener(this)

        btnVolverIniciarSesion.setOnClickListener(this)

        txtReenviarCorreo.setOnClickListener(this)
        btnIngresarCodigo.setOnClickListener(this)
    }

    // Eventos de los botones
    override fun onClick(v: View) {

        when (v.id) {

            R.id.btnRegresar -> {

                finish()
            }

            R.id.btnEnviarEnlace -> {

                recuperarContrasena()
            }

            R.id.txtVolverLogin -> {

                irInicioSesion()
            }

            R.id.btnVolverIniciarSesion -> {

                irInicioSesion()
            }

            R.id.txtReenviarCorreo -> {

                presentador.reenviarCodigo()
            }

            R.id.btnIngresarCodigo -> {

                val intent = Intent(
                    this,
                    restablecer_contrasena::class.java
                )

                startActivity(intent)
            }
        }
    }

    // Obtener el correo ingresado
    private fun recuperarContrasena() {

        txtErrorCorreo.visibility = View.GONE

        val correo = txtCorreoRecuperar.text.toString()

        presentador.recuperarContrasena(correo)
    }

    // Mostrar mensajes
    override fun mostrarMensaje(mensaje: String) {

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()
    }

    // Mostrar error del correo
    override fun errorCorreo(mensaje: String) {

        txtErrorCorreo.text = mensaje

        txtErrorCorreo.visibility = View.VISIBLE

        txtCorreoRecuperar.requestFocus()
    }

    // Controlar los botones durante la petición
    override fun mostrarCargando(cargando: Boolean) {

        btnEnviarEnlace.isEnabled = !cargando

        txtCorreoRecuperar.isEnabled = !cargando

        txtReenviarCorreo.isEnabled = !cargando

        if (cargando) {

            btnEnviarEnlace.setText(
                R.string.m_rec_enviando
            )

            txtReenviarCorreo.setText(
                R.string.m_rec_reenviando
            )

        } else {

            btnEnviarEnlace.setText(
                R.string.m_rec_enviar_enlace
            )

            txtReenviarCorreo.setText(
                R.string.m_rec_reenviar
            )
        }
    }

    // Mostrar la confirmación de solicitud
    override fun mostrarCorreoEnviado() {

        pantallaRecuperar.visibility = View.GONE

        pantallaCorreoEnviado.visibility = View.VISIBLE

        txtErrorCorreo.visibility = View.GONE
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