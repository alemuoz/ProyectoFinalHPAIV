package com.utp.centinela.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.utp.centinela.data.model.HistorialEntry
import com.utp.centinela.data.repository.HistorialRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HistorialViewModel(private val repo: HistorialRepository) : ViewModel() {

    private val _entries = MutableStateFlow<List<HistorialEntry>>(emptyList())
    val entries: StateFlow<List<HistorialEntry>> = _entries.asStateFlow()

    private var currentPacienteId: Long = 0

    fun loadForPaciente(pacienteId: Long) {
        currentPacienteId = pacienteId
        viewModelScope.launch {
            _entries.value = repo.getByPaciente(pacienteId)
        }
    }

    fun addEntry(h: HistorialEntry) {
        viewModelScope.launch {
            repo.insert(h)
            _entries.value = repo.getByPaciente(currentPacienteId)
        }
    }

    fun deleteEntry(id: Long) {
        viewModelScope.launch {
            repo.delete(id)
            _entries.value = repo.getByPaciente(currentPacienteId)
        }
    }
}