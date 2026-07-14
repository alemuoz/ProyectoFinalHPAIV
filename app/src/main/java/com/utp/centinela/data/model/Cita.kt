package com.utp.centinela.data.model

data class Cita(
    val id: Long = 0,
    val pacienteNombre: String,
    val medico: String,
    val fecha: String,
    val hora: String,
    val motivo: String,
    val estado: String
)