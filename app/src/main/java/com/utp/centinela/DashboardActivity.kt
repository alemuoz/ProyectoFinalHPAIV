package com.utp.centinela

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.model.Cita
import com.utp.centinela.data.model.Medicamento
import com.utp.centinela.data.repository.CitaRepository
import com.utp.centinela.data.repository.MedicamentoRepository
import com.utp.centinela.data.repository.PrefsRepository
import com.utp.centinela.ui.adapter.MedicamentoAdapter
import com.utp.centinela.ui.viewmodel.CitaViewModel
import com.utp.centinela.ui.viewmodel.CitaViewModelFactory
import com.utp.centinela.ui.viewmodel.MedicamentoViewModel
import com.utp.centinela.ui.viewmodel.MedicamentoViewModelFactory
import com.utp.centinela.util.DateUtils
import kotlinx.coroutines.launch

class DashboardActivity : AppCompatActivity() {

    private lateinit var prefsRepo: PrefsRepository
    private lateinit var tvDistance: TextView

    private val clinicLat = 8.9936
    private val clinicLng = -79.5197

    private lateinit var locationManager: LocationManager

    private val citaViewModel: CitaViewModel by viewModels {
        CitaViewModelFactory(CitaRepository(AppDatabase(this)))
    }

    private val medViewModel: MedicamentoViewModel by viewModels {
        MedicamentoViewModelFactory(MedicamentoRepository(AppDatabase(this)))
    }

    private var lastCitas: List<Cita> = emptyList()
    private var lastMedicamentos: List<Medicamento> = emptyList()

