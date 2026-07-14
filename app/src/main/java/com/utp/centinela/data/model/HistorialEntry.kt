package com.utp.centinela.data.model

data class HistorialEntry(
    val id: Long = 0,
    val pacienteId: Long,
    val medico: String,
    val diagnostico: String,
    val tratamiento: String,
    val fecha: String,
    val urgencia: String
)