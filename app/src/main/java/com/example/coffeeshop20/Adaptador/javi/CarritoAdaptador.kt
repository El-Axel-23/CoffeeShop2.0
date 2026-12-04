package com.example.coffeeshop20.Adaptador.javi

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.Modelo.javi.dataCarritoItem
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Redes.Formato
import com.example.coffeeshop20.Redes.Imagenes

class CarritoAdaptador(
    private var listaItems: List<dataCarritoItem>,
    private val eventos: Eventos
) : RecyclerView.Adapter<CarritoAdaptador.ItemViewHolder>() {

    // Evento para eliminar un producto
    interface Eventos {

        fun eliminarProducto(item: dataCarritoItem)
    }

    private var eliminando = false

    class ItemViewHolder(
        itemView: View
    ) : RecyclerView.ViewHolder(itemView) {

        val imgProducto: ImageView =
            itemView.findViewById(R.id.imgProducto)

        val tvNombre: TextView =
            itemView.findViewById(R.id.tvNombre)

        val tvOpciones: TextView =
            itemView.findViewById(R.id.tvOpciones)

        val tvPrecio: TextView =
            itemView.findViewById(R.id.tvPrecio)

        val btnEliminar: View =
            itemView.findViewById(R.id.btnEliminarProducto)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ItemViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_carrito, parent, false)

        return ItemViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ItemViewHolder,
        position: Int
    ) {

        val item = listaItems[position]

        // Mostrar cantidad y nombre
        holder.tvNombre.text =
            item.cantidad.toString() + " " + item.nombre

        // Mostrar personalizaciones
        if (item.opciones.isEmpty()) {

            holder.tvOpciones.visibility = View.GONE

        } else {

            holder.tvOpciones.visibility = View.VISIBLE

            holder.tvOpciones.text =
                "(" + item.opciones + ")"
        }

        // Mostrar precio e imagen
        holder.tvPrecio.text =
            Formato.precio(item.precioTotal)

        Imagenes.cargar(
            holder.imgProducto,
            item.imagenUrl
        )

        // Controlar botón de eliminar
        holder.btnEliminar.isEnabled = !eliminando

        holder.btnEliminar.contentDescription =
            holder.itemView.context.getString(
                R.string.m_carrito_eliminar_producto,
                item.nombre
            )

        holder.btnEliminar.setOnClickListener(

            object : View.OnClickListener {

                override fun onClick(v: View) {

                    val posicion = holder.bindingAdapterPosition

                    if (!eliminando &&
                        posicion != RecyclerView.NO_POSITION &&
                        posicion in listaItems.indices
                    ) {

                        eventos.eliminarProducto(
                            listaItems[posicion]
                        )
                    }
                }
            }
        )
    }

    override fun getItemCount(): Int {

        return listaItems.size
    }

    // Actualizar productos del carrito
    fun actualizarLista(
        nuevaLista: List<dataCarritoItem>
    ) {

        listaItems = nuevaLista

        notifyDataSetChanged()
    }

    // Bloquear botones durante la eliminación
    fun bloquearEliminacion(estado: Boolean) {

        eliminando = estado

        notifyDataSetChanged()
    }
}