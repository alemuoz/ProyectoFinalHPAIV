package com.utp.centinela

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.repository.HistorialRepository
import com.utp.centinela.ui.adapter.HistorialAdapter
import com.utp.centinela.ui.viewmodel.HistorialViewModel
import com.utp.centinela.ui.viewmodel.HistorialViewModelFactory
import kotlinx.coroutines.launch

class HistorialActivity : AppCompatActivity() {

    companion object {
        // Solo se pasa el ID — la Activity consulta el resto directamente en la BD
        const val EXTRA_PACIENTE_ID = "paciente_id"
        const val EXTRA_PACIENTE_NOMBRE = "paciente_nombre"
    }

    private val viewModel: HistorialViewModel by viewModels {
        HistorialViewModelFactory(HistorialRepository(AppDatabase(this)))
    }

    private lateinit var adapter: HistorialAdapter
    private var pacienteId: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_historial)

        pacienteId = intent.getLongExtra(EXTRA_PACIENTE_ID, 0)
        val pacienteNombre = intent.getStringExtra(EXTRA_PACIENTE_NOMBRE) ?: ""
        findViewById<TextView>(R.id.tvHistPacienteNombre).text = pacienteNombre

        adapter = HistorialAdapter(emptyList())
        val rv = findViewById<RecyclerView>(R.id.rvHistorial)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnBackHistorial)
            .setOnClickListener { finish() }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAddHistorial)
            .setOnClickListener {
                val intent = Intent(this, AddHistorialActivity::class.java)
                intent.putExtra(AddHistorialActivity.EXTRA_PACIENTE_ID, pacienteId)
                startActivity(intent)
            }

        viewModel.loadForPaciente(pacienteId)

        lifecycleScope.launch {
            viewModel.entries.collect { adapter.updateList(it) }
        }
    }

    override fun onResume() {
        super.onResume()
        // Refresca al volver de agregar una entrada nueva
        viewModel.loadForPaciente(pacienteId)
    }
}