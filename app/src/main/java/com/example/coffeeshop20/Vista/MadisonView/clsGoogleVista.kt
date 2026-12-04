package com.example.coffeeshop20.Vista.MadisonView

import android.app.Activity
import android.os.CancellationSignal
import android.view.View
import android.view.WindowManager
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.credentials.CredentialManagerCallback
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetCredentialResponse
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Modelo.MadisonModel.clsGoogleModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsLoginModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsPerfilGoogleModelo
import com.example.coffeeshop20.Presentador.MadisonPresenter.clsLoginPresentador
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential

class clsGoogleVista(
    private val vista: Activity,
    private val presentador: clsLoginPresentador
) {

    private var cancelacion: CancellationSignal? = null
    private var dialogoDatos: AlertDialog? = null

    // Iniciar autenticación con Google
    fun iniciar() {

        cancelar()

        val signal = CancellationSignal()
        cancelacion = signal

        presentador.prepararGoogle()

        presentador.solicitarNonceGoogle(
            object : clsLoginModelo.RespuestaNonce {

                override fun nonceCorrecto(nonce: String) {

                    if (estaActiva(signal)) {
                        abrirGoogle(nonce, signal)
                    }
                }

                override fun nonceIncorrecto(mensaje: String) {

                    if (estaActiva(signal)) {
                        presentador.loginIncorrecto(mensaje)
                    }
                }
            }
        )
    }

    // Comprobar que la pantalla siga activa
    private fun estaActiva(signal: CancellationSignal): Boolean {

        return !signal.isCanceled &&
                !vista.isDestroyed &&
                !vista.isFinishing
    }

    // Abrir selector de cuentas
    private fun abrirGoogle(
        nonce: String,
        signal: CancellationSignal
    ) {

        try {

            val opcion = GetSignInWithGoogleOption.Builder(
                vista.getString(R.string.google_client_id)
            )
                .setNonce(nonce)
                .build()

            val solicitud = GetCredentialRequest.Builder()
                .addCredentialOption(opcion)
                .build()

            CredentialManager.create(vista).getCredentialAsync(
                vista,
                solicitud,
                signal,
                ContextCompat.getMainExecutor(vista),

                object : CredentialManagerCallback<
                        GetCredentialResponse,
                        GetCredentialException> {

                    override fun onResult(
                        result: GetCredentialResponse
                    ) {

                        if (estaActiva(signal)) {
                            obtenerToken(result, signal)
                        }
                    }

                    override fun onError(
                        e: GetCredentialException
                    ) {

                        if (!estaActiva(signal)) return

                        val mensaje =
                            if (e is GetCredentialCancellationException)
                                "Inicio con Google cancelado."
                            else
                                "No fue posible acceder con Google."

                        presentador.loginIncorrecto(mensaje)
                    }
                }
            )

        } catch (e: Exception) {

            if (estaActiva(signal)) {

                presentador.loginIncorrecto(
                    "No fue posible abrir Google."
                )
            }
        }
    }

    // Obtener token de identidad
    private fun obtenerToken(
        resultado: GetCredentialResponse,
        signal: CancellationSignal
    ) {

        val credencial = resultado.credential

        if (credencial !is CustomCredential ||
            credencial.type !=
            GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {

            presentador.loginIncorrecto(
                "La credencial de Google no es válida."
            )

            return
        }

        try {

            val token = GoogleIdTokenCredential.createFrom(
                credencial.data
            ).idToken

            presentador.iniciarGoogle(
                clsGoogleModelo(id_token = token),

                object : clsLoginModelo.RespuestaTerminos {

                    override fun solicitarTerminos(
                        perfil: clsPerfilGoogleModelo
                    ) {

                        if (estaActiva(signal)) {

                            mostrarDatosPersonales(
                                token,
                                perfil,
                                signal
                            )
                        }
                    }
                }
            )

        } catch (e: Exception) {

            presentador.loginIncorrecto(
                "No se pudo procesar la credencial de Google."
            )
        }
    }

    // Mostrar formulario de datos personales
    private fun mostrarDatosPersonales(
        token: String,
        perfil: clsPerfilGoogleModelo,
        signal: CancellationSignal
    ) {

        val contenido = vista.layoutInflater.inflate(
            R.layout.m_layout_datos_personales,
            null
        )

        // Inicializar campos
        val txtNombre = contenido.findViewById<EditText>(
            R.id.txtDatosNombre
        )

        val txtCorreo = contenido.findViewById<EditText>(
            R.id.txtDatosCorreo
        )

        val txtTelefono = contenido.findViewById<EditText>(
            R.id.txtDatosTelefono
        )

        val txtDireccion = contenido.findViewById<EditText>(
            R.id.txtDatosDireccion
        )

        val txtReferencias = contenido.findViewById<EditText>(
            R.id.txtDatosReferencias
        )

        val txtContrasena = contenido.findViewById<EditText>(
            R.id.txtDatosContrasena
        )

        val txtConfirmar = contenido.findViewById<EditText>(
            R.id.txtDatosConfirmar
        )

        val chkTerminos = contenido.findViewById<CheckBox>(
            R.id.chkDatosTerminos
        )

        val chkPrivacidad = contenido.findViewById<CheckBox>(
            R.id.chkDatosPrivacidad
        )

        // Cargar datos recibidos del servidor
        txtNombre.setText(perfil.nombre_completo)
        txtCorreo.setText(perfil.correo)
        txtTelefono.setText(perfil.telefono)
        txtDireccion.setText(perfil.direccion)
        txtReferencias.setText(perfil.referencias)

        // Configurar campos
        clsPantallaVista.soloLectura(txtCorreo)

        clsPantallaVista.filtrarNombre(txtNombre)

        clsPantallaVista.configurarContrasena(
            txtContrasena,
            contenido.findViewById<ImageButton>(
                R.id.btnDatosVerContrasena
            )
        )

        clsPantallaVista.configurarContrasena(
            txtConfirmar,
            contenido.findViewById<ImageButton>(
                R.id.btnDatosVerConfirmar
            )
        )

        clsPantallaVista.configurarDocumentos(vista, contenido)

        // Mostrar únicamente grupos necesarios
        contenido.findViewById<View>(
            R.id.grupoDatosContrasena
        ).visibility = if (perfil.requiere_contrasena)
            View.VISIBLE else View.GONE

        contenido.findViewById<View>(
            R.id.grupoDatosTerminos
        ).visibility = if (perfil.requiere_terminos)
            View.VISIBLE else View.GONE

        // Crear diálogo
        val dialogo = AlertDialog.Builder(vista)
            .setView(contenido)
            .setCancelable(false)
            .create()

        dialogoDatos = dialogo

        // Guardar datos
        contenido.findViewById<View>(
            R.id.btnDatosGuardar
        ).setOnClickListener(

            object : View.OnClickListener {

                override fun onClick(v: View) {

                    if (!estaActiva(signal)) return

                    // Limpiar errores anteriores
                    for (campo in arrayOf(
                        txtNombre,
                        txtTelefono,
                        txtDireccion,
                        txtReferencias,
                        txtContrasena,
                        txtConfirmar
                    )) {

                        campo.error = null
                    }

                    chkTerminos.error = null
                    chkPrivacidad.error = null

                    // Obtener información ingresada
                    val datos = clsGoogleModelo(
                        id_token = token,
                        accion = "completar",
                        nombre_completo = txtNombre.text.toString(),
                        telefono = txtTelefono.text.toString(),
                        direccion = txtDireccion.text.toString(),
                        referencias = txtReferencias.text.toString(),
                        contrasena = txtContrasena.text.toString(),
                        confirmar_contrasena = txtConfirmar.text.toString(),
                        acepto_terminos = chkTerminos.isChecked,
                        leyo_privacidad = chkPrivacidad.isChecked
                    )

                    // Validar datos y enviarlos
                    val error = presentador.completarGoogle(
                        datos,
                        perfil
                    )

                    if (error != null) {
                        mostrarError(contenido, error)
                    }

                    // El diálogo se cerrará al confirmar el servidor
                }
            }
        )

        // Cancelar registro
        contenido.findViewById<View>(
            R.id.btnDatosCancelar
        ).setOnClickListener(

            object : View.OnClickListener {

                override fun onClick(v: View) {

                    cancelar()

                    presentador.loginIncorrecto(
                        "Registro cancelado."
                    )
                }
            }
        )

        dialogo.show()

        dialogo.window?.setSoftInputMode(
            WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or
                    WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN
        )
    }

    // Mostrar error en el campo correspondiente
    private fun mostrarError(
        contenido: View,
        error: clsLoginPresentador.ErrorGoogle
    ) {

        val idCampo = when (error.campo) {

            clsLoginPresentador.CampoGoogle.NOMBRE ->
                R.id.txtDatosNombre

            clsLoginPresentador.CampoGoogle.TELEFONO ->
                R.id.txtDatosTelefono

            clsLoginPresentador.CampoGoogle.DIRECCION ->
                R.id.txtDatosDireccion

            clsLoginPresentador.CampoGoogle.REFERENCIAS ->
                R.id.txtDatosReferencias

            clsLoginPresentador.CampoGoogle.CONTRASENA ->
                R.id.txtDatosContrasena

            clsLoginPresentador.CampoGoogle.CONFIRMACION ->
                R.id.txtDatosConfirmar

            clsLoginPresentador.CampoGoogle.TERMINOS ->
                R.id.chkDatosTerminos

            clsLoginPresentador.CampoGoogle.PRIVACIDAD ->
                R.id.chkDatosPrivacidad

            clsLoginPresentador.CampoGoogle.GENERAL -> {

                Toast.makeText(
                    vista,
                    error.mensaje,
                    Toast.LENGTH_SHORT
                ).show()

                return
            }
        }

        val campo = contenido.findViewById<
                android.widget.TextView>(idCampo)

        campo.requestFocus()
        campo.error = error.mensaje
    }

    // Bloquear formulario mientras se guardan datos
    fun mostrarCargando(cargando: Boolean) {

        val dialogo = dialogoDatos ?: return

        val componentes = intArrayOf(
            R.id.txtDatosNombre,
            R.id.txtDatosTelefono,
            R.id.txtDatosDireccion,
            R.id.txtDatosReferencias,
            R.id.txtDatosContrasena,
            R.id.txtDatosConfirmar,
            R.id.btnDatosVerContrasena,
            R.id.btnDatosVerConfirmar,
            R.id.chkDatosTerminos,
            R.id.chkDatosPrivacidad,
            R.id.btnDatosGuardar,
            R.id.btnDatosCancelar,
            R.id.txtDatosTerminos,
            R.id.txtDatosPrivacidad
        )

        for (id in componentes) {

            dialogo.findViewById<View>(id)?.isEnabled =
                !cargando
        }

        dialogo.findViewById<android.widget.TextView>(
            R.id.btnDatosGuardar
        )?.text = if (cargando)
            "Guardando datos..."
        else
            vista.getString(R.string.m_datos_guardar)
    }

    // Cerrar formulario después de guardar
    fun cerrarFormulario() {

        val dialogo = dialogoDatos ?: return

        dialogo.findViewById<EditText>(
            R.id.txtDatosContrasena
        )?.text?.clear()

        dialogo.findViewById<EditText>(
            R.id.txtDatosConfirmar
        )?.text?.clear()

        dialogo.dismiss()

        dialogoDatos = null
    }

    // Cancelar autenticación
    fun cancelar() {

        cancelacion?.cancel()
        cancelacion = null

        presentador.cancelarPeticion()

        cerrarFormulario()
    }
}