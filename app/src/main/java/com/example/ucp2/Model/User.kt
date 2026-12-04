package com.example.ucp2.Model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class User(
    val id: Int? = null,
    val name: String? = null,
    val email: String? = null
)

/*
 * Sesuaikan nama properti token/user dengan JSON response login dari API dosen.
 * Gson membaca token dari key "token" dan user dari key "user".
 */
data class LoginResponse(
    @SerializedName("token") val token: String? = null,
    @SerializedName("accessToken") val accessToken: String? = null,
    val user: User? = null,
    val message: String? = null
) {
    fun getJwt(): String? = token ?: accessToken
}