    private val requestLocationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) getCurrentLocationAndCalculate()
        else Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        prefsRepo = PrefsRepository(this)
        locationManager = getSystemService(LOCATION_SERVICE) as LocationManager
        tvDistance = findViewById(R.id.tvDistance)

        val username = prefsRepo.getUsername()
        val role = prefsRepo.getRole()
        val displayName = when (role) {
            "Médico" -> "Dr. ${username.replaceFirstChar { it.uppercase() }}"
            else -> username.replaceFirstChar { it.uppercase() }
        }
        findViewById<TextView>(R.id.tvWelcome).text = displayName

        val initials = username.split(".")
            .take(2).joinToString("") { it.firstOrNull()?.uppercase() ?: "" }
            .ifEmpty { username.take(2).uppercase() }
        findViewById<TextView>(R.id.tvAvatarHeader).text = initials

        findViewById<LinearLayout>(R.id.btnNavPacientes).setOnClickListener {
            startActivity(Intent(this, PatientsActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.tabPacientes).setOnClickListener {
            startActivity(Intent(this, PatientsActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnNavCitas).setOnClickListener {
            startActivity(Intent(this, CitasActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.tabCitas).setOnClickListener {
            startActivity(Intent(this, CitasActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnNavInventario).setOnClickListener {
            startActivity(Intent(this, InventarioActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnNavHistorial).setOnClickListener {
            startActivity(Intent(this, PatientsHistorialActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnNavFacturacion).setOnClickListener {
            startActivity(Intent(this, FacturacionActivity::class.java))
        }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnVerMasCitas)
            .setOnClickListener {
                startActivity(Intent(this, CitasActivity::class.java))
            }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCalcDistance)
            .setOnClickListener { checkLocationPermissionAndCalculate() }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnLocation)
            .setOnClickListener {
                val uri = Uri.parse("geo:$clinicLat,$clinicLng?q=The+Panama+Clinic,Panama+City")
                val intent = Intent(Intent.ACTION_VIEW, uri)

                if (intent.resolveActivity(packageManager) != null) {
                    startActivity(intent)
                } else {
                    val webIntent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://maps.google.com/?q=The+Panama+Clinic+Panama+City")
                    )
                    startActivity(webIntent)
                }
            }

        findViewById<LinearLayout>(R.id.tabConfig).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Cerrar sesión")
                .setMessage("¿Deseas salir de tu cuenta?")
                .setPositiveButton("Cerrar sesión") { _, _ ->
                    prefsRepo.clearSession()
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        citaViewModel.loadCitas()
        medViewModel.loadMedicamentos()

        lifecycleScope.launch {
            citaViewModel.citas.collect { citas ->
                lastCitas = citas
                updateMetrics()
                renderProximasCitas(citas)
            }
        }

        lifecycleScope.launch {
            medViewModel.medicamentos.collect { meds ->
                lastMedicamentos = meds
                updateMetrics()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        citaViewModel.loadCitas()
        medViewModel.loadMedicamentos()
    }

    private fun updateMetrics() {
        val hoy = lastCitas.count { DateUtils.isSameAsToday(it.fecha) }
        val pendientes = lastCitas.count { it.estado == "Pendiente" }
        val alertas = lastMedicamentos.count { it.cantidad <= MedicamentoAdapter.STOCK_CRITICO }

        findViewById<TextView>(R.id.tvCitasHoy).text = hoy.toString()
        findViewById<TextView>(R.id.tvPendientes).text = pendientes.toString()
        findViewById<TextView>(R.id.tvAlertas).text = alertas.toString()
    }

    private fun renderProximasCitas(citas: List<Cita>) {
        val container = findViewById<LinearLayout>(R.id.layoutProximasCitas)
        val emptyView = findViewById<TextView>(R.id.tvNoCitas)
        val btnMore = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnVerMasCitas)

        container.removeAllViews()

        val hoyMillis = DateUtils.startOfTodayMillis()
        val futuras = citas
            .filter { it.estado != "Cancelada" }
            .map { it to DateUtils.parseCitaMillis(it.fecha, it.hora) }
            .filter { it.second >= hoyMillis }
            .sortedBy { it.second }
            .map { it.first }

        if (futuras.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            btnMore.visibility = View.GONE
            return
        }

        emptyView.visibility = View.GONE

        val toShow = futuras.take(4)
        val inflater = LayoutInflater.from(this)
        for (cita in toShow) {
            val view = inflater.inflate(R.layout.item_cita_preview, container, false)
            view.findViewById<TextView>(R.id.tvPreviewHora).text = cita.hora
            view.findViewById<TextView>(R.id.tvPreviewPaciente).text = cita.pacienteNombre
            view.findViewById<TextView>(R.id.tvPreviewDetalle).text = "${cita.medico} · ${cita.motivo}"

            val tvEstado = view.findViewById<TextView>(R.id.tvPreviewEstado)
            tvEstado.text = cita.estado
            val (bg, txt) = when (cita.estado) {
                "Confirmada" -> Pair(getColor(R.color.estado_activo_bg), getColor(R.color.estado_activo_text))
                "Completada" -> Pair(getColor(R.color.estado_inactivo_bg), getColor(R.color.estado_inactivo_text))
                else -> Pair(getColor(R.color.estado_nuevo_bg), getColor(R.color.estado_nuevo_text))
            }
            tvEstado.setBackgroundColor(bg)
            tvEstado.setTextColor(txt)

            container.addView(view)
        }

        btnMore.visibility = if (futuras.size > toShow.size) View.VISIBLE else View.GONE
    }

    private fun checkLocationPermissionAndCalculate() {
        val hasPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) getCurrentLocationAndCalculate()
        else requestLocationPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    private fun getCurrentLocationAndCalculate() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED) return

        tvDistance.text = "Buscando ubicación..."

        val providers = locationManager.getProviders(true)
        var lastKnown: Location? = null
        for (provider in providers) {
            val loc = locationManager.getLastKnownLocation(provider)
            if (loc != null && (lastKnown == null || loc.accuracy < lastKnown.accuracy)) {
                lastKnown = loc
            }
        }

        if (lastKnown != null) {
            calculateAndShowDistance(lastKnown)
        }

        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                calculateAndShowDistance(location)
                locationManager.removeUpdates(this)
            }
        }

        try {
            val provider = when {
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                else -> null
            }

            if (provider != null) {
                locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            } else if (lastKnown == null) {
                tvDistance.text = "Activa el GPS del dispositivo"
            }
        } catch (e: SecurityException) {
            tvDistance.text = "Permiso de ubicación requerido"
        }
    }

    private fun calculateAndShowDistance(userLocation: Location) {
        val clinicLocation = Location("clinic").apply {
            latitude = clinicLat
            longitude = clinicLng
        }
        val distanceMeters = userLocation.distanceTo(clinicLocation)
        val distanceKm = distanceMeters / 1000

        tvDistance.text = if (distanceKm < 1) {
            "${distanceMeters.toInt()} m de la clínica"
        } else {
            "%.1f km de la clínica".format(distanceKm)
        }
    }
}