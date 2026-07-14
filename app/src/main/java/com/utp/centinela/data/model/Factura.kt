package com.utp.centinela.data.model

data class Factura(
    val id: Long = 0,
    val pacienteNombre: String,
    val servicios: String,
    val subtotal: Double,
    val itbms: Double,
    val total: Double,
    val fecha: String,
    val estado: String
)