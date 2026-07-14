package com.utp.centinela.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.utp.centinela.R
import com.utp.centinela.data.model.HistorialEntry

class HistorialAdapter(private var items: List<HistorialEntry>) :
    RecyclerView.Adapter<HistorialAdapter.HistorialVH>() {

    inner class HistorialVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvFecha: TextView = view.findViewById(R.id.tvHistFecha)
        val tvMedico: TextView = view.findViewById(R.id.tvHistMedico)
        val tvDiagnostico: TextView = view.findViewById(R.id.tvHistDiagnostico)
        val tvTratamiento: TextView = view.findViewById(R.id.tvHistTratamiento)
        val tvUrgencia: TextView = view.findViewById(R.id.tvHistUrgencia)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistorialVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_historial, parent, false)
        return HistorialVH(v)
    }

    override fun onBindViewHolder(h: HistorialVH, position: Int) {
        val e = items[position]
        h.tvFecha.text = e.fecha
        h.tvMedico.text = "Dr. ${e.medico}"
        h.tvDiagnostico.text = e.diagnostico
        h.tvTratamiento.text = e.tratamiento
        h.tvUrgencia.text = e.urgencia

        val (bg, txt) = when (e.urgencia) {
            "Urgente" -> Pair(
                h.itemView.context.getColor(R.color.estado_inactivo_bg),
                android.graphics.Color.parseColor("#C62828")
            )
            "Seguimiento" -> Pair(
                h.itemView.context.getColor(R.color.estado_nuevo_bg),
                h.itemView.context.getColor(R.color.estado_nuevo_text)
            )
            else -> Pair(
                h.itemView.context.getColor(R.color.estado_activo_bg),
                h.itemView.context.getColor(R.color.estado_activo_text)
            )
        }
        h.tvUrgencia.setBackgroundColor(bg)
        h.tvUrgencia.setTextColor(txt)
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<HistorialEntry>) {
        items = newItems
        notifyDataSetChanged()
    }
}