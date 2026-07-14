package com.utp.centinela

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.repository.FacturaRepository
import com.utp.centinela.ui.adapter.FacturaAdapter
import com.utp.centinela.ui.viewmodel.FacturaViewModel
import com.utp.centinela.ui.viewmodel.FacturaViewModelFactory
import kotlinx.coroutines.launch

class FacturacionActivity : AppCompatActivity() {

    private val viewModel: FacturaViewModel by viewModels {
        FacturaViewModelFactory(FacturaRepository(AppDatabase(this)))
    }

    private lateinit var adapter: FacturaAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_facturacion)

        adapter = FacturaAdapter(
            items = emptyList(),
            onDelete = { factura ->
                AlertDialog.Builder(this)
                    .setTitle("Eliminar factura")
                    .setMessage("¿Eliminar la factura de ${factura.pacienteNombre}?")
                    .setPositiveButton("Eliminar") { _, _ -> viewModel.deleteFactura(factura.id) }
                    .setNegativeButton("Cancelar", null)
                    .show()
            }
        )

        val rv = findViewById<RecyclerView>(R.id.rvFacturas)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnBackFacturacion)
            .setOnClickListener { finish() }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAddFactura)
            .setOnClickListener { startActivity(Intent(this, AddFacturaActivity::class.java)) }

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

        viewModel.loadFacturas()

        lifecycleScope.launch {
            viewModel.facturas.collect { list ->
                adapter.updateList(list)
                toggleEmptyState(list.isEmpty())
            }
        }

        lifecycleScope.launch {
            viewModel.operationResult.collect { msg ->
                if (msg != null) {
                    Toast.makeText(this@FacturacionActivity, msg, Toast.LENGTH_SHORT).show()
                    viewModel.clearResult()
                }
            }
        }
    }

    private fun toggleEmptyState(isEmpty: Boolean) {
        findViewById<TextView>(R.id.tvEmptyFacturas).visibility = if (isEmpty) View.VISIBLE else View.GONE
        findViewById<RecyclerView>(R.id.rvFacturas).visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    override fun onResume() {
        super.onResume()
        viewModel.loadFacturas()
    }
}