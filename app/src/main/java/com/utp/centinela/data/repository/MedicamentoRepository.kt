package com.utp.centinela.data.repository

import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.model.Medicamento
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MedicamentoRepository(private val db: AppDatabase) {

    suspend fun getAll(): List<Medicamento> = withContext(Dispatchers.IO) { db.getAllMedicamentos() }

    suspend fun insert(m: Medicamento): Long = withContext(Dispatchers.IO) { db.insertMedicamento(m) }

    suspend fun update(m: Medicamento): Int = withContext(Dispatchers.IO) { db.updateMedicamento(m) }

    suspend fun delete(id: Long): Int = withContext(Dispatchers.IO) { db.deleteMedicamento(id) }
}