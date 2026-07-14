package com.utp.centinela.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.utp.centinela.data.model.Patient
import com.utp.centinela.data.repository.PatientRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PatientViewModel(private val repo: PatientRepository) : ViewModel() {

    private val _patients = MutableStateFlow<List<Patient>>(emptyList())
    val patients: StateFlow<List<Patient>> = _patients.asStateFlow()

    private val _operationResult = MutableStateFlow<String?>(null)
    val operationResult: StateFlow<String?> = _operationResult.asStateFlow()

    fun loadPatients() {
        viewModelScope.launch {
            _patients.value = repo.getAll()
        }
    }

    fun addPatient(p: Patient) {
        viewModelScope.launch {
            repo.insert(p)
            _patients.value = repo.getAll()
            _operationResult.value = "Paciente agregado correctamente"
        }
    }

    fun updatePatient(p: Patient) {
        viewModelScope.launch {
            repo.update(p)
            _patients.value = repo.getAll()
            _operationResult.value = "Paciente actualizado correctamente"
        }
    }

    fun deletePatient(id: Long) {
        viewModelScope.launch {
            repo.delete(id)
            _patients.value = repo.getAll()
            _operationResult.value = "Paciente eliminado"
        }
    }

    fun clearResult() { _operationResult.value = null }
}