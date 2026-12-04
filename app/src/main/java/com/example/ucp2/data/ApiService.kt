package com.example.ucp2.data

import com.example.ucp2.Model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    // Sesuaikan path dan body login dengan dokumentasi Postman.
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    // CRUD katalog - sesuaikan nama route sesuai backend.
    @GET("katalog")
    suspend fun getKatalog(): Response<List<Katalog>>

    @GET("katalog/{id}")
    suspend fun getKatalogById(@Path("id") id: Int): Response<Katalog>

    @POST("katalog")
    suspend fun createKatalog(@Body request: KatalogRequest): Response<Katalog>

    @PUT("katalog/{id}")
    suspend fun updateKatalog(
        @Path("id") id: Int,
        @Body request: KatalogRequest
    ): Response<Katalog>

    @DELETE("katalog/{id}")
    suspend fun deleteKatalog(@Path("id") id: Int): Response<ApiMessage>
}
