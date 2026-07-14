package com.utp.centinela

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.model.Factura
import com.utp.centinela.data.repository.FacturaRepository
import com.utp.centinela.util.DateUtils
import kotlinx.coroutines.launch

class AddFacturaActivity : AppCompatActivity() {

    private lateinit var repo: FacturaRepository
    private lateinit var container: LinearLayout
    private lateinit var tvSubtotal: TextView
    private lateinit var tvItbms: TextView
    private lateinit var tvTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_factura)

        repo = FacturaRepository(AppDatabase(this))
        container = findViewById(R.id.llServiciosContainer)
        tvSubtotal = findViewById(R.id.tvFacSubtotal)
        tvItbms = findViewById(R.id.tvFacItbms)
        tvTotal = findViewById(R.id.tvFacTotalPreview)

        val etFecha = findViewById<TextInputEditText>(R.id.etFacFecha)
        DateUtils.attachDatePicker(this, etFecha)

        val spinnerEstado = findViewById<Spinner>(R.id.spinnerFacEstado)
        val estadoOptions = listOf("Pendiente", "Pagada")
        spinnerEstado.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_item, estadoOptions).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        // Arranca con una fila de servicio vacía
        addServiceRow()

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAddServicio)
            .setOnClickListener { addServiceRow() }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancelFactura)
            .setOnClickListener { finish() }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnGenerarFactura)
            .setOnClickListener { guardarFactura(spinnerEstado, etFecha) }
    }

    private fun addServiceRow() {
        val row = LayoutInflater.from(this).inflate(R.layout.item_factura_service_row, container, false)

        val etMonto = row.findViewById<TextInputEditText>(R.id.etServicioMonto)
        etMonto.addTextChangedListener(object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) = recalcularTotales()
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
        })

        row.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnRemoveServicio)
            .setOnClickListener {
                if (container.childCount > 1) {
                    container.removeView(row)
                    recalcularTotales()
                } else {
                    Toast.makeText(this, "Debe haber al menos un servicio", Toast.LENGTH_SHORT).show()
                }
            }

        container.addView(row)
    }

    private fun recalcularTotales() {
        var subtotal = 0.0
        for (i in 0 until container.childCount) {
            val row = container.getChildAt(i)
            val etMonto = row.findViewById<TextInputEditText>(R.id.etServicioMonto)
            val monto = etMonto.text.toString().toDoubleOrNull() ?: 0.0
            subtotal += monto
        }
        val itbms = subtotal * 0.07
        val total = subtotal + itbms

        tvSubtotal.text = "$%.2f".format(subtotal)
        tvItbms.text = "$%.2f".format(itbms)
        tvTotal.text = "$%.2f".format(total)
    }

    private fun guardarFactura(spinnerEstado: Spinner, etFecha: TextInputEditText) {
        val paciente = findViewById<TextInputEditText>(R.id.etFacPaciente).text.toString().trim()
        val fecha = etFecha.text.toString().trim()

        if (paciente.isEmpty() || fecha.isEmpty()) {
            Toast.makeText(this, "Completa el paciente y la fecha", Toast.LENGTH_SHORT).show()
            return
        }

        val serviciosDescritos = mutableListOf<String>()
        var subtotal = 0.0

        for (i in 0 until container.childCount) {
            val row = container.getChildAt(i)
            val nombre = row.findViewById<TextInputEditText>(R.id.etServicioNombre).text.toString().trim()
            val montoStr = row.findViewById<TextInputEditText>(R.id.etServicioMonto).text.toString().trim()
            val monto = montoStr.toDoubleOrNull() ?: 0.0

            if (nombre.isNotEmpty() && monto > 0) {
                serviciosDescritos.add("$nombre ($%.2f)".format(monto))
                subtotal += monto
            }
        }

        if (serviciosDescritos.isEmpty()) {
            Toast.makeText(this, "Agrega al menos un servicio válido", Toast.LENGTH_SHORT).show()
            return
        }

        val itbms = subtotal * 0.07
        val total = subtotal + itbms

        val factura = Factura(
            pacienteNombre = paciente,
            servicios = serviciosDescritos.joinToString(", "),
            subtotal = subtotal,
            itbms = itbms,
            total = total,
            fecha = fecha,
            estado = spinnerEstado.selectedItem.toString()
        )

        lifecycleScope.launch {
            repo.insert(factura)
            finish()
        }
    }
}