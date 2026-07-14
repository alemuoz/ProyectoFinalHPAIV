package com.utp.centinela

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.model.Medicamento
import com.utp.centinela.data.repository.MedicamentoRepository
import com.utp.centinela.ui.adapter.MedicamentoAdapter
import com.utp.centinela.ui.viewmodel.MedicamentoViewModel
import com.utp.centinela.ui.viewmodel.MedicamentoViewModelFactory
import kotlinx.coroutines.launch

class InventarioActivity : AppCompatActivity() {

    private val viewModel: MedicamentoViewModel by viewModels {
        MedicamentoViewModelFactory(MedicamentoRepository(AppDatabase(this)))
    }

    private lateinit var adapter: MedicamentoAdapter
    private var allMedicamentos = listOf<Medicamento>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventario)

        adapter = MedicamentoAdapter(
            items = emptyList(),
            onEdit = { med -> openEdit(med) },
            onDelete = { med ->
                androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Eliminar medicamento")
                    .setMessage("¿Eliminar ${med.nombre} del inventario?")
                    .setPositiveButton("Eliminar") { _, _ -> viewModel.deleteMedicamento(med.id) }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        )

        val rv = findViewById<RecyclerView>(R.id.rvMedicamentos)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        findViewById<TextInputEditText>(R.id.etSearchMed).addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().trim().lowercase()
                val filtered = if (query.isEmpty()) allMedicamentos
                else allMedicamentos.filter { it.nombre.lowercase().contains(query) }
                adapter.updateList(filtered)
            }
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
        })

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAddMedicamento)
            .setOnClickListener { openEdit(null) }

        findViewById<LinearLayout>(R.id.tabInicio).setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }
        findViewById<LinearLayout>(R.id.tabPacientes).setOnClickListener {
            startActivity(Intent(this, PatientsActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.tabCitas).setOnClickListener {
            startActivity(Intent(this, CitasActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.tabConfig).setOnClickListener {
            Toast.makeText(this, "Módulo en desarrollo", Toast.LENGTH_SHORT).show()
        }

        viewModel.loadMedicamentos()

        lifecycleScope.launch {
            viewModel.medicamentos.collect { list ->
                allMedicamentos = list
                adapter.updateList(list)
                findViewById<TextView>(R.id.tvTotalItems).text = list.size.toString()
                findViewById<TextView>(R.id.tvBajoStock).text =
                    list.count { it.cantidad <= MedicamentoAdapter.STOCK_CRITICO }.toString()
                toggleEmptyState(list.isEmpty())
            }
        }

        lifecycleScope.launch {
            viewModel.operationResult.collect { msg ->
                if (msg != null) {
                    Toast.makeText(this@InventarioActivity, msg, Toast.LENGTH_SHORT).show()
                    viewModel.clearResult()
                }
            }
        }
    }

    private fun toggleEmptyState(isEmpty: Boolean) {
        findViewById<TextView>(R.id.tvEmptyInventario).visibility = if (isEmpty) View.VISIBLE else View.GONE
        findViewById<RecyclerView>(R.id.rvMedicamentos).visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun openEdit(med: Medicamento?) {
        val intent = Intent(this, AddMedicamentoActivity::class.java)
        if (med != null) {
            intent.putExtra(AddMedicamentoActivity.EXTRA_MED_ID, med.id)
            intent.putExtra(AddMedicamentoActivity.EXTRA_MED_NOMBRE, med.nombre)
            intent.putExtra(AddMedicamentoActivity.EXTRA_MED_LOTE, med.lote)
            intent.putExtra(AddMedicamentoActivity.EXTRA_MED_CANTIDAD, med.cantidad)
            intent.putExtra(AddMedicamentoActivity.EXTRA_MED_VENCIMIENTO, med.vencimiento)
            intent.putExtra(AddMedicamentoActivity.EXTRA_IS_EDIT, true)
        }
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadMedicamentos()
    }
}