package com.ivan.recetasapp.data.api

import com.google.gson.annotations.SerializedName
import java.util.UUID

data class RecetaApiModel(
    @SerializedName("id")
    val id: String = UUID.randomUUID().toString(),
    @SerializedName("nombre")
    val nombre: String,
    @SerializedName("imagen")
    val imagen: String,
    @SerializedName("tiempo")
    val tiempo: Int,
    @SerializedName("instrucciones")
    val instrucciones: String,
    @SerializedName("categoria")
    val categoria: String
)
