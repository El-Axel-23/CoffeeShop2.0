package com.example.coffeeshop20.Adaptador.javi

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.coffeeshop20.Modelo.javi.dataProducto
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Redes.Formato
import com.example.coffeeshop20.Redes.RetrofitCliente
import kotlin.collections.indexOfFirst

class ProductosAdaptador(
    private var listaProductos: List<dataProducto>,
    private val alAbrir: (dataProducto) -> Unit,
    private val alFavorito: (dataProducto) -> Unit
) : RecyclerView.Adapter<ProductosAdaptador.ProductoViewHolder>() {

    class ProductoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgProducto: ImageView = itemView.findViewById(R.id.imgProducto)
        val btnFavorito: View = itemView.findViewById(R.id.btnFavorito)
        val imgFavorito: ImageView = itemView.findViewById(R.id.imgFavorito)
        val txtNombre: TextView = itemView.findViewById(R.id.txtNombre)
        val txtDescripcion: TextView = itemView.findViewById(R.id.txtDescripcion)
        val txtPrecio: TextView = itemView.findViewById(R.id.txtPrecio)
        val btnAgregar: View = itemView.findViewById(R.id.btnAgregar)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_producto, parent, false)
        return ProductoViewHolder(view)
    }
    override fun onBindViewHolder(holder: ProductoViewHolder, position: Int) {
        val producto = listaProductos[position]

        holder.txtNombre.text = producto.nombre
        holder.txtDescripcion.text = producto.descripcion ?: ""
        holder.txtPrecio.text = Formato.precio(producto.precio)

        holder.imgFavorito.setImageResource(
            if (producto.esFavorito) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_border
        )
        Glide.with(holder.itemView.context)
            .load(RetrofitCliente.BASE_URL + producto.imagenUrl)
            .centerCrop()
            .placeholder(R.drawable.placeholder_producto)
            .error(R.drawable.placeholder_producto)
            .into(holder.imgProducto)

        holder.itemView.setOnClickListener { alAbrir(producto) }
        holder.btnAgregar.setOnClickListener { alAbrir(producto) }
        holder.btnFavorito.setOnClickListener { alFavorito(producto) }
    }
    override fun getItemCount(): Int {
        return listaProductos.size
    }
    fun actualizarLista(nuevaLista: List<dataProducto>) {
        listaProductos = nuevaLista
        notifyDataSetChanged()
    }
    fun actualizarFavorito(idProducto: Int, esFavorito: Boolean) {
        val posicion = listaProductos.indexOfFirst { it.idProducto == idProducto }
        if (posicion >= 0) {
            listaProductos[posicion].esFavorito = esFavorito
            notifyItemChanged(posicion)
        }
    }
}