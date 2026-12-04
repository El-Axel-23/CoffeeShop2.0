package com.example.coffeeshop20.Adaptador.javi

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.Modelo.javi.dataPedido
import com.example.coffeeshop20.R
import com.example.coffeeshop20.Redes.Formato
import com.google.android.material.card.MaterialCardView

class PedidosAdaptador(
    private var listaPedidos: List<dataPedido>
) : RecyclerView.Adapter<PedidosAdaptador.PedidoViewHolder>() {

    class PedidoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvNumeroPedido: TextView = itemView.findViewById(R.id.tvNumeroPedido)
        val tvProductosPedido: TextView = itemView.findViewById(R.id.tvProductosPedido)
        val tvTotalPedido: TextView = itemView.findViewById(R.id.tvTotalPedido)
        val estadoPedido: MaterialCardView = itemView.findViewById(R.id.estadoPedido)
        val tvEstadoPedido: TextView = itemView.findViewById(R.id.tvEstadoPedido)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PedidoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_pedido, parent, false)
        return PedidoViewHolder(view)
    }

    override fun onBindViewHolder(holder: PedidoViewHolder, position: Int) {
        val pedido = listaPedidos[position]
        val contexto = holder.itemView.context

        holder.tvNumeroPedido.text =
            contexto.getString(R.string.pedido_titulo, pedido.idPedido, pedido.fecha)
        holder.tvProductosPedido.text = pedido.resumen
        holder.tvProductosPedido.visibility =
            if (pedido.resumen.isEmpty()) View.GONE else View.VISIBLE
        holder.tvTotalPedido.text =
            contexto.getString(R.string.pedido_total, Formato.precio(pedido.total))

        holder.tvEstadoPedido.setText(textoEstado(pedido.estado))
        if (estaFinalizado(pedido.estado)) {
            holder.estadoPedido.setCardBackgroundColor(
                ContextCompat.getColor(
                    contexto,
                    R.color.pedido_estado_fin_fondo
                )
            )
            holder.tvEstadoPedido.setTextColor(
                ContextCompat.getColor(
                    contexto,
                    R.color.pedido_estado_fin_texto
                )
            )
        } else {
            holder.estadoPedido.setCardBackgroundColor(
                ContextCompat.getColor(
                    contexto,
                    R.color.pedido_estado_activo_fondo
                )
            )
            holder.tvEstadoPedido.setTextColor(
                ContextCompat.getColor(
                    contexto,
                    R.color.pedido_estado_activo_texto
                )
            )
        }
    }

    override fun getItemCount(): Int {
        return listaPedidos.size
    }

    fun actualizarLista(nuevaLista: List<dataPedido>) {
        listaPedidos = nuevaLista
        notifyDataSetChanged()
    }

    private fun textoEstado(estado: String): Int {
        return when (estado) {
            "pendiente" -> R.string.estado_pendiente
            "en_preparacion" -> R.string.estado_en_preparacion
            "listo" -> R.string.estado_listo
            "en_camino" -> R.string.estado_en_camino
            "entregado" -> R.string.estado_entregado
            "cancelado" -> R.string.estado_cancelado
            else -> R.string.estado_pendiente
        }
    }

    private fun estaFinalizado(estado: String): Boolean {
        return estado == "entregado" || estado == "cancelado"
    }
}
