package com.ivan.recetasapp.data.api

import retrofit2.Response
import retrofit2.http.*

interface RecetasApiService {
    
    @GET("api/recetas")
    suspend fun getRecetas(): Response<List<RecetaApiModel>>
    
    @GET("api/recetas/{id}")
    suspend fun getReceta(@Path("id") id: String): Response<RecetaApiModel>
    
    @POST("api/recetas")
    suspend fun createReceta(@Body receta: RecetaApiModel): Response<RecetaApiModel>
    
    @PUT("api/recetas/{id}")
    suspend fun updateReceta(
        @Path("id") id: String,
        @Body receta: RecetaApiModel
    ): Response<Unit>
    
    @DELETE("api/recetas/{id}")
    suspend fun deleteReceta(@Path("id") id: String): Response<Unit>
}
