package com.ivan.recetasapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recetas")
data class Receta(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String,
    val imagen: String = "",
    val ingredientes: String,
    val instrucciones: String,
    val tiempoPreparacion: Int, // en minutos
    val dificultad: String, // Fácil, Media, Difícil
    val categoria: String // Desayuno, Comida, Cena, Postre
)