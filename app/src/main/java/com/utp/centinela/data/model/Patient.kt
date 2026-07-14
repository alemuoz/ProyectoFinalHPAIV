package com.utp.centinela.data.model

data class Patient(
    val id: Long = 0,
    val nombre: String,
    val cedula: String,
    val edad: Int,
    val tipoSangre: String,
    val estado: String,
    val ultimaVisita: String,
    val fotoUri: String? = null
)