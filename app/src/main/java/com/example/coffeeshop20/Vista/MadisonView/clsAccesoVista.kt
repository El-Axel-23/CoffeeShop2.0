package com.example.coffeeshop20.Vista.MadisonView

import android.app.Activity
import android.content.DialogInterface
import android.content.Intent
import android.graphics.Typeface
import android.view.View
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Modelo.MadisonModel.clsUsuarioSesionModelo
import com.example.coffeeshop20.Vista.YeseniaActivity.InicioActivity
import com.example.coffeeshop20.Vista.AxelActivity.clsPerfilActivity
import com.example.coffeeshop20.Vista.javi.MenuActivity
import com.example.coffeeshop20.Vista.javi.CarritoActivity

object clsAccesoVista {

    // Comprobar si el usuario tiene una sesión activa
    fun requerirSesion(vista: Activity): Boolean {

        if (clsUsuarioSesionModelo.sesionActiva()) {
            return true
        }

        AlertDialog.Builder(vista)
            .setTitle("Inicia sesión")
            .setMessage(
                "Necesitas iniciar sesión para usar tu carrito, " +
                        "favoritos y datos personales."
            )
            .setPositiveButton(
                "Iniciar sesión",
                object : DialogInterface.OnClickListener {

                    override fun onClick(
                        dialog: DialogInterface,
                        which: Int
                    ) {

                        val intent = Intent(
                            vista,
                            iniciar_sesion::class.java
                        )

                        intent.putExtra("desde_navegacion", true)

                        vista.startActivity(intent)
                    }
                }
            )
            .setNeutralButton(
                "Crear cuenta",
                object : DialogInterface.OnClickListener {

                    override fun onClick(
                        dialog: DialogInterface,
                        which: Int
                    ) {

                        val intent = Intent(
                            vista,
                            crear_cuenta::class.java
                        )

                        intent.putExtra("desde_navegacion", true)

                        vista.startActivity(intent)
                    }
                }
            )
            .setNegativeButton("Continuar navegando", null)
            .show()

        return false
    }

    // Abrir una pantalla
    fun abrir(
        vista: Activity,
        destino: Class<*>,
        privada: Boolean = false
    ) {

        if (privada && !requerirSesion(vista)) return

        if (vista.javaClass == destino) return

        val intent = Intent(vista, destino)

        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP

        vista.startActivity(intent)
    }

    // Conectar la barra inferior
    fun conectarBarra(vista: Activity) {

        val ids = intArrayOf(
            R.id.navInicio,
            R.id.navMenu,
            R.id.navCarrito,
            R.id.navFavoritos,
            R.id.navPerfil
        )

        val seleccionado = when (vista) {

            is InicioActivity -> R.id.navInicio

            is MenuActivity -> R.id.navMenu

            is CarritoActivity -> R.id.navCarrito

            is favoritos -> R.id.navFavoritos

            is clsPerfilActivity -> R.id.navPerfil

            else -> 0
        }

        for (id in ids) {

            val opcion = vista.findViewById<View>(id)
                    as? LinearLayout ?: continue

            marcarSeleccion(opcion, id == seleccionado)

            opcion.setOnClickListener(
                object : View.OnClickListener {

                    override fun onClick(v: View) {

                        when (v.id) {

                            R.id.navInicio ->
                                abrir(vista, InicioActivity::class.java)

                            R.id.navMenu ->
                                abrir(vista, MenuActivity::class.java)

                            R.id.navCarrito ->
                                abrir(vista, CarritoActivity::class.java, true)

                            R.id.navFavoritos ->
                                abrir(vista, favoritos::class.java, true)

                            R.id.navPerfil ->
                                abrir(vista, clsPerfilActivity::class.java, true)
                        }
                    }
                }
            )
        }
    }

    // Mostrar la opción seleccionada
    private fun marcarSeleccion(
        opcion: LinearLayout,
        seleccionada: Boolean
    ) {

        opcion.isSelected = seleccionada

        val indicador = opcion.getChildAt(0) as? FrameLayout
        val texto = opcion.getChildAt(1) as? TextView

        indicador?.setBackgroundResource(
            if (seleccionada)
                R.drawable.m_fav_bg_nav_activo
            else
                0
        )

        texto?.setTypeface(
            Typeface.DEFAULT,
            if (seleccionada)
                Typeface.BOLD
            else
                Typeface.NORMAL
        )
    }
}