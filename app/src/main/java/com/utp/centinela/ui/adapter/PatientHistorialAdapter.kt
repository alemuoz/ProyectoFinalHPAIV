package com.utp.centinela.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.utp.centinela.R
import com.utp.centinela.data.model.Patient

class PatientHistorialAdapter(
    private var items: List<Patient>,
    private val onViewHistory: (Patient) -> Unit
) : RecyclerView.Adapter<PatientHistorialAdapter.PatientHistVH>() {

    inner class PatientHistVH(view: View) : RecyclerView.ViewHolder(view) {
        val ivPhoto: android.widget.ImageView = view.findViewById(R.id.ivHistPhoto)
        val tvAvatar: TextView = view.findViewById(R.id.tvHistAvatar)
        val tvName: TextView = view.findViewById(R.id.tvHistName)
        val tvCedula: TextView = view.findViewById(R.id.tvHistCedula)
        val btnVerHistorial: MaterialButton = view.findViewById(R.id.btnVerHistorial)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PatientHistVH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_patient_historial, parent, false)
        return PatientHistVH(v)
    }

    override fun onBindViewHolder(h: PatientHistVH, position: Int) {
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
        h.btnVerHistorial.setOnClickListener { onViewHistory(p) }
    }

    private fun showInitials(h: PatientHistVH, p: Patient) {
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