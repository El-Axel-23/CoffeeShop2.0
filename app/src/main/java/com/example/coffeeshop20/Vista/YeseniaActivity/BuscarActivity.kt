package com.example.coffeeshop20.Vista.YeseniaActivity

import android.content.Intent
import android.os.Bundle
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.coffeeshop20.Presentador.YeseniaPresenter.BuscarPresenter
import com.example.coffeeshop20.Vista.javi.BusquedaActivity
import com.example.coffeeshop20.Vista.javi.MenuActivity

class BuscarActivity : AppCompatActivity() {

    private lateinit var presenter: BuscarPresenter

    // Recibir el resultado del buscador compartido
    private val lanzadorBusqueda = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
        object : ActivityResultCallback<ActivityResult> {

            override fun onActivityResult(resultado: ActivityResult) {

                if (resultado.resultCode == RESULT_OK) {

                    val termino = resultado.data
                        ?.getStringExtra(BusquedaActivity.EXTRA_TERMINO)
                        .orEmpty()

                    abrirMenu(termino)

                } else {

                    finish()
                }
            }
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        presenter = BuscarPresenter(this)

        if (savedInstanceState == null) {

            val termino = intent.getStringExtra(
                BusquedaActivity.EXTRA_TERMINO
            ).orEmpty()

            presenter.buscar(termino)
        }
    }

    // Abrir el buscador compartido
    fun abrirBuscador(termino: String) {

        val intent = Intent(
            this,
            BusquedaActivity::class.java
        )

        intent.putExtra(
            BusquedaActivity.EXTRA_TERMINO,
            termino
        )

        lanzadorBusqueda.launch(intent)
    }

    // Mostrar la búsqueda confirmada en Menú
    private fun abrirMenu(termino: String) {

        val intent = Intent(
            this,
            MenuActivity::class.java
        )

        intent.putExtra(
            BusquedaActivity.EXTRA_TERMINO,
            termino
        )

        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or
                Intent.FLAG_ACTIVITY_SINGLE_TOP

        startActivity(intent)

        finish()
    }
}