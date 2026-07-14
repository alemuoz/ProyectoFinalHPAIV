package com.utp.centinela

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.model.HistorialEntry
import com.utp.centinela.data.repository.HistorialRepository
import com.utp.centinela.util.DateUtils
import kotlinx.coroutines.launch

class AddHistorialActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PACIENTE_ID = "paciente_id"
    }

    private lateinit var repo: HistorialRepository
    private var pacienteId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_historial)

        pacienteId = intent.getLongExtra(EXTRA_PACIENTE_ID, 0)
        repo = HistorialRepository(AppDatabase(this))

        val etMedico = findViewById<TextInputEditText>(R.id.etHistMedico)
        val etDiagnostico = findViewById<TextInputEditText>(R.id.etHistDiagnostico)
        val etTratamiento = findViewById<TextInputEditText>(R.id.etHistTratamiento)
        val etFecha = findViewById<TextInputEditText>(R.id.etHistFecha)
        val spinnerUrgencia = findViewById<Spinner>(R.id.spinnerUrgencia)

        DateUtils.attachDatePicker(this, etFecha)

        val urgenciaOptions = listOf("Estable", "Seguimiento", "Urgente")
        spinnerUrgencia.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_item, urgenciaOptions).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancelHistForm)
            .setOnClickListener { finish() }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSaveHistorial)
            .setOnClickListener {
                val medico = etMedico.text.toString().trim()
                val diagnostico = etDiagnostico.text.toString().trim()
                val tratamiento = etTratamiento.text.toString().trim()
                val fecha = etFecha.text.toString().trim()

                if (medico.isEmpty() || diagnostico.isEmpty() || fecha.isEmpty()) {
                    Toast.makeText(this, "Completa los campos obligatorios", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val entry = HistorialEntry(
                    pacienteId = pacienteId,
                    medico = medico,
                    diagnostico = diagnostico,
                    tratamiento = tratamiento,
                    fecha = fecha,
                    urgencia = spinnerUrgencia.selectedItem.toString()
                )

                lifecycleScope.launch {
                    repo.insert(entry)
                    finish()
                }
            }
    }
}