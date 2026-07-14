package com.utp.centinela.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.utp.centinela.data.model.Cita
import com.utp.centinela.data.model.Factura
import com.utp.centinela.data.model.HistorialEntry
import com.utp.centinela.data.model.Medicamento
import com.utp.centinela.data.model.Patient

class AppDatabase(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        const val DB_NAME = "centinela.db"
        const val DB_VERSION = 6

        const val TABLE_PATIENTS = "pacientes"
        const val COL_ID = "id"
        const val COL_NOMBRE = "nombre"
        const val COL_CEDULA = "cedula"
        const val COL_EDAD = "edad"
        const val COL_SANGRE = "tipo_sangre"
        const val COL_ESTADO = "estado"
        const val COL_VISITA = "ultima_visita"
        const val COL_FOTO = "foto_uri"

        const val TABLE_CITAS = "citas"
        const val COL_CITA_ID = "id"
        const val COL_CITA_PACIENTE = "paciente_nombre"
        const val COL_CITA_MEDICO = "medico"
        const val COL_CITA_FECHA = "fecha"
        const val COL_CITA_HORA = "hora"
        const val COL_CITA_MOTIVO = "motivo"
        const val COL_CITA_ESTADO = "estado"

        const val TABLE_HISTORIAL = "historial_clinico"
        const val COL_HIST_ID = "id"
        const val COL_HIST_PACIENTE_ID = "paciente_id"
        const val COL_HIST_MEDICO = "medico"
        const val COL_HIST_DIAGNOSTICO = "diagnostico"
        const val COL_HIST_TRATAMIENTO = "tratamiento"
        const val COL_HIST_FECHA = "fecha"
        const val COL_HIST_URGENCIA = "urgencia"

        const val TABLE_INVENTARIO = "inventario"
        const val COL_INV_ID = "id"
        const val COL_INV_NOMBRE = "nombre"
        const val COL_INV_LOTE = "lote"
        const val COL_INV_CANTIDAD = "cantidad"
        const val COL_INV_VENCIMIENTO = "vencimiento"

        const val TABLE_FACTURAS = "facturas"
        const val COL_FAC_ID = "id"
        const val COL_FAC_PACIENTE = "paciente_nombre"
        const val COL_FAC_SERVICIOS = "servicios"
        const val COL_FAC_SUBTOTAL = "subtotal"
        const val COL_FAC_ITBMS = "itbms"
        const val COL_FAC_TOTAL = "total"
        const val COL_FAC_FECHA = "fecha"
        const val COL_FAC_ESTADO = "estado"
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_PATIENTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NOMBRE TEXT NOT NULL,
                $COL_CEDULA TEXT NOT NULL,
                $COL_EDAD INTEGER NOT NULL,
                $COL_SANGRE TEXT NOT NULL,
                $COL_ESTADO TEXT NOT NULL,
                $COL_VISITA TEXT NOT NULL,
                $COL_FOTO TEXT
            )
        """.trimIndent())

        createCitasTable(db)
        createHistorialTable(db)
        createInventarioTable(db)
        createFacturasTable(db)
    }

    private fun createCitasTable(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_CITAS (
                $COL_CITA_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_CITA_PACIENTE TEXT NOT NULL,
                $COL_CITA_MEDICO TEXT NOT NULL,
                $COL_CITA_FECHA TEXT NOT NULL,
                $COL_CITA_HORA TEXT NOT NULL,
                $COL_CITA_MOTIVO TEXT NOT NULL,
                $COL_CITA_ESTADO TEXT NOT NULL
            )
        """.trimIndent())
    }

    private fun createHistorialTable(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_HISTORIAL (
                $COL_HIST_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_HIST_PACIENTE_ID INTEGER NOT NULL,
                $COL_HIST_MEDICO TEXT NOT NULL,
                $COL_HIST_DIAGNOSTICO TEXT NOT NULL,
                $COL_HIST_TRATAMIENTO TEXT NOT NULL,
                $COL_HIST_FECHA TEXT NOT NULL,
                $COL_HIST_URGENCIA TEXT NOT NULL
            )
        """.trimIndent())
    }

    private fun createInventarioTable(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_INVENTARIO (
                $COL_INV_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_INV_NOMBRE TEXT NOT NULL,
                $COL_INV_LOTE TEXT NOT NULL,
                $COL_INV_CANTIDAD INTEGER NOT NULL,
                $COL_INV_VENCIMIENTO TEXT NOT NULL
            )
        """.trimIndent())
    }

    private fun createFacturasTable(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE $TABLE_FACTURAS (
                $COL_FAC_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_FAC_PACIENTE TEXT NOT NULL,
                $COL_FAC_SERVICIOS TEXT NOT NULL,
                $COL_FAC_SUBTOTAL REAL NOT NULL,
                $COL_FAC_ITBMS REAL NOT NULL,
                $COL_FAC_TOTAL REAL NOT NULL,
                $COL_FAC_FECHA TEXT NOT NULL,
                $COL_FAC_ESTADO TEXT NOT NULL
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {
        if (old < 2) {
            db.execSQL("ALTER TABLE $TABLE_PATIENTS ADD COLUMN $COL_FOTO TEXT")
        }
        if (old < 3) {
            createCitasTable(db)
        }
        if (old < 4) {
            createHistorialTable(db)
        }
        if (old < 5) {
            createInventarioTable(db)
        }
        if (old < 6) {
            createFacturasTable(db)
        }
    }

    // ---------- Pacientes ----------

    fun insertPatient(p: Patient): Long = writableDatabase.insert(TABLE_PATIENTS, null, toValues(p))

    fun updatePatient(p: Patient): Int =
        writableDatabase.update(TABLE_PATIENTS, toValues(p), "$COL_ID=?", arrayOf(p.id.toString()))

    fun deletePatient(id: Long): Int =
        writableDatabase.delete(TABLE_PATIENTS, "$COL_ID=?", arrayOf(id.toString()))

    fun deletePatientCascade(id: Long): Int {
        writableDatabase.delete(TABLE_HISTORIAL, "$COL_HIST_PACIENTE_ID=?", arrayOf(id.toString()))
        return writableDatabase.delete(TABLE_PATIENTS, "$COL_ID=?", arrayOf(id.toString()))
    }

    fun getAllPatients(): List<Patient> {
        val list = mutableListOf<Patient>()
        val cursor = readableDatabase.query(TABLE_PATIENTS, null, null, null, null, null, "$COL_ID DESC")
        cursor.use {
            while (it.moveToNext()) {
                val fotoIdx = it.getColumnIndexOrThrow(COL_FOTO)
                list.add(Patient(
                    id = it.getLong(it.getColumnIndexOrThrow(COL_ID)),
                    nombre = it.getString(it.getColumnIndexOrThrow(COL_NOMBRE)),
                    cedula = it.getString(it.getColumnIndexOrThrow(COL_CEDULA)),
                    edad = it.getInt(it.getColumnIndexOrThrow(COL_EDAD)),
                    tipoSangre = it.getString(it.getColumnIndexOrThrow(COL_SANGRE)),
                    estado = it.getString(it.getColumnIndexOrThrow(COL_ESTADO)),
                    ultimaVisita = it.getString(it.getColumnIndexOrThrow(COL_VISITA)),
                    fotoUri = if (it.isNull(fotoIdx)) null else it.getString(fotoIdx)
                ))
            }
        }
        return list
    }

    private fun toValues(p: Patient) = ContentValues().apply {
        put(COL_NOMBRE, p.nombre)
        put(COL_CEDULA, p.cedula)
        put(COL_EDAD, p.edad)
        put(COL_SANGRE, p.tipoSangre)
        put(COL_ESTADO, p.estado)
        put(COL_VISITA, p.ultimaVisita)
        put(COL_FOTO, p.fotoUri)
    }

    // ---------- Citas ----------

    fun insertCita(c: Cita): Long = writableDatabase.insert(TABLE_CITAS, null, toValues(c))

    fun updateCita(c: Cita): Int =
        writableDatabase.update(TABLE_CITAS, toValues(c), "$COL_CITA_ID=?", arrayOf(c.id.toString()))

    fun deleteCita(id: Long): Int =
        writableDatabase.delete(TABLE_CITAS, "$COL_CITA_ID=?", arrayOf(id.toString()))

    fun getAllCitas(): List<Cita> {
        val list = mutableListOf<Cita>()
        val cursor = readableDatabase.query(TABLE_CITAS, null, null, null, null, null, "$COL_CITA_ID DESC")
        cursor.use {
            while (it.moveToNext()) {
                list.add(Cita(
                    id = it.getLong(it.getColumnIndexOrThrow(COL_CITA_ID)),
                    pacienteNombre = it.getString(it.getColumnIndexOrThrow(COL_CITA_PACIENTE)),
                    medico = it.getString(it.getColumnIndexOrThrow(COL_CITA_MEDICO)),
                    fecha = it.getString(it.getColumnIndexOrThrow(COL_CITA_FECHA)),
                    hora = it.getString(it.getColumnIndexOrThrow(COL_CITA_HORA)),
                    motivo = it.getString(it.getColumnIndexOrThrow(COL_CITA_MOTIVO)),
                    estado = it.getString(it.getColumnIndexOrThrow(COL_CITA_ESTADO))
                ))
            }
        }
        return list
    }

    private fun toValues(c: Cita) = ContentValues().apply {
        put(COL_CITA_PACIENTE, c.pacienteNombre)
        put(COL_CITA_MEDICO, c.medico)
        put(COL_CITA_FECHA, c.fecha)
        put(COL_CITA_HORA, c.hora)
        put(COL_CITA_MOTIVO, c.motivo)
        put(COL_CITA_ESTADO, c.estado)
    }

    // ---------- Historial clínico ----------

    fun insertHistorial(h: HistorialEntry): Long = writableDatabase.insert(TABLE_HISTORIAL, null, toValues(h))

    fun deleteHistorial(id: Long): Int =
        writableDatabase.delete(TABLE_HISTORIAL, "$COL_HIST_ID=?", arrayOf(id.toString()))

    fun getHistorialByPaciente(pacienteId: Long): List<HistorialEntry> {
        val list = mutableListOf<HistorialEntry>()
        val cursor = readableDatabase.query(
            TABLE_HISTORIAL, null,
            "$COL_HIST_PACIENTE_ID=?", arrayOf(pacienteId.toString()),
            null, null, "$COL_HIST_ID DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(HistorialEntry(
                    id = it.getLong(it.getColumnIndexOrThrow(COL_HIST_ID)),
                    pacienteId = it.getLong(it.getColumnIndexOrThrow(COL_HIST_PACIENTE_ID)),
                    medico = it.getString(it.getColumnIndexOrThrow(COL_HIST_MEDICO)),
                    diagnostico = it.getString(it.getColumnIndexOrThrow(COL_HIST_DIAGNOSTICO)),
                    tratamiento = it.getString(it.getColumnIndexOrThrow(COL_HIST_TRATAMIENTO)),
                    fecha = it.getString(it.getColumnIndexOrThrow(COL_HIST_FECHA)),
                    urgencia = it.getString(it.getColumnIndexOrThrow(COL_HIST_URGENCIA))
                ))
            }
        }
        return list
    }

    private fun toValues(h: HistorialEntry) = ContentValues().apply {
        put(COL_HIST_PACIENTE_ID, h.pacienteId)
        put(COL_HIST_MEDICO, h.medico)
        put(COL_HIST_DIAGNOSTICO, h.diagnostico)
        put(COL_HIST_TRATAMIENTO, h.tratamiento)
        put(COL_HIST_FECHA, h.fecha)
        put(COL_HIST_URGENCIA, h.urgencia)
    }

    // ---------- Inventario ----------

    fun insertMedicamento(m: Medicamento): Long = writableDatabase.insert(TABLE_INVENTARIO, null, toValues(m))

    fun updateMedicamento(m: Medicamento): Int =
        writableDatabase.update(TABLE_INVENTARIO, toValues(m), "$COL_INV_ID=?", arrayOf(m.id.toString()))

    fun deleteMedicamento(id: Long): Int =
        writableDatabase.delete(TABLE_INVENTARIO, "$COL_INV_ID=?", arrayOf(id.toString()))

    fun getAllMedicamentos(): List<Medicamento> {
        val list = mutableListOf<Medicamento>()
        val cursor = readableDatabase.query(TABLE_INVENTARIO, null, null, null, null, null, "$COL_INV_NOMBRE ASC")
        cursor.use {
            while (it.moveToNext()) {
                list.add(Medicamento(
                    id = it.getLong(it.getColumnIndexOrThrow(COL_INV_ID)),
                    nombre = it.getString(it.getColumnIndexOrThrow(COL_INV_NOMBRE)),
                    lote = it.getString(it.getColumnIndexOrThrow(COL_INV_LOTE)),
                    cantidad = it.getInt(it.getColumnIndexOrThrow(COL_INV_CANTIDAD)),
                    vencimiento = it.getString(it.getColumnIndexOrThrow(COL_INV_VENCIMIENTO))
                ))
            }
        }
        return list
    }

    private fun toValues(m: Medicamento) = ContentValues().apply {
        put(COL_INV_NOMBRE, m.nombre)
        put(COL_INV_LOTE, m.lote)
        put(COL_INV_CANTIDAD, m.cantidad)
        put(COL_INV_VENCIMIENTO, m.vencimiento)
    }

    // ---------- Facturación ----------

    fun insertFactura(f: Factura): Long = writableDatabase.insert(TABLE_FACTURAS, null, toValues(f))

    fun deleteFactura(id: Long): Int =
        writableDatabase.delete(TABLE_FACTURAS, "$COL_FAC_ID=?", arrayOf(id.toString()))

    fun getAllFacturas(): List<Factura> {
        val list = mutableListOf<Factura>()
        val cursor = readableDatabase.query(TABLE_FACTURAS, null, null, null, null, null, "$COL_FAC_ID DESC")
        cursor.use {
            while (it.moveToNext()) {
                list.add(Factura(
                    id = it.getLong(it.getColumnIndexOrThrow(COL_FAC_ID)),
                    pacienteNombre = it.getString(it.getColumnIndexOrThrow(COL_FAC_PACIENTE)),
                    servicios = it.getString(it.getColumnIndexOrThrow(COL_FAC_SERVICIOS)),
                    subtotal = it.getDouble(it.getColumnIndexOrThrow(COL_FAC_SUBTOTAL)),
                    itbms = it.getDouble(it.getColumnIndexOrThrow(COL_FAC_ITBMS)),
                    total = it.getDouble(it.getColumnIndexOrThrow(COL_FAC_TOTAL)),
                    fecha = it.getString(it.getColumnIndexOrThrow(COL_FAC_FECHA)),
                    estado = it.getString(it.getColumnIndexOrThrow(COL_FAC_ESTADO))
                ))
            }
        }
        return list
    }

    private fun toValues(f: Factura) = ContentValues().apply {
        put(COL_FAC_PACIENTE, f.pacienteNombre)
        put(COL_FAC_SERVICIOS, f.servicios)
        put(COL_FAC_SUBTOTAL, f.subtotal)
        put(COL_FAC_ITBMS, f.itbms)
        put(COL_FAC_TOTAL, f.total)
        put(COL_FAC_FECHA, f.fecha)
        put(COL_FAC_ESTADO, f.estado)
    }
}