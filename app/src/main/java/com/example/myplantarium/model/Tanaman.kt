package com.example.myplantarium.model

data class Tanaman(
    var id_tanaman: String = "",
    var nama: String = "",
    var jenis: String = "",
    var harga: Double = 0.0,
    var stok: Int = 0,
    var deskripsi_perawatan: String = "",
    var imageUrl: String = ""
)