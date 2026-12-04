package com.example.coffeeshop20.Adaptador.YeseniaAdapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.coffeeshop20.Modelo.YeseniaModelo.NotificacionItem
import com.example.coffeeshop20.R

class NotificacionAdapter(private val lista: List<NotificacionItem>) : RecyclerView.Adapter<NotificacionAdapter.Fila>() {
    class Fila(v: View) : RecyclerView.ViewHolder(v) {
        val titulo: TextView = v.findViewById(R.id.tvMensajeNotificacion)
        val fecha: TextView = v.findViewById(R.id.tvTiempoNotificacion)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Fila = Fila(LayoutInflater.from(parent.context).inflate(R.layout.item_notificacion, parent, false))
    override fun getItemCount(): Int = lista.size
    override fun onBindViewHolder(holder: Fila, position: Int) {
        val item = lista[position]
        holder.titulo.text = item.titulo
        holder.fecha.text = item.fecha
    }
}
