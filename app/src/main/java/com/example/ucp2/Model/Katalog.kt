package com.example.ucp2.Model

import com.google.gson.annotations.SerializedName

/*
 * Field ini adalah model awal. Cocokkan dengan model Sequelize / response API.
 * Jika backend menggunakan nama berbeda, ubah @SerializedName.
 */
data class Katalog(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("nama") val nama: String = "",
    @SerializedName("jenis") val jenis: String = "",
    @SerializedName("umur") val umur: String? = null,
    @SerializedName("berat") val berat: Double? = null,
    @SerializedName("deskripsi") val deskripsi: String? = null,
    @SerializedName("gambarUrl") val gambarUrl: String? = null
)

data class KatalogRequest(
    val nama: String,
    val jenis: String,
    val umur: String?,
    val berat: Double?,
    val deskripsi: String?,
    val gambarUrl: String? = null
)

data class ApiMessage(val message: String? = null)
