package com.example.myplantarium.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cart_items")
data class CartItem(
    @PrimaryKey
    val id_tanaman: Int,
    val nama: String,
    val harga: Double,
    var quantity: Int
)
