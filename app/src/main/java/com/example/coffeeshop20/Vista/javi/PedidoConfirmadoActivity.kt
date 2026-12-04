package com.example.coffeeshop20.Vista.javi

import com.example.coffeeshop20.Vista.YeseniaActivity.InicioActivity
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Redes.Formato

class PedidoConfirmadoActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_ID_PEDIDO = "id_pedido"
        const val EXTRA_TIPO_ENTREGA = "tipo_entrega"
        const val EXTRA_TOTAL = "total"
        const val EXTRA_LINEAS = "lineas"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pedido_confirmado)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val tipoEntrega = intent.getStringExtra(EXTRA_TIPO_ENTREGA) ?: "en_cafeteria"
        val total = intent.getDoubleExtra(EXTRA_TOTAL, 0.0)
        val lineas = intent.getStringArrayListExtra(EXTRA_LINEAS) ?: arrayListOf()

        // El mensaje cambia según cómo se entrega el pedido
        findViewById<TextView>(R.id.tvMensajeConfirmacion).setText(
            if (tipoEntrega == "domicilio") R.string.confirmado_domicilio else R.string.confirmado_cafeteria
        )

        val contenedor = findViewById<LinearLayout>(R.id.contenedorLineas)
        val inflater = LayoutInflater.from(this)
        for (linea in lineas) {
            val fila = inflater.inflate(R.layout.item_linea_pedido, contenedor, false) as TextView
            fila.text = linea
            contenedor.addView(fila)
        }

        findViewById<TextView>(R.id.tvTotalConfirmado).text =
            getString(R.string.confirmado_total, Formato.precio(total))

        findViewById<View>(R.id.btnVolverInicio).setOnClickListener {
            // Cuando exista la pantalla de Inicio, cambia MenuActivity por ella
            val intentInicio = Intent(this, InicioActivity::class.java)
            intentInicio.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intentInicio)
            finish()
        }
    }
}