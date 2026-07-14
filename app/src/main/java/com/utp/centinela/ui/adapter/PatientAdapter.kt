package com.utp.centinela.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.utp.centinela.R
import com.utp.centinela.data.model.Patient

class PatientAdapter(
    private var items: List<Patient>,
    private val onEdit: (Patient) -> Unit
) : RecyclerView.Adapter<PatientAdapter.PatientVH>() {

    inner class PatientVH(view: View) : RecyclerView.ViewHolder(view) {
        val ivPhoto: android.widget.ImageView = view.findViewById(R.id.ivPatientPhoto)
        val tvAvatar: TextView = view.findViewById(R.id.tvAvatar)
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvCedula: TextView = view.findViewById(R.id.tvCedula)
        val tvEstado: TextView = view.findViewById(R.id.tvEstado)
        val tvEdad: TextView = view.findViewById(R.id.tvEdad)
        val tvSangre: TextView = view.findViewById(R.id.tvSangre)
        val tvVisita: TextView = view.findViewById(R.id.tvVisita)
        val btnEdit: MaterialButton = view.findViewById(R.id.btnEdit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PatientVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_patient, parent, false)
        return PatientVH(v)
    }

    override fun onBindViewHolder(h: PatientVH, position: Int) {
        val p = items[position]

        if (!p.fotoUri.isNullOrEmpty()) {
            try {
                h.ivPhoto.setImageURI(android.net.Uri.parse(p.fotoUri))
                h.ivPhoto.visibility = View.VISIBLE
                h.tvAvatar.visibility = View.GONE
            } catch (e: Exception) {
                showInitials(h, p)
            }
        } else {
            showInitials(h, p)
        }

        h.tvName.text = p.nombre
        h.tvCedula.text = "Cédula: ${p.cedula}"
        h.tvEdad.text = "${p.edad} años"
        h.tvSangre.text = p.tipoSangre
        h.tvVisita.text = p.ultimaVisita

        h.tvEstado.text = p.estado
        val (bgColor, textColor) = when (p.estado) {
            "Activo" -> Pair(
                h.itemView.context.getColor(R.color.estado_activo_bg),
                h.itemView.context.getColor(R.color.estado_activo_text)
            )
            "Inactivo" -> Pair(
                h.itemView.context.getColor(R.color.estado_inactivo_bg),
                h.itemView.context.getColor(R.color.estado_inactivo_text)
            )
            else -> Pair(
                h.itemView.context.getColor(R.color.estado_nuevo_bg),
                h.itemView.context.getColor(R.color.estado_nuevo_text)
            )
        }
        h.tvEstado.setBackgroundColor(bgColor)
        h.tvEstado.setTextColor(textColor)

        h.btnEdit.setOnClickListener { onEdit(p) }
    }

    private fun showInitials(h: PatientVH, p: Patient) {
        h.ivPhoto.visibility = View.GONE
        h.tvAvatar.visibility = View.VISIBLE
        val initials = p.nombre.split(" ")
            .take(2).joinToString("") { it.firstOrNull()?.toString() ?: "" }
            .uppercase()
        h.tvAvatar.text = initials
    }

    override fun getItemCount() = items.size

    fun updateList(newItems: List<Patient>) {
        items = newItems
        notifyDataSetChanged()
    }
}