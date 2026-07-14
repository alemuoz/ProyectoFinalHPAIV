package com.utp.centinela

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.model.Patient
import com.utp.centinela.data.repository.PatientRepository
import com.utp.centinela.util.DateUtils
import kotlinx.coroutines.launch
import java.io.File

class AddEditPatientActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_PATIENT_ID = "patient_id"
        const val EXTRA_PATIENT_NOMBRE = "patient_nombre"
        const val EXTRA_PATIENT_CEDULA = "patient_cedula"
        const val EXTRA_PATIENT_EDAD = "patient_edad"
        const val EXTRA_PATIENT_SANGRE = "patient_sangre"
        const val EXTRA_PATIENT_ESTADO = "patient_estado"
        const val EXTRA_PATIENT_VISITA = "patient_visita"
        const val EXTRA_PATIENT_FOTO = "patient_foto"
        const val EXTRA_IS_EDIT = "is_edit"
        const val EXTRA_DELETED = "deleted"
    }

    private var patientId: Long = 0
    private var isEdit = false
    private var photoUri: String? = null
    private var cameraTempUri: Uri? = null

    private lateinit var ivPhoto: ImageView
    private lateinit var tvPhotoPlaceholder: TextView
    private lateinit var patientRepo: PatientRepository

    private val takePictureLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && cameraTempUri != null) {
            photoUri = cameraTempUri.toString()
            showPhoto(cameraTempUri!!)
        }
    }

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val savedUri = copyImageToInternalStorage(uri)
            if (savedUri != null) {
                photoUri = savedUri.toString()
                showPhoto(savedUri)
            } else {
                Toast.makeText(this, "No se pudo cargar la imagen", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private val requestCameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchCamera()
        else Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_patient)

        patientRepo = PatientRepository(AppDatabase(this))

        isEdit = intent.getBooleanExtra(EXTRA_IS_EDIT, false)
        patientId = intent.getLongExtra(EXTRA_PATIENT_ID, 0)

        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        val etNombre = findViewById<TextInputEditText>(R.id.etNombre)
        val etCedula = findViewById<TextInputEditText>(R.id.etCedula)
        val etEdad = findViewById<TextInputEditText>(R.id.etEdad)
        val spinnerSangre = findViewById<Spinner>(R.id.spinnerSangre)
        val spinnerEstado = findViewById<Spinner>(R.id.spinnerEstado)
        val etVisita = findViewById<TextInputEditText>(R.id.etVisita)
        val btnDelete = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnDeletePatient)
        ivPhoto = findViewById(R.id.ivPhoto)
        tvPhotoPlaceholder = findViewById(R.id.tvPhotoPlaceholder)

        DateUtils.attachDatePicker(this, etVisita)

        val sangreOptions = listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-")
        spinnerSangre.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_item, sangreOptions).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        val estadoOptions = listOf("Activo", "Inactivo", "Nuevo")
        spinnerEstado.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_item, estadoOptions).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        if (isEdit) {
            tvTitle.text = "Editar paciente"
            etNombre.setText(intent.getStringExtra(EXTRA_PATIENT_NOMBRE))
            etCedula.setText(intent.getStringExtra(EXTRA_PATIENT_CEDULA))
            etEdad.setText(intent.getIntExtra(EXTRA_PATIENT_EDAD, 0).toString())
            etVisita.setText(intent.getStringExtra(EXTRA_PATIENT_VISITA))
            btnDelete.visibility = View.VISIBLE

            val sangreIdx = sangreOptions.indexOf(intent.getStringExtra(EXTRA_PATIENT_SANGRE))
            if (sangreIdx >= 0) spinnerSangre.setSelection(sangreIdx)

            val estadoIdx = estadoOptions.indexOf(intent.getStringExtra(EXTRA_PATIENT_ESTADO))
            if (estadoIdx >= 0) spinnerEstado.setSelection(estadoIdx)

            val existingFoto = intent.getStringExtra(EXTRA_PATIENT_FOTO)
            if (!existingFoto.isNullOrEmpty()) {
                photoUri = existingFoto
                showPhoto(Uri.parse(existingFoto))
            }
        }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAddPhoto)
            .setOnClickListener { showPhotoOptions() }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCancel)
            .setOnClickListener { setResult(Activity.RESULT_CANCELED); finish() }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSave)
            .setOnClickListener {
                val nombre = etNombre.text.toString().trim()
                val cedula = etCedula.text.toString().trim()
                val edadStr = etEdad.text.toString().trim()
                val visita = etVisita.text.toString().trim()

                if (nombre.isEmpty() || cedula.isEmpty() || edadStr.isEmpty() || visita.isEmpty()) {
                    Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val patient = Patient(
                    id = patientId,
                    nombre = nombre,
                    cedula = cedula,
                    edad = edadStr.toIntOrNull() ?: 0,
                    tipoSangre = spinnerSangre.selectedItem.toString(),
                    estado = spinnerEstado.selectedItem.toString(),
                    ultimaVisita = visita,
                    fotoUri = photoUri
                )

                val resultIntent = Intent().apply {
                    putExtra(EXTRA_PATIENT_ID, patient.id)
                    putExtra(EXTRA_PATIENT_NOMBRE, patient.nombre)
                    putExtra(EXTRA_PATIENT_CEDULA, patient.cedula)
                    putExtra(EXTRA_PATIENT_EDAD, patient.edad)
                    putExtra(EXTRA_PATIENT_SANGRE, patient.tipoSangre)
                    putExtra(EXTRA_PATIENT_ESTADO, patient.estado)
                    putExtra(EXTRA_PATIENT_VISITA, patient.ultimaVisita)
                    putExtra(EXTRA_PATIENT_FOTO, patient.fotoUri)
                    putExtra(EXTRA_IS_EDIT, isEdit)
                }
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            }

        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Eliminar paciente")
                .setMessage("Se eliminará también todo el historial clínico de este paciente. Esta acción no se puede deshacer. ¿Deseas continuar?")
                .setPositiveButton("Eliminar") { _, _ ->
                    lifecycleScope.launch {
                        patientRepo.deleteCascade(patientId)
                        val resultIntent = Intent().apply {
                            putExtra(EXTRA_DELETED, true)
                        }
                        setResult(Activity.RESULT_OK, resultIntent)
                        finish()
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun showPhotoOptions() {
        val options = arrayOf("Tomar foto", "Elegir de galería", "Cancelar")
        AlertDialog.Builder(this)
            .setTitle("Foto del paciente")
            .setItems(options) { dialog, which ->
                when (which) {
                    0 -> checkCameraPermissionAndLaunch()
                    1 -> pickImageLauncher.launch("image/*")
                    else -> dialog.dismiss()
                }
            }
            .show()
    }

    private fun checkCameraPermissionAndLaunch() {
        val hasPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (hasPermission) launchCamera()
        else requestCameraPermission.launch(Manifest.permission.CAMERA)
    }

    private fun launchCamera() {
        val photoDir = File(filesDir, "patient_photos").apply { mkdirs() }
        val photoFile = File(photoDir, "photo_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            this, "${packageName}.fileprovider", photoFile
        )
        cameraTempUri = uri
        takePictureLauncher.launch(uri)
    }

    private fun copyImageToInternalStorage(sourceUri: Uri): Uri? {
        return try {
            val photoDir = File(filesDir, "patient_photos").apply { mkdirs() }
            val destFile = File(photoDir, "gallery_${System.currentTimeMillis()}.jpg")
            contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            FileProvider.getUriForFile(this, "${packageName}.fileprovider", destFile)
        } catch (e: Exception) {
            null
        }
    }

    private fun showPhoto(uri: Uri) {
        try {
            ivPhoto.setImageURI(uri)
            ivPhoto.visibility = ImageView.VISIBLE
            tvPhotoPlaceholder.visibility = TextView.GONE
        } catch (e: Exception) {
            ivPhoto.visibility = ImageView.GONE
            tvPhotoPlaceholder.visibility = TextView.VISIBLE
        }
    }
}