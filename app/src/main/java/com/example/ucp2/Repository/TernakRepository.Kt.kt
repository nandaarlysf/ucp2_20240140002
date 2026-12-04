package com.example.ucp2.Repository

import com.example.ucp2.data.ApiService
import com.example.ucp2.local.TokenManager
import com.example.ucp2.Model.*

class TernakRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<LoginResponse> = runCatching {
        val response = api.login(LoginRequest(email, password))
        if (!response.isSuccessful) error("Login gagal: HTTP ${response.code()} ${response.errorBody()?.string().orEmpty()}")
        val body = response.body() ?: error("Response login kosong")
        val jwt = body.getJwt() ?: error("Token tidak ditemukan. Periksa format response login.")
        tokenManager.saveToken(jwt)
        body
    }

    suspend fun getKatalog(): Result<List<Katalog>> = runCatching {
        val response = api.getKatalog()
        if (!response.isSuccessful) error("Gagal memuat katalog: HTTP ${response.code()}")
        response.body() ?: emptyList()
    }

    suspend fun create(item: KatalogRequest): Result<Katalog> = runCatching {
        val r = api.createKatalog(item)
        if (!r.isSuccessful) error("Tambah gagal: HTTP ${r.code()} ${r.errorBody()?.string().orEmpty()}")
        r.body() ?: Katalog(nama = item.nama, jenis = item.jenis)
    }

    suspend fun update(id: Int, item: KatalogRequest): Result<Katalog> = runCatching {
        val r = api.updateKatalog(id, item)
        if (!r.isSuccessful) error("Update gagal: HTTP ${r.code()} ${r.errorBody()?.string().orEmpty()}")
        r.body() ?: Katalog(id = id, nama = item.nama, jenis = item.jenis)
    }

    suspend fun delete(id: Int): Result<Unit> = runCatching {
        val r = api.deleteKatalog(id)
        if (!r.isSuccessful) error("Hapus gagal: HTTP ${r.code()} ${r.errorBody()?.string().orEmpty()}")
        Unit
    }

    suspend fun logout() = tokenManager.clearToken()
}
