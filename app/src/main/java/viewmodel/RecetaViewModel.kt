package com.ivan.recetasapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ivan.recetasapp.data.Receta
import com.ivan.recetasapp.data.RecetaDatabase
import com.ivan.recetasapp.data.RecetaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class RecetaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: RecetaRepository
    val allRecetas: Flow<List<Receta>>

    init {
        val recetaDao = RecetaDatabase.getDatabase(application).recetaDao()
        repository = RecetaRepository(recetaDao)
        allRecetas = repository.allRecetas
        
        // Sincronizar con la API al iniciar
        viewModelScope.launch {
            repository.syncWithApi()
        }
    }

    fun getRecetaById(id: Int): Flow<Receta?> {
        return repository.getRecetaById(id)
    }

    fun insertReceta(receta: Receta) {
        viewModelScope.launch {
            repository.insert(receta)
        }
    }

    fun updateReceta(receta: Receta) {
        viewModelScope.launch {
            repository.update(receta)
        }
    }

    fun deleteReceta(receta: Receta) {
        viewModelScope.launch {
            repository.delete(receta)
        }
    }

    fun deleteRecetaById(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    // Función para sincronizar manualmente con la API
    fun syncWithApi() {
        viewModelScope.launch {
            repository.syncWithApi()
        }
    }
}