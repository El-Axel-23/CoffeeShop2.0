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
import com.example.coffeeshop20.Presentador.MadisonPresenter.clsRestablecerPresentador

class restablecer_contrasena : AppCompatActivity(),
    clsRestablecerPresentador.VistaRestablecer,
    View.OnClickListener {

    private lateinit var btnRegresar: ImageButton
    private lateinit var txtCodigoRecuperacion: EditText
    private lateinit var txtErrorCodigo: TextView
    private lateinit var txtNuevaContrasena: EditText
    private lateinit var txtConfirmarNuevaContrasena: EditText
    private lateinit var btnVerNuevaContrasena: ImageButton
    private lateinit var btnVerConfirmarNueva: ImageButton
    private lateinit var btnRestablecerContrasena: Button
    private lateinit var txtSolicitarOtroCodigo: TextView
    private lateinit var txtVolverLogin: TextView

    private lateinit var presentador: clsRestablecerPresentador

    private var contrasenaVisible = false

    private var confirmarVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_restablecer_contrasena)

        // Inicializar el presentador
        presentador = clsRestablecerPresentador(this)

        inicializarComponentes()

        configurarEventos()
    }

    // Obtener los componentes del XML
    private fun inicializarComponentes() {

        btnRegresar = findViewById(R.id.btnRegresar)

        txtCodigoRecuperacion = findViewById(
            R.id.txtCodigoRecuperacion
        )

        txtErrorCodigo = findViewById(
            R.id.txtErrorCodigo
        )

        txtNuevaContrasena = findViewById(
            R.id.txtNuevaContrasena
        )

        txtConfirmarNuevaContrasena = findViewById(
            R.id.txtConfirmarNuevaContrasena
        )

        btnVerNuevaContrasena = findViewById(
            R.id.btnVerNuevaContrasena
        )

        btnVerConfirmarNueva = findViewById(
            R.id.btnVerConfirmarNueva
        )

        btnRestablecerContrasena = findViewById(
            R.id.btnRestablecerContrasena
        )

        txtSolicitarOtroCodigo = findViewById(
            R.id.txtSolicitarOtroCodigo
        )

        txtVolverLogin = findViewById(
            R.id.txtVolverLogin
        )

        // Evitar guardar datos sensibles en el estado de la vista
        txtCodigoRecuperacion.isSaveEnabled = false

        txtNuevaContrasena.isSaveEnabled = false

        txtConfirmarNuevaContrasena.isSaveEnabled = false
    }

    // Configurar los eventos
    private fun configurarEventos() {

        btnRegresar.setOnClickListener(this)

        btnVerNuevaContrasena.setOnClickListener(this)

        btnVerConfirmarNueva.setOnClickListener(this)

        btnRestablecerContrasena.setOnClickListener(this)

        txtSolicitarOtroCodigo.setOnClickListener(this)

        txtVolverLogin.setOnClickListener(this)
    }

    // Eventos de los botones
    override fun onClick(v: View) {

        when (v.id) {

            R.id.btnRegresar -> {

                finish()
            }

            R.id.btnVerNuevaContrasena -> {

                mostrarOcultarContrasena()
            }

            R.id.btnVerConfirmarNueva -> {

                mostrarOcultarConfirmacion()
            }

            R.id.btnRestablecerContrasena -> {

                restablecerContrasena()
            }

            R.id.txtSolicitarOtroCodigo -> {

                solicitarOtroCodigo()
            }

            R.id.txtVolverLogin -> {

                irInicioSesion()
            }
        }
    }

    // Obtener los datos ingresados
    private fun restablecerContrasena() {

        txtErrorCodigo.visibility = View.GONE

        txtNuevaContrasena.error = null

        txtConfirmarNuevaContrasena.error = null

        val codigo =
            txtCodigoRecuperacion.text.toString()

        val nuevaContrasena =
            txtNuevaContrasena.text.toString()

        val confirmarContrasena =
            txtConfirmarNuevaContrasena.text.toString()

        presentador.restablecerContrasena(
            codigo,
            nuevaContrasena,
            confirmarContrasena
        )
    }

    // Mostrar u ocultar la nueva contraseña
    private fun mostrarOcultarContrasena() {

        if (contrasenaVisible) {

            txtNuevaContrasena.transformationMethod =
                PasswordTransformationMethod.getInstance()

            btnVerNuevaContrasena.setImageResource(
                R.drawable.m_login_ic_ojo_cerrado
            )

            btnVerNuevaContrasena.contentDescription =
                getString(R.string.login_mostrar_contrasena)

            contrasenaVisible = false

        } else {

            txtNuevaContrasena.transformationMethod =
                HideReturnsTransformationMethod.getInstance()

            btnVerNuevaContrasena.setImageResource(
                R.drawable.m_login_ic_ojo
            )

            btnVerNuevaContrasena.contentDescription =
                getString(R.string.login_ocultar_contrasena)

            contrasenaVisible = true
        }

        txtNuevaContrasena.setSelection(
            txtNuevaContrasena.text.length
        )
    }

    // Mostrar u ocultar la confirmación
    private fun mostrarOcultarConfirmacion() {

        if (confirmarVisible) {

            txtConfirmarNuevaContrasena.transformationMethod =
                PasswordTransformationMethod.getInstance()

            btnVerConfirmarNueva.setImageResource(
                R.drawable.m_login_ic_ojo_cerrado
            )

            btnVerConfirmarNueva.contentDescription =
                getString(R.string.m_reg_mostrar_confirmar)

            confirmarVisible = false

        } else {

            txtConfirmarNuevaContrasena.transformationMethod =
                HideReturnsTransformationMethod.getInstance()

            btnVerConfirmarNueva.setImageResource(
                R.drawable.m_login_ic_ojo
            )

            btnVerConfirmarNueva.contentDescription =
                getString(R.string.m_reg_ocultar_confirmar)

            confirmarVisible = true
        }

        txtConfirmarNuevaContrasena.setSelection(
            txtConfirmarNuevaContrasena.text.length
        )
    }

    // Mostrar mensajes
    override fun mostrarMensaje(mensaje: String) {

        Toast.makeText(
            this,
            mensaje,
            Toast.LENGTH_LONG
        ).show()
    }

    // Mostrar error en el código
    override fun errorCodigo(mensaje: String) {

        txtErrorCodigo.text = mensaje

        txtErrorCodigo.visibility = View.VISIBLE

        txtCodigoRecuperacion.requestFocus()
    }

    // Mostrar error en la contraseña
    override fun errorContrasena(mensaje: String) {

        txtNuevaContrasena.error = mensaje

        txtNuevaContrasena.requestFocus()
    }

    // Mostrar error en la confirmación
    override fun errorConfirmarContrasena(mensaje: String) {

        txtConfirmarNuevaContrasena.error = mensaje

        txtConfirmarNuevaContrasena.requestFocus()
    }

    // Controlar los componentes durante la petición
    override fun mostrarCargando(cargando: Boolean) {

        btnRestablecerContrasena.isEnabled = !cargando

        txtCodigoRecuperacion.isEnabled = !cargando

        txtNuevaContrasena.isEnabled = !cargando

        txtConfirmarNuevaContrasena.isEnabled = !cargando

        btnVerNuevaContrasena.isEnabled = !cargando

        btnVerConfirmarNueva.isEnabled = !cargando

        txtSolicitarOtroCodigo.isEnabled = !cargando

        txtVolverLogin.isEnabled = !cargando

        btnRegresar.isEnabled = !cargando

        if (cargando) {

            btnRestablecerContrasena.setText(
                R.string.m_res_cargando
            )

        } else {

            btnRestablecerContrasena.setText(
                R.string.m_res_boton
            )
        }
    }

    // Contraseña actualizada correctamente
    override fun restablecimientoCorrecto() {

        txtCodigoRecuperacion.text.clear()

        txtNuevaContrasena.text.clear()

        txtConfirmarNuevaContrasena.text.clear()

        irInicioSesion()
    }

    // Regresar a recuperación de contraseña
    private fun solicitarOtroCodigo() {

        val intent = Intent(
            this,
            recuperar_contrasena::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP

        startActivity(intent)

        finish()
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