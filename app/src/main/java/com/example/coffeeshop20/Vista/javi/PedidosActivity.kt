package com.example.coffeeshop20.Vista.javi

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.Adaptador.javi.PedidosAdaptador
import com.example.coffeeshop20.Modelo.javi.dataPedido
import com.example.coffeeshop20.Presentador.javi.clsPedidosPresentador
import com.example.coffeeshop20.R

class PedidosActivity : AppCompatActivity() {

    private lateinit var presenter: clsPedidosPresentador
    private lateinit var rvPedidos: RecyclerView
    private lateinit var layoutVacio: LinearLayout
    private lateinit var bottomNav: LinearLayout
    private lateinit var cardBadgeCarrito: View
    private lateinit var tvBadgeCarrito: TextView
    private lateinit var adaptador: PedidosAdaptador

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pedidos)

        rvPedidos = findViewById(R.id.rvPedidos)
        layoutVacio = findViewById(R.id.layoutVacio)
        bottomNav = findViewById(R.id.bottomNav)
        cardBadgeCarrito = findViewById(R.id.cardBadgeCarrito)
        tvBadgeCarrito = findViewById(R.id.tvBadgeCarrito)

        // Respeta la barra de estado (arriba) y la de navegación (abajo, la lleva la barra inferior)
        val paddingNavBase = bottomNav.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            bottomNav.setPadding(
                bottomNav.paddingLeft,
                bottomNav.paddingTop,
                bottomNav.paddingRight,
                paddingNavBase + systemBars.bottom
            )
            insets
        }

        rvPedidos.layoutManager = LinearLayoutManager(this)
        adaptador = PedidosAdaptador(emptyList())
        rvPedidos.adapter = adaptador

        presenter = clsPedidosPresentador(this)
        configurarListeners()
    }

    // Se recarga cada vez que la pantalla vuelve a verse (así el estado del pedido siempre está al día)
    override fun onResume() {
        super.onResume()
        presenter.cargarPedidos()
    }

    private fun configurarListeners() {
        findViewById<ImageButton>(R.id.btnRegresar).setOnClickListener { finish() }

        // Barra inferior (Perfil es la pestaña activa porque Mis pedidos se abre desde ahí)
        findViewById<View>(R.id.navInicio).setOnClickListener { proximamente("Inicio") }
        findViewById<View>(R.id.navMenu).setOnClickListener { irAMenu() }
        findViewById<View>(R.id.navCarrito).setOnClickListener { startActivity(
            Intent(
                this,
                CarritoActivity::class.java
            )
        ) }
        findViewById<View>(R.id.navFavoritos).setOnClickListener { proximamente("Favoritos") }
        findViewById<View>(R.id.navPerfil).setOnClickListener { /* ya estás en Perfil */ }
    }

    // Regresa al menú que ya estaba abierto (o lo abre si no estaba)
    private fun irAMenu() {
        val intent = Intent(this, MenuActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        startActivity(intent)
    }

    private fun proximamente(pantalla: String) {
        Toast.makeText(this, pantalla + ": próximamente", Toast.LENGTH_SHORT).show()
    }

    // ---------- Métodos que llama el presentador ----------
    fun mostrarPedidos(pedidos: List<dataPedido>) {
        adaptador.actualizarLista(pedidos)
        if (pedidos.isEmpty()) {
            rvPedidos.visibility = View.GONE
            layoutVacio.visibility = View.VISIBLE
        } else {
            layoutVacio.visibility = View.GONE
            rvPedidos.visibility = View.VISIBLE
        }
    }

    // El numerito del carrito en la barra inferior
    fun mostrarContadorCarrito(total: Int) {
        tvBadgeCarrito.text = if (total > 99) "99+" else total.toString()
        cardBadgeCarrito.visibility = if (total > 0) View.VISIBLE else View.GONE
    }

    fun mostrarError(mensaje: String) {
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
    }
}