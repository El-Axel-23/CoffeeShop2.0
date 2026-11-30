package com.example.coffeeshop20.Adaptador.YeseniaAdapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.Modelo.YeseniaModelo.ProductoItem
import com.example.coffeeshop20.R

class ProductoAdapter(
    private var items: List<ProductoItem>,
    private val onFavoritoClick: (ProductoItem) -> Unit,
    private val onAgregarClick: (ProductoItem) -> Unit,
    private val onProductoClick: (ProductoItem) -> Unit
) : RecyclerView.Adapter<ProductoAdapter.ProductoViewHolder>() {

    class ProductoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivProducto: ImageView = itemView.findViewById(R.id.ivProducto)
        val ivFavorito: ImageView = itemView.findViewById(R.id.ivFavorito)
        val tvNombreProducto: TextView = itemView.findViewById(R.id.tvNombreProducto)
        val tvDescripcionProducto: TextView = itemView.findViewById(R.id.tvDescripcionProducto)
        val tvPrecio: TextView = itemView.findViewById(R.id.tvPrecio)
        val btnAgregar: FrameLayout = itemView.findViewById(R.id.btnAgregar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto_inicio, parent, false)
        return ProductoViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        val producto = items[position]

        holder.tvNombreProducto.text = producto.nombre
        holder.tvDescripcionProducto.text = producto.descripcion ?: ""
        holder.tvPrecio.text = "$${producto.precio.toInt()}"


        holder.ivProducto.setImageResource(R.drawable.ic_coffee)

        holder.ivFavorito.setImageResource(
            if (producto.esFavorito == 1) R.drawable.m_fav_ic_corazon_lleno
            else R.drawable.ic_favorite_border
        )

        holder.ivFavorito.setOnClickListener {
            producto.esFavorito = if (producto.esFavorito == 1) 0 else 1
            notifyItemChanged(position)
            onFavoritoClick(producto)
        }

        holder.btnAgregar.setOnClickListener {
            onAgregarClick(producto)
        }

        holder.itemView.setOnClickListener {
            onProductoClick(producto)
        }
    }

    override fun getItemCount(): Int = items.size

    fun actualizarLista(nuevaLista: List<ProductoItem>) {
        items = nuevaLista
        notifyDataSetChanged()
    }
}