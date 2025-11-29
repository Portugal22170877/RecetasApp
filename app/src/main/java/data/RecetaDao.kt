package com.ivan.recetasapp.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface RecetaDao {
    @Query("SELECT * FROM recetas ORDER BY nombre ASC")
    fun getAllRecetas(): Flow<List<Receta>>

    @Query("SELECT * FROM recetas WHERE id = :id")
    fun getRecetaById(id: Int): Flow<Receta?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(receta: Receta)

    @Update
    suspend fun update(receta: Receta)

    @Delete
    suspend fun delete(receta: Receta)

    @Query("DELETE FROM recetas WHERE id = :id")
    suspend fun deleteById(id: Int)
}