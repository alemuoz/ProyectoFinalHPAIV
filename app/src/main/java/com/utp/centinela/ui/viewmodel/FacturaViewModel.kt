package com.utp.centinela.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.utp.centinela.data.model.Factura
import com.utp.centinela.data.repository.FacturaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FacturaViewModel(private val repo: FacturaRepository) : ViewModel() {

    private val _facturas = MutableStateFlow<List<Factura>>(emptyList())
    val facturas: StateFlow<List<Factura>> = _facturas.asStateFlow()

    private val _operationResult = MutableStateFlow<String?>(null)
    val operationResult: StateFlow<String?> = _operationResult.asStateFlow()

    fun loadFacturas() {
        viewModelScope.launch {
            _facturas.value = repo.getAll()
        }
    }

    fun addFactura(f: Factura) {
        viewModelScope.launch {
            repo.insert(f)
            _facturas.value = repo.getAll()
            _operationResult.value = "Factura generada correctamente"
        }
    }

    fun deleteFactura(id: Long) {
        viewModelScope.launch {
            repo.delete(id)
            _facturas.value = repo.getAll()
            _operationResult.value = "Factura eliminada"
        }
    }

    fun clearResult() { _operationResult.value = null }
}