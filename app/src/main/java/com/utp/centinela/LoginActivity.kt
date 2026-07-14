package com.utp.centinela

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import com.utp.centinela.data.repository.PrefsRepository

class LoginActivity : AppCompatActivity() {

    private lateinit var prefsRepo: PrefsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        prefsRepo = PrefsRepository(this)

        // Si tiene sesión guardada, ir directo al Dashboard
        if (prefsRepo.isRemembered() && prefsRepo.getUsername().isNotEmpty()) {
            goToDashboard()
            return
        }

        val etUsername = findViewById<TextInputEditText>(R.id.etUsername)
        val etPassword = findViewById<TextInputEditText>(R.id.etPassword)
        val cbRemember = findViewById<MaterialCheckBox>(R.id.cbRemember)

        // Precargar usuario si había uno guardado
        etUsername.setText(prefsRepo.getUsername())

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnLogin)
            .setOnClickListener {
                val user = etUsername.text.toString().trim()
                val pass = etPassword.text.toString().trim()

                if (user.isEmpty() || pass.isEmpty()) {
                    Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                // Validación simple (en producción sería contra BD)
                if (pass.length < 4) {
                    Toast.makeText(this, "Contraseña incorrecta", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val role = when {
                    user.contains("admin", ignoreCase = true) -> "Administrador"
                    user.contains("dr", ignoreCase = true) -> "Médico"
                    else -> "Recepcionista"
                }

                prefsRepo.saveSession(user, role, cbRemember.isChecked)
                goToDashboard()
            }
    }

    private fun goToDashboard() {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }
}