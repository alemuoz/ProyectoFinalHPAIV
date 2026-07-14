package com.utp.centinela.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.utp.centinela.data.model.Cita
import com.utp.centinela.data.repository.CitaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CitaViewModel(private val repo: CitaRepository) : ViewModel() {

    private val _citas = MutableStateFlow<List<Cita>>(emptyList())
    val citas: StateFlow<List<Cita>> = _citas.asStateFlow()

    private val _operationResult = MutableStateFlow<String?>(null)
    val operationResult: StateFlow<String?> = _operationResult.asStateFlow()

    fun loadCitas() {
        viewModelScope.launch {
            _citas.value = repo.getAll()
        }
    }

    fun addCita(c: Cita) {
        viewModelScope.launch {
            repo.insert(c)
            _citas.value = repo.getAll()
            _operationResult.value = "Cita agendada correctamente"
        }
    }

    fun updateCita(c: Cita) {
        viewModelScope.launch {
            repo.update(c)
            _citas.value = repo.getAll()
            _operationResult.value = "Cita actualizada"
        }
    }

    fun deleteCita(id: Long) {
        viewModelScope.launch {
            repo.delete(id)
            _citas.value = repo.getAll()
            _operationResult.value = "Cita cancelada"
        }
    }

    fun clearResult() { _operationResult.value = null }
}