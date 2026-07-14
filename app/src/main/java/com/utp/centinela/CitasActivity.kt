package com.utp.centinela

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.model.Cita
import com.utp.centinela.data.repository.CitaRepository
import com.utp.centinela.ui.adapter.CitaAdapter
import com.utp.centinela.ui.viewmodel.CitaViewModel
import com.utp.centinela.ui.viewmodel.CitaViewModelFactory
import kotlinx.coroutines.launch

class CitasActivity : AppCompatActivity() {

    private val viewModel: CitaViewModel by viewModels {
        CitaViewModelFactory(CitaRepository(AppDatabase(this)))
    }

    private lateinit var adapter: CitaAdapter

    private val addEditLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data ?: return@registerForActivityResult
            val isEdit = data.getBooleanExtra(AddEditCitaActivity.EXTRA_IS_EDIT, false)

            val cita = Cita(
                id = data.getLongExtra(AddEditCitaActivity.EXTRA_CITA_ID, 0),
                pacienteNombre = data.getStringExtra(AddEditCitaActivity.EXTRA_CITA_PACIENTE) ?: "",
                medico = data.getStringExtra(AddEditCitaActivity.EXTRA_CITA_MEDICO) ?: "",
                fecha = data.getStringExtra(AddEditCitaActivity.EXTRA_CITA_FECHA) ?: "",
                hora = data.getStringExtra(AddEditCitaActivity.EXTRA_CITA_HORA) ?: "",
                motivo = data.getStringExtra(AddEditCitaActivity.EXTRA_CITA_MOTIVO) ?: "",
                estado = data.getStringExtra(AddEditCitaActivity.EXTRA_CITA_ESTADO) ?: ""
            )

            if (isEdit) viewModel.updateCita(cita) else viewModel.addCita(cita)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_citas)

        adapter = CitaAdapter(
            items = emptyList(),
            onEdit = { cita -> openAddEdit(cita) },
            onCancel = { cita ->
                AlertDialog.Builder(this)
                    .setTitle("Cancelar cita")
                    .setMessage("¿Deseas cancelar la cita de ${cita.pacienteNombre}?")
                    .setPositiveButton("Sí, cancelar") { _, _ -> viewModel.deleteCita(cita.id) }
                    .setNegativeButton("No", null)
                    .show()
            }
        )

        val rv = findViewById<RecyclerView>(R.id.rvCitas)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAddCita)
            .setOnClickListener { openAddEdit(null) }

        findViewById<LinearLayout>(R.id.tabInicio).setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.tabPacientes).setOnClickListener {
            startActivity(Intent(this, PatientsActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.tabConfig).setOnClickListener {
            Toast.makeText(this, "Módulo en desarrollo", Toast.LENGTH_SHORT).show()
        }

        viewModel.loadCitas()

        lifecycleScope.launch {
            viewModel.citas.collect {
                adapter.updateList(it)
                toggleEmptyState(it.isEmpty())
            }
        }

        lifecycleScope.launch {
            viewModel.operationResult.collect { msg ->
                if (msg != null) {
                    Toast.makeText(this@CitasActivity, msg, Toast.LENGTH_SHORT).show()
                    viewModel.clearResult()
                }
            }
        }
    }

    private fun toggleEmptyState(isEmpty: Boolean) {
        findViewById<TextView>(R.id.tvEmptyCitas).visibility = if (isEmpty) View.VISIBLE else View.GONE
        findViewById<RecyclerView>(R.id.rvCitas).visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun openAddEdit(cita: Cita?) {
        val intent = Intent(this, AddEditCitaActivity::class.java).apply {
            if (cita != null) {
                putExtra(AddEditCitaActivity.EXTRA_IS_EDIT, true)
                putExtra(AddEditCitaActivity.EXTRA_CITA_ID, cita.id)
                putExtra(AddEditCitaActivity.EXTRA_CITA_PACIENTE, cita.pacienteNombre)
                putExtra(AddEditCitaActivity.EXTRA_CITA_MEDICO, cita.medico)
                putExtra(AddEditCitaActivity.EXTRA_CITA_FECHA, cita.fecha)
                putExtra(AddEditCitaActivity.EXTRA_CITA_HORA, cita.hora)
                putExtra(AddEditCitaActivity.EXTRA_CITA_MOTIVO, cita.motivo)
                putExtra(AddEditCitaActivity.EXTRA_CITA_ESTADO, cita.estado)
            } else {
                putExtra(AddEditCitaActivity.EXTRA_IS_EDIT, false)
            }
        }
        addEditLauncher.launch(intent)
    }
}