package com.utp.centinela.data.repository

import com.utp.centinela.data.local.AppDatabase
import com.utp.centinela.data.model.Factura
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FacturaRepository(private val db: AppDatabase) {

    suspend fun getAll(): List<Factura> = withContext(Dispatchers.IO) { db.getAllFacturas() }

    suspend fun insert(f: Factura): Long = withContext(Dispatchers.IO) { db.insertFactura(f) }

    suspend fun delete(id: Long): Int = withContext(Dispatchers.IO) { db.deleteFactura(id) }
}