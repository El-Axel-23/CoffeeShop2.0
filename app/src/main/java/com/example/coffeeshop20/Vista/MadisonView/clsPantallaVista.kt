package com.example.coffeeshop20.Vista.MadisonView

import android.app.Activity
import android.content.Intent
import android.graphics.Paint
import android.net.Uri
import android.text.InputFilter
import android.text.Spanned
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.OnApplyWindowInsetsListener
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.example.coffeeshop20.R

object clsPantallaVista {

    // Ajustar pantalla a las barras y al teclado
    fun ajustar(vista: Activity) {

        val principal = vista.findViewById<View>(R.id.main)
            ?: vista.findViewById<View>(android.R.id.content)
            ?: return

        ViewCompat.setOnApplyWindowInsetsListener(

            principal,

            object : OnApplyWindowInsetsListener {

                override fun onApplyWindowInsets(
                    v: View,
                    insets: WindowInsetsCompat
                ): WindowInsetsCompat {

                    val espacios = insets.getInsets(
                        WindowInsetsCompat.Type.systemBars() or
                                WindowInsetsCompat.Type.displayCutout() or
                                WindowInsetsCompat.Type.ime()
                    )

                    v.setPadding(
                        espacios.left,
                        espacios.top,
                        espacios.right,
                        espacios.bottom
                    )

                    return WindowInsetsCompat.CONSUMED
                }
            }
        )

        ViewCompat.requestApplyInsets(principal)

        val controlador = WindowCompat.getInsetsController(
            vista.window,
            vista.window.decorView
        )

        controlador.isAppearanceLightStatusBars = true
        controlador.isAppearanceLightNavigationBars = true
    }

    // Permitir únicamente letras y espacios
    fun filtrarNombre(campo: EditText) {

        val letras = Regex("""[\p{L} ]*""")

        val filtro = object : InputFilter {

            override fun filter(
                source: CharSequence,
                start: Int,
                end: Int,
                dest: Spanned,
                dstart: Int,
                dend: Int
            ): CharSequence? {

                val texto = source.subSequence(start, end)

                return if (letras.matches(texto)) {

                    null

                } else {

                    dest.subSequence(dstart, dend)
                }
            }
        }

        // Conservar el límite de caracteres del XML
        campo.filters = campo.filters + filtro
    }

    // Configurar botón de contraseña
    fun configurarContrasena(
        campo: EditText,
        boton: ImageButton
    ) {

        campo.transformationMethod =
            PasswordTransformationMethod.getInstance()

        boton.setImageResource(
            R.drawable.m_login_ic_ojo_cerrado
        )

        boton.contentDescription =
            campo.context.getString(R.string.m_datos_mostrar)

        boton.setOnClickListener(

            object : View.OnClickListener {

                override fun onClick(v: View) {

                    cambiarVisibilidad(campo, boton)
                }
            }
        )
    }

    // Mostrar u ocultar contraseña
    fun cambiarVisibilidad(
        campo: EditText,
        boton: ImageButton
    ) {

        val mostrar =
            campo.transformationMethod is PasswordTransformationMethod

        if (mostrar) {

            campo.transformationMethod =
                HideReturnsTransformationMethod.getInstance()

            boton.setImageResource(
                R.drawable.m_login_ic_ojo
            )

            boton.contentDescription =
                campo.context.getString(R.string.m_datos_ocultar)

        } else {

            campo.transformationMethod =
                PasswordTransformationMethod.getInstance()

            boton.setImageResource(
                R.drawable.m_login_ic_ojo_cerrado
            )

            boton.contentDescription =
                campo.context.getString(R.string.m_datos_mostrar)
        }

        campo.setSelection(campo.text.length)
    }

    // Configurar enlaces legales
    fun configurarDocumentos(
        vista: Activity,
        contenido: View
    ) {

        conectarDocumento(
            vista,
            contenido.findViewById<TextView>(
                R.id.txtDatosTerminos
            ),
            R.string.google_terminos_url
        )

        conectarDocumento(
            vista,
            contenido.findViewById<TextView>(
                R.id.txtDatosPrivacidad
            ),
            R.string.google_privacidad_url
        )
    }

    // Conectar enlace
    private fun conectarDocumento(
        vista: Activity,
        texto: TextView?,
        recursoUrl: Int
    ) {

        if (texto == null) return

        texto.paintFlags =
            texto.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        texto.setOnClickListener(

            object : View.OnClickListener {

                override fun onClick(v: View) {

                    abrirDocumento(
                        vista,
                        vista.getString(recursoUrl)
                    )
                }
            }
        )
    }

    // Abrir documento en el navegador
    private fun abrirDocumento(
        vista: Activity,
        url: String
    ) {

        val direccion = Uri.parse(url)

        if (direccion.scheme != "https" ||
            direccion.host.isNullOrBlank()
        ) {

            Toast.makeText(
                vista,
                "El documento no está configurado.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        try {

            vista.startActivity(
                Intent(Intent.ACTION_VIEW, direccion)
            )

        } catch (e: Exception) {

            Toast.makeText(
                vista,
                "No fue posible abrir el documento.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Bloquear un campo de texto
    fun soloLectura(campo: EditText) {

        campo.keyListener = null
        campo.isFocusable = false
        campo.isCursorVisible = false
        campo.isLongClickable = false
    }

    // Mostrar error de un campo
    fun mostrarError(
        campo: EditText,
        mensaje: String
    ) {

        campo.requestFocus()

        campo.error = mensaje
    }
}