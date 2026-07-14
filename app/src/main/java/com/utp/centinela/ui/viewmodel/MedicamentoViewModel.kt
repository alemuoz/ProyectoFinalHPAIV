package com.utp.centinela.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.utp.centinela.data.model.Medicamento
import com.utp.centinela.data.repository.MedicamentoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MedicamentoViewModel(private val repo: MedicamentoRepository) : ViewModel() {

    private val _medicamentos = MutableStateFlow<List<Medicamento>>(emptyList())
    val medicamentos: StateFlow<List<Medicamento>> = _medicamentos.asStateFlow()

    private val _operationResult = MutableStateFlow<String?>(null)
    val operationResult: StateFlow<String?> = _operationResult.asStateFlow()

    fun loadMedicamentos() {
        viewModelScope.launch {
            _medicamentos.value = repo.getAll()
        }
    }

    fun addMedicamento(m: Medicamento) {
        viewModelScope.launch {
            repo.insert(m)
            _medicamentos.value = repo.getAll()
            _operationResult.value = "Medicamento agregado"
        }
    }

    fun updateMedicamento(m: Medicamento) {
        viewModelScope.launch {
            repo.update(m)
            _medicamentos.value = repo.getAll()
            _operationResult.value = "Medicamento actualizado"
        }
    }

    fun deleteMedicamento(id: Long) {
        viewModelScope.launch {
            repo.delete(id)
            _medicamentos.value = repo.getAll()
            _operationResult.value = "Medicamento eliminado"
        }
    }

    fun clearResult() { _operationResult.value = null }
}