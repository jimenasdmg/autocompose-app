package com.example.autocomposeapp.api

import retrofit2.http.*

interface ApiService {

    @GET("autos")
    suspend fun obtenerAutos(): List<AutoResponse>

    @GET("autos/{id}")
    suspend fun obtenerAutoPorId(
        @Path("id") id: String
    ): AutoResponse

    @POST("autos")
    suspend fun crearAuto(
        @Body auto: AutoRequest
    )

    @PUT("autos/{id}")
    suspend fun actualizarAuto(
        @Path("id") id: String,
        @Body auto: AutoRequest
    )

    @DELETE("autos/{id}")
    suspend fun eliminarAuto(
        @Path("id") id: String
    )
}