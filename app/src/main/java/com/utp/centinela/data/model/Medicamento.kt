package com.utp.centinela.data.model

data class Medicamento(
    val id: Long = 0,
    val nombre: String,
    val lote: String,
    val cantidad: Int,
    val vencimiento: String
)