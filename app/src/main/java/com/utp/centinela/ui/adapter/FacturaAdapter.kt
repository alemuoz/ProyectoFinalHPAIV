package com.utp.centinela.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.utp.centinela.R
import com.utp.centinela.data.model.Factura

class FacturaAdapter(
    private var items: List<Factura>,
    private val onDelete: (Factura) -> Unit
) : RecyclerView.Adapter<FacturaAdapter.FacturaVH>() {

    inner class FacturaVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvPaciente: TextView = view.findViewById(R.id.tvFacPaciente)
        val tvFecha: TextView = view.findViewById(R.id.tvFacFecha)
        val tvServicios: TextView = view.findViewById(R.id.tvFacServicios)
        val tvTotal: TextView = view.findViewById(R.id.tvFacTotal)
        val tvEstado: TextView = view.findViewById(R.id.tvFacEstado)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FacturaVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_factura, parent, false)
        return FacturaVH(v)
    }

    override fun onBindViewHolder(h: FacturaVH, position: Int) {
        val f = items[position]
        h.tvPaciente.text = f.pacienteNombre
        h.tvFecha.text = f.fecha
        h.tvServicios.text = f.servicios
        h.tvTotal.text = "$%.2f".format(f.total)
        h.tvEstado.text = f.estado

        val (bg, txt) = when (f.estado) {
            "Pagada" -> Pair(
                h.itemView.context.getColor(R.color.estado_activo_bg),
                h.itemView.context.getColor(R.color.estado_activo_text)
            )
            else -> Pair(
                h.itemView.context.getColor(R.color.estado_nuevo_bg),
                h.itemView.context.getColor(R.color.estado_nuevo_text)
            )
        }
        h.tvEstado.setBackgroundColor(bg)
        h.tvEstado.setTextColor(txt)

        h.itemView.setOnLongClickListener {
            onDelete(f)
            true
        }
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<Factura>) {
        items = newItems
        notifyDataSetChanged()
    }
}