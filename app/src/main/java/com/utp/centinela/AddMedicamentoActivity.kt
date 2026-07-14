package com.utp.centinela

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.model.Medicamento
import com.utp.centinela.data.repository.MedicamentoRepository
import kotlinx.coroutines.launch
import java.util.Calendar

class AddMedicamentoActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_MED_ID = "med_id"
        const val EXTRA_MED_NOMBRE = "med_nombre"
        const val EXTRA_MED_LOTE = "med_lote"
        const val EXTRA_MED_CANTIDAD = "med_cantidad"
        const val EXTRA_MED_VENCIMIENTO = "med_vencimiento"
        const val EXTRA_IS_EDIT = "is_edit"

        private val MESES = listOf(
            "Ene", "Feb", "Mar", "Abr", "May", "Jun",
            "Jul", "Ago", "Sep", "Oct", "Nov", "Dic"
        )
    }

    private lateinit var repo: MedicamentoRepository
    private var medId: Long = 0
    private var isEdit = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_medicamento)

        repo = MedicamentoRepository(AppDatabase(this))
        isEdit = intent.getBooleanExtra(EXTRA_IS_EDIT, false)
        medId = intent.getLongExtra(EXTRA_MED_ID, 0)

        val etNombre = findViewById<TextInputEditText>(R.id.etMedNombre)
        val etLote = findViewById<TextInputEditText>(R.id.etMedLote)
        val etCantidad = findViewById<TextInputEditText>(R.id.etMedCantidad)
        val spinnerMes = findViewById<Spinner>(R.id.spinnerMesVencimiento)
        val spinnerAnio = findViewById<Spinner>(R.id.spinnerAnioVencimiento)
        val btnDelete = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnDeleteMed)

        spinnerMes.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_item, MESES).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val years = (currentYear..currentYear + 6).map { it.toString() }
        spinnerAnio.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_item, years).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        if (isEdit) {
            findViewById<TextView>(R.id.tvMedTitle).text = "Editar medicamento"
            etNombre.setText(intent.getStringExtra(EXTRA_MED_NOMBRE))
            etLote.setText(intent.getStringExtra(EXTRA_MED_LOTE))
            etCantidad.setText(intent.getIntExtra(EXTRA_MED_CANTIDAD, 0).toString())
            btnDelete.visibility = View.VISIBLE

            val vencimiento = intent.getStringExtra(EXTRA_MED_VENCIMIENTO) ?: ""
            val partes = vencimiento.split("/")
            if (partes.size == 2) {
                val mesNum = partes[0].toIntOrNull()
                val anio = partes[1]
                if (mesNum != null && mesNum in 1..12) spinnerMes.setSelection(mesNum - 1)
                val anioIdx = years.indexOf(anio)
                if (anioIdx >= 0) spinnerAnio.setSelection(anioIdx)
            }
        }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancelMed)
            .setOnClickListener { finish() }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSaveMed)
            .setOnClickListener {
                val nombre = etNombre.text.toString().trim()
                val lote = etLote.text.toString().trim()
                val cantidadStr = etCantidad.text.toString().trim()

                if (nombre.isEmpty() || lote.isEmpty() || cantidadStr.isEmpty()) {
                    Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val mesSeleccionado = spinnerMes.selectedItemPosition + 1
                val anioSeleccionado = spinnerAnio.selectedItem.toString()
                val vencimiento = "%02d/%s".format(mesSeleccionado, anioSeleccionado)

                val medicamento = Medicamento(
                    id = medId,
                    nombre = nombre,
                    lote = lote,
                    cantidad = cantidadStr.toIntOrNull() ?: 0,
                    vencimiento = vencimiento
                )

                lifecycleScope.launch {
                    if (isEdit) repo.update(medicamento) else repo.insert(medicamento)
                    finish()
                }
            }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Eliminar medicamento")
                .setMessage("¿Estás seguro?")
                .setPositiveButton("Eliminar") { _, _ ->
                    lifecycleScope.launch {
                        repo.delete(medId)
                        finish()
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }
}