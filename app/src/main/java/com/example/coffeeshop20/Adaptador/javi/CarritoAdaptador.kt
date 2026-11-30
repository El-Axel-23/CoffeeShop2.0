package com.example.coffeeshop20.Adaptador.javi

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.coffeeshop20.Modelo.javi.dataCarritoItem
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Redes.Formato
import com.example.coffeeshop20.Redes.RetrofitCliente

class CarritoAdaptador(
    private var listaItems: List<dataCarritoItem>
) : RecyclerView.Adapter<CarritoAdaptador.ItemViewHolder>() {

    class ItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgProducto: ImageView = itemView.findViewById(R.id.imgProducto)
        val tvNombre: TextView = itemView.findViewById(R.id.tvNombre)
        val tvOpciones: TextView = itemView.findViewById(R.id.tvOpciones)
        val tvPrecio: TextView = itemView.findViewById(R.id.tvPrecio)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ItemViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_carrito, parent, false)
        return ItemViewHolder(view)
    }
    override fun onBindViewHolder(holder: ItemViewHolder, position: Int) {
        val item = listaItems[position]
        holder.tvNombre.text = item.cantidad.toString() + " " + item.nombre

        if (item.opciones.isEmpty()) {
            holder.tvOpciones.visibility = View.GONE
        } else {
            holder.tvOpciones.visibility = View.VISIBLE
            holder.tvOpciones.text = "(" + item.opciones + ")"
        }
        holder.tvPrecio.text = Formato.precio(item.precioTotal)
        Glide.with(holder.itemView.context)
            .load(RetrofitCliente.BASE_URL + item.imagenUrl)
            .centerCrop()
            .placeholder(R.drawable.placeholder_producto)
            .error(R.drawable.placeholder_producto)
            .into(holder.imgProducto)
    }
    override fun getItemCount(): Int {
        return listaItems.size
    }
    fun actualizarLista(nuevaLista: List<dataCarritoItem>) {
        listaItems = nuevaLista
        notifyDataSetChanged()
    }
}