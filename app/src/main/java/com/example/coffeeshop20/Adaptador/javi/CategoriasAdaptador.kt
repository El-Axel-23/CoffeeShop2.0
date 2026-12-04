package com.example.coffeeshop20.Adaptador.javi

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.Modelo.javi.dataCategoria
import com.example.coffeeshop20.R
import com.google.android.material.card.MaterialCardView

class CategoriasAdaptador(
    private var listaCategorias: List<dataCategoria>,
    private val alSeleccionar: (dataCategoria) -> Unit
) : RecyclerView.Adapter<CategoriasAdaptador.CategoriaViewHolder>() {

    private var seleccionadaId = 0

    class CategoriaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardChip: MaterialCardView = itemView.findViewById(R.id.cardChip)
        val txtChip: TextView = itemView.findViewById(R.id.txtChip)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoriaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_categoria_chip, parent, false)
        return CategoriaViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoriaViewHolder, position: Int) {
        val categoria = listaCategorias[position]
        val contexto = holder.itemView.context
        val activa = categoria.idCategoria == seleccionadaId

        holder.txtChip.text = categoria.nombre
        // Activo: fondo café oscuro con texto blanco. Normal: fondo beige con texto café oscuro
        holder.cardChip.setCardBackgroundColor(
            ContextCompat.getColor(
                contexto,
                if (activa) R.color.menu_chip_activo else R.color.menu_chip_inactivo
            )
        )
        holder.txtChip.setTextColor(
            ContextCompat.getColor(
                contexto,
                if (activa) R.color.menu_texto_claro else R.color.menu_texto_oscuro
            )
        )

        holder.cardChip.setOnClickListener {
            if (categoria.idCategoria != seleccionadaId) {
                seleccionadaId = categoria.idCategoria
                notifyDataSetChanged()
                alSeleccionar(categoria)
            }
        }
    }

    override fun getItemCount(): Int {
        return listaCategorias.size
    }

    fun actualizarLista(nuevaLista: List<dataCategoria>) {
        listaCategorias = nuevaLista
        notifyDataSetChanged()
    }

    // Marca un chip desde fuera (por ejemplo, al buscar se regresa a "Todos")
    fun seleccionar(categoriaId: Int) {
        seleccionadaId = categoriaId
        notifyDataSetChanged()
    }
}
