package com.utp.centinela.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.utp.centinela.R
import com.utp.centinela.data.model.Medicamento

class MedicamentoAdapter(
    private var items: List<Medicamento>,
    private val onEdit: (Medicamento) -> Unit,
    private val onDelete: (Medicamento) -> Unit
) : RecyclerView.Adapter<MedicamentoAdapter.MedicamentoVH>() {

    companion object {
        const val STOCK_CRITICO = 15
    }

    inner class MedicamentoVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvNombre: TextView = view.findViewById(R.id.tvMedNombre)
        val tvLote: TextView = view.findViewById(R.id.tvMedLote)
        val tvCantidad: TextView = view.findViewById(R.id.tvMedCantidad)
        val tvVencimiento: TextView = view.findViewById(R.id.tvMedVencimiento)
        val tvAlerta: TextView = view.findViewById(R.id.tvMedAlerta)
        val progressBar: ProgressBar = view.findViewById(R.id.pbMedStock)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MedicamentoVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_medicamento, parent, false)
        return MedicamentoVH(v)
    }

    override fun onBindViewHolder(h: MedicamentoVH, position: Int) {
        val m = items[position]
        h.tvNombre.text = m.nombre
        h.tvLote.text = "Lote: ${m.lote}"
        h.tvCantidad.text = "${m.cantidad} unid."
        h.tvVencimiento.text = "Vence: ${m.vencimiento}"

        h.progressBar.max = 200
        h.progressBar.progress = m.cantidad.coerceAtMost(200)

        val context = h.itemView.context
        if (m.cantidad <= STOCK_CRITICO) {
            h.tvAlerta.visibility = View.VISIBLE
            h.tvAlerta.text = "⚠ Stock crítico — reabastecer pronto"
            h.progressBar.progressTintList = android.content.res.ColorStateList.valueOf(
                context.getColor(R.color.estado_inactivo_text)
            )
            h.tvCantidad.setTextColor(android.graphics.Color.parseColor("#C62828"))
        } else {
            h.tvAlerta.visibility = View.GONE
            h.progressBar.progressTintList = android.content.res.ColorStateList.valueOf(
                context.getColor(R.color.centinela_green)
            )
            h.tvCantidad.setTextColor(context.getColor(R.color.text_primary))
        }

        h.itemView.setOnLongClickListener {
            onDelete(m)
            true
        }
        h.itemView.setOnClickListener { onEdit(m) }
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<Medicamento>) {
        items = newItems
        notifyDataSetChanged()
    }
}