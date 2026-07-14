package com.utp.centinela.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.utp.centinela.data.repository.CitaRepository
import com.utp.centinela.data.repository.FacturaRepository
import com.utp.centinela.data.repository.HistorialRepository
import com.utp.centinela.data.repository.MedicamentoRepository
import com.utp.centinela.data.repository.PatientRepository

class PatientViewModelFactory(private val repo: PatientRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return PatientViewModel(repo) as T
    }
}

class CitaViewModelFactory(private val repo: CitaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return CitaViewModel(repo) as T
    }
}

class HistorialViewModelFactory(private val repo: HistorialRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return HistorialViewModel(repo) as T
    }
}

class MedicamentoViewModelFactory(private val repo: MedicamentoRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return MedicamentoViewModel(repo) as T
    }
}

class FacturaViewModelFactory(private val repo: FacturaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        @Suppress("UNCHECKED_CAST")
        return FacturaViewModel(repo) as T
    }
}