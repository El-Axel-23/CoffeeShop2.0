package com.example.coffeeshop20.Vista.MadisonView

import android.content.Intent
import android.graphics.Paint
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioLoginModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioSesionModelo
import com.example.coffeeshop20.Presentador.MadisonPresenter.clsLoginPresentador
import com.example.coffeeshop20.Vista.YeseniaActivity.InicioActivity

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
    private lateinit var btnInvitado: View

    private lateinit var presentador: clsLoginPresentador
    private lateinit var google: clsGoogleVista

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContentView(R.layout.activity_iniciar_sesion)

        clsPantallaVista.ajustar(this)

        presentador = clsLoginPresentador(this)

        google = clsGoogleVista(this, presentador)

        inicializarComponentes()

        configurarEventos()
    }

    // Inicializar componentes
    private fun inicializarComponentes() {

        txtCorreo = findViewById(R.id.txtCorreo)
        txtContrasena = findViewById(R.id.txtContrasena)
        btnVerContrasena = findViewById(R.id.btnVerContrasena)
        btnIniciarSesion = findViewById(R.id.btnIniciarSesion)
        txtOlvidasteContrasena = findViewById(R.id.txtOlvidasteContrasena)
        txtRegistrate = findViewById(R.id.txtRegistrate)
        btnGoogle = findViewById(R.id.btnGoogle)
        btnInvitado = findViewById(R.id.btnInvitado)
    }

    // Configurar eventos
    private fun configurarEventos() {

        clsPantallaVista.configurarContrasena(
            txtContrasena,
            btnVerContrasena
        )

        txtRegistrate.paintFlags =
            txtRegistrate.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        txtOlvidasteContrasena.paintFlags =
            txtOlvidasteContrasena.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        for (componente in arrayOf(
            btnIniciarSesion,
            txtOlvidasteContrasena,
            txtRegistrate,
            btnGoogle,
            btnInvitado
        )) {

            componente.setOnClickListener(this)
        }
    }

    override fun onClick(v: View) {

        when (v.id) {

            R.id.btnIniciarSesion -> iniciarSesion()

            R.id.btnGoogle -> google.iniciar()

            R.id.btnInvitado -> {

                if (!intent.getBooleanExtra(
                        "desde_navegacion",
                        false
                    )
                ) {

                    clsAccesoVista.abrir(
                        this,
                        InicioActivity::class.java
                    )
                }

                finish()
            }

            R.id.txtOlvidasteContrasena -> {

                startActivity(
                    Intent(
                        this,
                        recuperar_contrasena::class.java
                    )
                )
            }

            R.id.txtRegistrate -> {

                val registro = Intent(
                    this,
                    crear_cuenta::class.java
                )

                registro.putExtra(
                    "desde_navegacion",
                    intent.getBooleanExtra(
                        "desde_navegacion",
                        false
                    )
                )

                startActivity(registro)
            }
        }
    }

    // Iniciar sesión tradicional
    private fun iniciarSesion() {

        txtCorreo.error = null
        txtContrasena.error = null

        presentador.iniciarSesion(
            txtCorreo.text.toString(),
            txtContrasena.text.toString()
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

    override fun errorCorreo(mensaje: String) {

        clsPantallaVista.mostrarError(
            txtCorreo,
            mensaje
        )
    }

    override fun errorContrasena(mensaje: String) {

        clsPantallaVista.mostrarError(
            txtContrasena,
            mensaje
        )
    }

    // Controlar componentes durante la petición
    override fun mostrarCargando(cargando: Boolean) {

        for (componente in arrayOf(
            btnIniciarSesion,
            btnGoogle,
            txtRegistrate,
            txtOlvidasteContrasena,
            txtCorreo,
            txtContrasena,
            btnVerContrasena,
            btnInvitado
        )) {

            componente.isEnabled = !cargando
        }

        btnIniciarSesion.text = if (cargando) {

            "Iniciando sesión..."

        } else {

            getString(R.string.login_iniciar_sesion)
        }

        // Controlar formulario de Google
        google.mostrarCargando(cargando)
    }

    // Guardar usuario autenticado
    override fun inicioCorrecto(
        usuario: clsUsuarioLoginModelo
    ) {

        google.cerrarFormulario()

        txtContrasena.text.clear()

        clsUsuarioSesionModelo.guardar(usuario)

        // Regresar a la pantalla anterior
        if (intent.getBooleanExtra(
                "desde_navegacion",
                false
            )
        ) {

            finish()

            return
        }

        // Abrir pantalla principal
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

    // Cancelar peticiones
    override fun onDestroy() {

        google.cancelar()

        super.onDestroy()
    }
}