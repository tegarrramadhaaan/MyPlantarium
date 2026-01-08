package com.example.myplantarium.model

data class Tanaman(
    val id_tanaman: Int,
    val nama: String,
    val jenis: String,
    val harga: Double,
    val stok: Int,
    val deskripsi_perawatan: String
)