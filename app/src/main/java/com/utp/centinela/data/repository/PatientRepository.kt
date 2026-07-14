package com.utp.centinela.data.repository

import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.model.Patient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PatientRepository(private val db: AppDatabase) {

    suspend fun getAll(): List<Patient> = withContext(Dispatchers.IO) { db.getAllPatients() }

    suspend fun insert(p: Patient): Long = withContext(Dispatchers.IO) { db.insertPatient(p) }

    suspend fun update(p: Patient): Int = withContext(Dispatchers.IO) { db.updatePatient(p) }

    suspend fun delete(id: Long): Int = withContext(Dispatchers.IO) { db.deletePatient(id) }

    // Elimina el paciente junto con todo su historial clínico asociado
    suspend fun deleteCascade(id: Long): Int = withContext(Dispatchers.IO) { db.deletePatientCascade(id) }
}