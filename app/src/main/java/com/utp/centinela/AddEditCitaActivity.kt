package com.utp.centinela

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.utp.centinela.util.DateUtils

class AddEditCitaActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_CITA_ID = "cita_id"
        const val EXTRA_CITA_PACIENTE = "cita_paciente"
        const val EXTRA_CITA_MEDICO = "cita_medico"
        const val EXTRA_CITA_FECHA = "cita_fecha"
        const val EXTRA_CITA_HORA = "cita_hora"
        const val EXTRA_CITA_MOTIVO = "cita_motivo"
        const val EXTRA_CITA_ESTADO = "cita_estado"
        const val EXTRA_IS_EDIT = "is_edit"
    }

    private var citaId: Long = 0
    private var isEdit = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_cita)

        isEdit = intent.getBooleanExtra(EXTRA_IS_EDIT, false)
        citaId = intent.getLongExtra(EXTRA_CITA_ID, 0)

        val tvTitle = findViewById<TextView>(R.id.tvCitaTitle)
        val etPaciente = findViewById<TextInputEditText>(R.id.etPacienteNombre)
        val etMedico = findViewById<TextInputEditText>(R.id.etMedico)
        val etFecha = findViewById<TextInputEditText>(R.id.etFecha)
        val etHora = findViewById<TextInputEditText>(R.id.etHora)
        val etMotivo = findViewById<TextInputEditText>(R.id.etMotivo)
        val spinnerEstado = findViewById<Spinner>(R.id.spinnerEstadoCita)

        DateUtils.attachDatePicker(this, etFecha)
        DateUtils.attachTimePicker(this, etHora)

        val estadoOptions = listOf("Pendiente", "Confirmada", "Completada", "Cancelada")
        spinnerEstado.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_item, estadoOptions).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        if (isEdit) {
            tvTitle.text = "Editar cita"
            etPaciente.setText(intent.getStringExtra(EXTRA_CITA_PACIENTE))
            etMedico.setText(intent.getStringExtra(EXTRA_CITA_MEDICO))
            etFecha.setText(intent.getStringExtra(EXTRA_CITA_FECHA))
            etHora.setText(intent.getStringExtra(EXTRA_CITA_HORA))
            etMotivo.setText(intent.getStringExtra(EXTRA_CITA_MOTIVO))

            val estadoIdx = estadoOptions.indexOf(intent.getStringExtra(EXTRA_CITA_ESTADO))
            if (estadoIdx >= 0) spinnerEstado.setSelection(estadoIdx)
        }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancelCitaForm)
            .setOnClickListener { setResult(Activity.RESULT_CANCELED); finish() }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSaveCita)
            .setOnClickListener {
                val paciente = etPaciente.text.toString().trim()
                val medico = etMedico.text.toString().trim()
                val fecha = etFecha.text.toString().trim()
                val hora = etHora.text.toString().trim()
                val motivo = etMotivo.text.toString().trim()

                if (paciente.isEmpty() || medico.isEmpty() || fecha.isEmpty() || hora.isEmpty()) {
                    Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val resultIntent = Intent().apply {
                    putExtra(EXTRA_CITA_ID, citaId)
                    putExtra(EXTRA_CITA_PACIENTE, paciente)
                    putExtra(EXTRA_CITA_MEDICO, medico)
                    putExtra(EXTRA_CITA_FECHA, fecha)
                    putExtra(EXTRA_CITA_HORA, hora)
                    putExtra(EXTRA_CITA_MOTIVO, motivo)
                    putExtra(EXTRA_CITA_ESTADO, spinnerEstado.selectedItem.toString())
                    putExtra(EXTRA_IS_EDIT, isEdit)
                }
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            }
    }
}