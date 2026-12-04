package com.example.ucp2.data

import com.example.ucp2.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // GANTI sesuai alamat backend. Emulator: 10.0.2.2, HP fisik: IP LAN komputer.
    private const val BASE_URL = "http://10.0.2.2:3000/"

    fun create(tokenManager: TokenManager): ApiService {

        val authInterceptor = Interceptor { chain ->

            val token = runBlocking {
                tokenManager.getToken()
            }

            val request = chain.request().newBuilder().apply {

                if (!token.isNullOrBlank()) {
                    addHeader("Authorization", "Bearer $token")
                }

                addHeader("Accept", "application/json")

            }.build()

            chain.proceed(request)
        }

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
