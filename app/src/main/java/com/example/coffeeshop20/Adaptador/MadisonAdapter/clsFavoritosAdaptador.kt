package com.example.coffeeshop20.Adaptador.MadisonAdapter

import com.example.coffeeshop20.Redes.Imagenes
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Modelo.MadisonModel.clsProductoFavoritoModelo
import java.net.URI
import java.text.NumberFormat
import java.util.Locale

class clsFavoritosAdaptador(private val evento: EventoFavorito) : RecyclerView.Adapter<clsFavoritosAdaptador.FavoritoViewHolder>() {
    private val favoritos = ArrayList<clsProductoFavoritoModelo>()
    private val moneda = NumberFormat.getCurrencyInstance(Locale("es", "MX"))
    interface EventoFavorito {
        fun eliminarFavorito(idProducto: Int)
        fun abrirProducto(idProducto: Int)
    }
    // Obtener componentes
    inner class FavoritoViewHolder(vista: View) : RecyclerView.ViewHolder(vista), View.OnClickListener {
        val imagen: ImageView = vista.findViewById(R.id.imgProductoFavorito)
        val nombre: TextView = vista.findViewById(R.id.txtNombreFavorito)
        val descripcion: TextView = vista.findViewById(R.id.txtDescripcionProductoFavorito)
        val precio: TextView = vista.findViewById(R.id.txtPrecioFavorito)
        val disponibilidad: TextView = vista.findViewById(R.id.txtDisponibilidadFavorito)
        val btnEliminar: ImageButton = vista.findViewById(R.id.btnEliminarFavorito)

        init {
            btnEliminar.setOnClickListener(this)
            itemView.setOnClickListener(this)
        }

        override fun onClick(v: View) {
            val posicion = bindingAdapterPosition

            if (posicion != RecyclerView.NO_POSITION) {
                if (v.id == R.id.btnEliminarFavorito) evento.eliminarFavorito(favoritos[posicion].id_producto)
                else evento.abrirProducto(favoritos[posicion].id_producto)
            }
        }
    }

    // Crear diseño del producto
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FavoritoViewHolder {
        val vista = LayoutInflater.from(parent.context).inflate(R.layout.item_favorito, parent, false)
        return FavoritoViewHolder(vista)
    }
    // Mostrar datos del producto
    override fun onBindViewHolder(holder: FavoritoViewHolder, position: Int) {
        val producto = favoritos[position]
        holder.nombre.text = producto.nombre
        holder.descripcion.text = producto.descripcion.orEmpty()
        holder.precio.text = moneda.format(producto.precio)
        holder.disponibilidad.visibility =
            if (producto.disponible == 1) View.GONE else View.VISIBLE
        // Cargar imagen
        Imagenes.cargar(holder.imagen, producto.imagen_url)
    }
    // Obtener cantidad de productos
    override fun getItemCount(): Int {
        return favoritos.size
    }
    // Actualizar productos
    fun actualizarFavoritos(lista: List<clsProductoFavoritoModelo>) {
        favoritos.clear()
        favoritos.addAll(lista)
        notifyDataSetChanged()
    }
}