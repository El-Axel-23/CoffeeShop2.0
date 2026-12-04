package com.example.coffeeshop20.Vista.AxelActivity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Modelo.AxelModels.Usuario
import com.example.coffeeshop20.Modelo.MadisonModel.clsDatosCerrarSesion
import com.example.coffeeshop20.Modelo.MadisonModel.clsRespuestaRegistroModelo
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioSesionModelo
import com.example.coffeeshop20.Presentador.AxelPresenter.clsPerfilPresenter
import com.example.coffeeshop20.Redes.RetrofitCliente
import com.example.coffeeshop20.Vista.MadisonView.clsAccesoVista
import com.example.coffeeshop20.Vista.MadisonView.clsPantallaVista
import com.example.coffeeshop20.Vista.MadisonView.clsDireccionVista
import com.example.coffeeshop20.Vista.MadisonView.favoritos
import com.example.coffeeshop20.Vista.MadisonView.iniciar_sesion
import com.example.coffeeshop20.Vista.YeseniaActivity.InicioActivity
import com.example.coffeeshop20.Vista.javi.PedidosActivity
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class clsPerfilActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var progressBar: ProgressBar
    private lateinit var tvError: TextView
    private lateinit var tvIniciales: TextView
    private lateinit var tvNombre: TextView
    private lateinit var tvCorreo: TextView

    private lateinit var presenter: clsPerfilPresenter
    private lateinit var direccionVista: clsDireccionVista

    private var cerrandoSesion = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_perfil)
        clsPantallaVista.ajustar(this)
        inicializarComponentes()
        presenter = clsPerfilPresenter(this)
        direccionVista = clsDireccionVista(
            this,
            object : clsDireccionVista.Eventos {
                override fun sesionExpirada() {
                    this@clsPerfilActivity.sesionExpirada(                    )
                }
            }
        )

        configurarEventos()
        if (clsUsuarioSesionModelo.sesionActiva()) {
            presenter.cargarPerfil()
        } else {
            finish()
        }
    }

    private fun inicializarComponentes() {
        progressBar = findViewById(R.id.progressBar)
        tvError = findViewById(R.id.tvError)
        tvIniciales = findViewById(R.id.tvIniciales)
        tvNombre = findViewById(R.id.tvNombreUsuario)
        tvCorreo = findViewById(R.id.tvCorreoUsuario)
    }

    private fun configurarEventos() {
        clsAccesoVista.conectarBarra(this)
        val botones = intArrayOf(
            R.id.btnAtras,
            R.id.opDatosPersonales,
            R.id.opPedidos,
            R.id.opFavoritos,
            R.id.opUbicacion,
            R.id.opAyuda,
            R.id.opCerrarSesion,
            R.id.tvError
        )

        for (id in botones) {
            findViewById<View>(id).setOnClickListener(this)
        }
    }

    override fun onResume() {
        super.onResume()
        if (!clsUsuarioSesionModelo.sesionActiva()) {
            finish()
        }
    }

    override fun onClick(v: View) {
        if (cerrandoSesion) return
        when (v.id) {
            R.id.btnAtras -> finish()
            R.id.opDatosPersonales -> mostrarDatosPersonales()
            R.id.opPedidos -> clsAccesoVista.abrir(this, PedidosActivity::class.java, true)
            R.id.opFavoritos -> clsAccesoVista.abrir(this, favoritos::class.java, true)
            R.id.opUbicacion -> { startActivity(Intent(this, clsUbicacionActivity::class.java))
            }
            R.id.opAyuda -> {
                startActivity(Intent(this, clsAyudaActivity::class.java))
            }
            R.id.opCerrarSesion -> cerrarSesion()
            R.id.tvError -> presenter.cargarPerfil()
        }
    }
    private fun mostrarDatosPersonales() {
        val usuario = clsUsuarioSesionModelo.obtenerUsuario()
        if (usuario == null) {
            sesionExpirada()
            return
        }
        direccionVista.mostrarDatosPersonales(usuario)
    }

    private fun cerrarSesion() {
        if (cerrandoSesion) return
        cerrandoSesion = true
        findViewById<View>(R.id.opCerrarSesion).isEnabled = false
        direccionVista.cerrar()
        presenter.cancelarPeticiones()
        RetrofitCliente.apiService.cerrarSesion(clsDatosCerrarSesion()).enqueue(
            object : Callback<clsRespuestaRegistroModelo> {
                override fun onResponse(call: Call<clsRespuestaRegistroModelo>, response: Response<clsRespuestaRegistroModelo>) {
                    salir(response.isSuccessful && response.body()?.status == true)
                }
                override fun onFailure(call: Call<clsRespuestaRegistroModelo>, t: Throwable) {
                    salir(false)
                }
            }
        )
    }

    private fun salir(confirmado: Boolean) {
        direccionVista.cerrar()
        presenter.cancelarPeticiones()
        clsUsuarioSesionModelo.cerrarSesion()
        RetrofitCliente.limpiarSesion()
        if (isDestroyed || isFinishing) return
        if (!confirmado) {
            Toast.makeText(this, "Sesión local cerrada; el servidor no confirmó el cierre.", Toast.LENGTH_LONG).show()
        }

        val intent = Intent(this, InicioActivity::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    fun mostrarCargando() {
        progressBar.visibility = View.VISIBLE
        tvError.visibility = View.GONE
    }

    fun ocultarCargando() {
        progressBar.visibility = View.GONE
    }
    fun mostrarPerfil(usuario: Usuario, iniciales: String) {
        tvIniciales.text = iniciales
        tvNombre.text = usuario.nombre_completo
        tvCorreo.text = usuario.correo
        tvError.visibility = View.GONE
    }

    fun mostrarError(mensaje: String) {
        tvError.text = mensaje
        tvError.visibility = View.VISIBLE
    }

    fun sesionExpirada() {
        direccionVista.cerrar()
        presenter.cancelarPeticiones()
        clsUsuarioSesionModelo.cerrarSesion()
        RetrofitCliente.limpiarSesion()
        Toast.makeText(this, "Tu sesión ha expirado. Inicia sesión nuevamente.", Toast.LENGTH_LONG).show()
        val intent = Intent(this, iniciar_sesion::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onDestroy() {
        direccionVista.cerrar()
        presenter.cancelarPeticiones()
        super.onDestroy()
    }
}