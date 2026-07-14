package com.utp.centinela.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.utp.centinela.R
import com.utp.centinela.data.model.Cita

class CitaAdapter(
    private var items: List<Cita>,
    private val onEdit: (Cita) -> Unit,
    private val onCancel: (Cita) -> Unit
) : RecyclerView.Adapter<CitaAdapter.CitaVH>() {

    inner class CitaVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvHora: TextView = view.findViewById(R.id.tvHora)
        val tvPaciente: TextView = view.findViewById(R.id.tvPaciente)
        val tvDetalle: TextView = view.findViewById(R.id.tvDetalle)
        val tvEstado: TextView = view.findViewById(R.id.tvEstadoCita)
        val btnEdit: MaterialButton = view.findViewById(R.id.btnEditCita)
        val btnCancel: MaterialButton = view.findViewById(R.id.btnCancelCita)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CitaVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_cita, parent, false)
        return CitaVH(v)
    }

    override fun onBindViewHolder(h: CitaVH, position: Int) {
        val c = items[position]
        h.tvHora.text = c.hora
        h.tvPaciente.text = c.pacienteNombre
        h.tvDetalle.text = "${c.medico} · ${c.motivo}"
        h.tvEstado.text = c.estado

        val (bg, txt) = when (c.estado) {
            "Confirmada" -> Pair(
                h.itemView.context.getColor(R.color.estado_activo_bg),
                h.itemView.context.getColor(R.color.estado_activo_text)
            )
            "Completada" -> Pair(
                h.itemView.context.getColor(R.color.estado_inactivo_bg),
                h.itemView.context.getColor(R.color.estado_inactivo_text)
            )
            "Cancelada" -> Pair(
                android.graphics.Color.parseColor("#FDECEA"),
                android.graphics.Color.parseColor("#C62828")
            )
            else -> Pair(
                h.itemView.context.getColor(R.color.estado_nuevo_bg),
                h.itemView.context.getColor(R.color.estado_nuevo_text)
            )
        }
        h.tvEstado.setBackgroundColor(bg)
        h.tvEstado.setTextColor(txt)

        h.btnEdit.setOnClickListener { onEdit(c) }
        h.btnCancel.setOnClickListener { onCancel(c) }
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<Cita>) {
        items = newItems
        notifyDataSetChanged()
    }
}