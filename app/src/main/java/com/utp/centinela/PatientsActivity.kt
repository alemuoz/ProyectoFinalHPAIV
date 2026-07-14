package com.utp.centinela

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.model.Patient
import com.utp.centinela.data.repository.PatientRepository
import com.utp.centinela.ui.adapter.PatientAdapter
import com.utp.centinela.ui.viewmodel.PatientViewModel
import com.utp.centinela.ui.viewmodel.PatientViewModelFactory
import kotlinx.coroutines.launch

class PatientsActivity : AppCompatActivity() {

    private val viewModel: PatientViewModel by viewModels {
        PatientViewModelFactory(PatientRepository(AppDatabase(this)))
    }

    private lateinit var adapter: PatientAdapter
    private var allPatients = listOf<Patient>()

    private val addEditLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data ?: return@registerForActivityResult

            val wasDeleted = data.getBooleanExtra(AddEditPatientActivity.EXTRA_DELETED, false)
            if (wasDeleted) {
                Toast.makeText(this, "Paciente eliminado junto con su historial", Toast.LENGTH_SHORT).show()
                viewModel.loadPatients()
                return@registerForActivityResult
            }

            val isEdit = data.getBooleanExtra(AddEditPatientActivity.EXTRA_IS_EDIT, false)

            val patient = Patient(
                id = data.getLongExtra(AddEditPatientActivity.EXTRA_PATIENT_ID, 0),
                nombre = data.getStringExtra(AddEditPatientActivity.EXTRA_PATIENT_NOMBRE) ?: "",
                cedula = data.getStringExtra(AddEditPatientActivity.EXTRA_PATIENT_CEDULA) ?: "",
                edad = data.getIntExtra(AddEditPatientActivity.EXTRA_PATIENT_EDAD, 0),
                tipoSangre = data.getStringExtra(AddEditPatientActivity.EXTRA_PATIENT_SANGRE) ?: "",
                estado = data.getStringExtra(AddEditPatientActivity.EXTRA_PATIENT_ESTADO) ?: "",
                ultimaVisita = data.getStringExtra(AddEditPatientActivity.EXTRA_PATIENT_VISITA) ?: "",
                fotoUri = data.getStringExtra(AddEditPatientActivity.EXTRA_PATIENT_FOTO)
            )

            if (isEdit) viewModel.updatePatient(patient)
            else viewModel.addPatient(patient)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patients)

        setupRecyclerView()
        setupSearch()
        setupButtons()
        observeViewModel()

        viewModel.loadPatients()
    }

    private fun setupRecyclerView() {
        adapter = PatientAdapter(
            items = emptyList(),
            onEdit = { patient -> openAddEdit(patient) }
        )
        val rv = findViewById<RecyclerView>(R.id.rvPatients)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter
    }

    private fun setupSearch() {
        findViewById<TextInputEditText>(R.id.etSearch).addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim().lowercase()
                val filtered = if (query.isEmpty()) allPatients
                else allPatients.filter {
                    it.nombre.lowercase().contains(query) ||
                            it.cedula.lowercase().contains(query)
                }
                adapter.updateList(filtered)
            }
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
        })
    }

    private fun setupButtons() {
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAddPatient)
            .setOnClickListener { openAddEdit(null) }

        findViewById<LinearLayout>(R.id.tabInicio).setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.tabCitas).setOnClickListener {
            startActivity(Intent(this, CitasActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.tabConfig).setOnClickListener {
            Toast.makeText(this, "Módulo en desarrollo", Toast.LENGTH_SHORT).show()
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.patients.collect { patients ->
                allPatients = patients
                adapter.updateList(patients)
                toggleEmptyState(patients.isEmpty())
            }
        }

        lifecycleScope.launch {
            viewModel.operationResult.collect { msg ->
                if (msg != null) {
                    Toast.makeText(this@PatientsActivity, msg, Toast.LENGTH_SHORT).show()
                    viewModel.clearResult()
                }
            }
        }
    }

    private fun toggleEmptyState(isEmpty: Boolean) {
        findViewById<TextView>(R.id.tvEmptyPatients).visibility = if (isEmpty) View.VISIBLE else View.GONE
        findViewById<RecyclerView>(R.id.rvPatients).visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun openAddEdit(patient: Patient?) {
        val intent = Intent(this, AddEditPatientActivity::class.java).apply {
            if (patient != null) {
                putExtra(AddEditPatientActivity.EXTRA_IS_EDIT, true)
                putExtra(AddEditPatientActivity.EXTRA_PATIENT_ID, patient.id)
                putExtra(AddEditPatientActivity.EXTRA_PATIENT_NOMBRE, patient.nombre)
                putExtra(AddEditPatientActivity.EXTRA_PATIENT_CEDULA, patient.cedula)
                putExtra(AddEditPatientActivity.EXTRA_PATIENT_EDAD, patient.edad)
                putExtra(AddEditPatientActivity.EXTRA_PATIENT_SANGRE, patient.tipoSangre)
                putExtra(AddEditPatientActivity.EXTRA_PATIENT_ESTADO, patient.estado)
                putExtra(AddEditPatientActivity.EXTRA_PATIENT_VISITA, patient.ultimaVisita)
                putExtra(AddEditPatientActivity.EXTRA_PATIENT_FOTO, patient.fotoUri)
            } else {
                putExtra(AddEditPatientActivity.EXTRA_IS_EDIT, false)
            }
        }
        addEditLauncher.launch(intent)
    }
}