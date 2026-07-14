package com.utp.centinela.data.repository

import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.model.HistorialEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class HistorialRepository(private val db: AppDatabase) {

    suspend fun getByPaciente(pacienteId: Long): List<HistorialEntry> =
        withContext(Dispatchers.IO) { db.getHistorialByPaciente(pacienteId) }

    suspend fun insert(h: HistorialEntry): Long =
        withContext(Dispatchers.IO) { db.insertHistorial(h) }

    suspend fun delete(id: Long): Int =
        withContext(Dispatchers.IO) { db.deleteHistorial(id) }
}