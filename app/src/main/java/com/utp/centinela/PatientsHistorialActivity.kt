package com.utp.centinela

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.repository.PatientRepository
import com.utp.centinela.ui.adapter.PatientHistorialAdapter
import com.utp.centinela.ui.viewmodel.PatientViewModel
import com.utp.centinela.ui.viewmodel.PatientViewModelFactory
import kotlinx.coroutines.launch

class PatientsHistorialActivity : AppCompatActivity() {

    private val viewModel: PatientViewModel by viewModels {
        PatientViewModelFactory(PatientRepository(AppDatabase(this)))
    }

    private lateinit var adapter: PatientHistorialAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patients_historial)

        adapter = PatientHistorialAdapter(emptyList()) { patient ->
            val intent = Intent(this, HistorialActivity::class.java)
            intent.putExtra(HistorialActivity.EXTRA_PACIENTE_ID, patient.id)
            intent.putExtra(HistorialActivity.EXTRA_PACIENTE_NOMBRE, patient.nombre)
            startActivity(intent)
        }

        val rv = findViewById<RecyclerView>(R.id.rvPatientsHistorial)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnBackFromHistList)
            .setOnClickListener { finish() }

        findViewById<LinearLayout>(R.id.tabInicio).setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.tabCitas).setOnClickListener {
            startActivity(Intent(this, CitasActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.tabPacientes).setOnClickListener {
            startActivity(Intent(this, PatientsActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.tabConfig).setOnClickListener {
            Toast.makeText(this, "Módulo en desarrollo", Toast.LENGTH_SHORT).show()
        }

        viewModel.loadPatients()

        lifecycleScope.launch {
            viewModel.patients.collect { list ->
                adapter.updateList(list)
                val emptyView = findViewById<TextView>(R.id.tvEmptyPatientsHistorial)
                val rvView = findViewById<RecyclerView>(R.id.rvPatientsHistorial)
                if (list.isEmpty()) {
                    emptyView.visibility = View.VISIBLE
                    rvView.visibility = View.GONE
                } else {
                    emptyView.visibility = View.GONE
                    rvView.visibility = View.VISIBLE
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadPatients()
    }
}