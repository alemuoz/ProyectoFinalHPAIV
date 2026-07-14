package com.utp.centinela.data.repository

import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.model.Cita
import com.utp.centinela.util.DateUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CitaRepository(private val db: AppDatabase) {

    // Se ordena en memoria con DateUtils porque SQLite ordena "fecha" como texto,
    // lo cual no respeta el orden cronológico real entre meses distintos
    suspend fun getAll(): List<Cita> = withContext(Dispatchers.IO) {
        db.getAllCitas().sortedBy { DateUtils.parseCitaMillis(it.fecha, it.hora) }
    }

    suspend fun insert(c: Cita): Long = withContext(Dispatchers.IO) { db.insertCita(c) }

    suspend fun update(c: Cita): Int = withContext(Dispatchers.IO) { db.updateCita(c) }

    suspend fun delete(id: Long): Int = withContext(Dispatchers.IO) { db.deleteCita(id) }
}