package com.ivan.recetasapp.data

import android.util.Log
import com.ivan.recetasapp.data.api.RecetaApiModel
import com.ivan.recetasapp.data.api.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import java.util.UUID

class RecetaRepository(private val recetaDao: RecetaDao) {
    private val apiService = RetrofitClient.apiService
    private val TAG = "RecetaRepository"
    
    // HashMap para mapear IDs locales con IDs de la API
    private val idMap = mutableMapOf<Int, String>()

    // Obtener todas las recetas desde la base de datos local
    val allRecetas: Flow<List<Receta>> = recetaDao.getAllRecetas()
    
    // Sincronizar con la API
    suspend fun syncWithApi() {
        try {
            Log.d(TAG, "Iniciando sincronización con API...")
            val response = apiService.getRecetas()
            if (response.isSuccessful) {
                val apiRecetas = response.body() ?: emptyList()
                Log.d(TAG, "Recetas obtenidas de la API: ${apiRecetas.size}")
                
                // Obtener recetas locales existentes
                val recetasLocales = recetaDao.getAllRecetas().first()
                Log.d(TAG, "Recetas locales existentes: ${recetasLocales.size}")
                
                // Convertir y guardar en caché local
                apiRecetas.forEach { apiReceta ->
                    val localReceta = apiReceta.toReceta()
                    
                    // Verificar si ya existe una receta con ese nombre
                    val exists = recetasLocales.any { it.nombre == localReceta.nombre }
                    
                    if (!exists) {
                        recetaDao.insert(localReceta)
                        Log.d(TAG, "Receta guardada en local: ${localReceta.nombre}")
                        
                        // Mapear el ID después de insertar
                        val recetasActualizadas = recetaDao.getAllRecetas().first()
                        recetasActualizadas.find { it.nombre == localReceta.nombre }?.let {
                            idMap[it.id] = apiReceta.id
                            Log.d(TAG, "Mapeado ID local ${it.id} -> API ${apiReceta.id}")
                        }
                    } else {
                        Log.d(TAG, "Receta '${localReceta.nombre}' ya existe localmente")
                    }
                }
                Log.d(TAG, "Sincronización completada exitosamente")
            } else {
                Log.e(TAG, "Error en API: ${response.code()}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Excepción al sincronizar: ${e.message}", e)
        }
    }

    fun getRecetaById(id: Int): Flow<Receta?> {
        return recetaDao.getRecetaById(id)
    }

    suspend fun insert(receta: Receta) {
        try {
            // Crear en la API
            val apiReceta = receta.toApiModel()
            val response = apiService.createReceta(apiReceta)
            
            if (response.isSuccessful) {
                val createdReceta = response.body()
                Log.d(TAG, "Receta creada en API: ${createdReceta?.id}")
                
                // Guardar en caché local
                recetaDao.insert(receta)
                
                // Mapear IDs
                createdReceta?.let {
                    val recetas = recetaDao.getAllRecetas().first()
                    recetas.find { r -> r.nombre == receta.nombre }?.let { localReceta ->
                        idMap[localReceta.id] = it.id
                    }
                }
            } else {
                Log.e(TAG, "Error al crear en API: ${response.code()}")
                // Si falla API, solo guardar local
                recetaDao.insert(receta)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Excepción al insertar: ${e.message}")
            // Si falla, solo guardar local
            recetaDao.insert(receta)
        }
    }

    suspend fun update(receta: Receta) {
        try {
            // Obtener ID de la API si existe
            val apiId = idMap[receta.id]
            
            if (apiId != null) {
                // Actualizar en la API
                val apiReceta = receta.toApiModel(apiId)
                val response = apiService.updateReceta(apiId, apiReceta)
                
                if (response.isSuccessful) {
                    Log.d(TAG, "Receta actualizada en API: $apiId")
                } else {
                    Log.e(TAG, "Error al actualizar en API: ${response.code()}")
                }
            }
            
            // Actualizar en caché local
            recetaDao.update(receta)
        } catch (e: Exception) {
            Log.e(TAG, "Excepción al actualizar: ${e.message}")
            // Si falla, solo actualizar local
            recetaDao.update(receta)
        }
    }

    suspend fun delete(receta: Receta) {
        try {
            // Obtener ID de la API si existe
            val apiId = idMap[receta.id]
            
            if (apiId != null) {
                // Eliminar de la API
                val response = apiService.deleteReceta(apiId)
                
                if (response.isSuccessful) {
                    Log.d(TAG, "Receta eliminada de API: $apiId")
                    idMap.remove(receta.id)
                } else {
                    Log.e(TAG, "Error al eliminar de API: ${response.code()}")
                }
            }
            
            // Eliminar de caché local
            recetaDao.delete(receta)
        } catch (e: Exception) {
            Log.e(TAG, "Excepción al eliminar: ${e.message}")
            // Si falla, solo eliminar local
            recetaDao.delete(receta)
        }
    }

    suspend fun deleteById(id: Int) {
        try {
            val apiId = idMap[id]
            
            if (apiId != null) {
                val response = apiService.deleteReceta(apiId)
                if (response.isSuccessful) {
                    idMap.remove(id)
                }
            }
            
            recetaDao.deleteById(id)
        } catch (e: Exception) {
            Log.e(TAG, "Excepción al eliminar por ID: ${e.message}")
            recetaDao.deleteById(id)
        }
    }
    
    // Funciones de conversión
    private fun RecetaApiModel.toReceta(): Receta {
        return Receta(
            id = 0, // Room auto-generará el ID local
            nombre = this.nombre,
            imagen = this.imagen,
            ingredientes = "", // La API no tiene ingredientes separados
            instrucciones = this.instrucciones,
            tiempoPreparacion = this.tiempo,
            dificultad = "Media", // Valor por defecto
            categoria = this.categoria
        )
    }
    
    private fun Receta.toApiModel(apiId: String? = null): RecetaApiModel {
        return RecetaApiModel(
            id = apiId ?: UUID.randomUUID().toString(),
            nombre = this.nombre,
            imagen = this.imagen,
            tiempo = this.tiempoPreparacion,
            instrucciones = this.instrucciones,
            categoria = this.categoria
        )
    }
}