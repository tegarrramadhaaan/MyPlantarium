package com.example.myplantarium

import com.google.firebase.Timestamp

data class Transaction(
    var orderId: String = "",
    var userId: String = "",
    var plantName: String = "",
    var totalPrice: Double = 0.0,
    var recipientName: String = "",
    var address: String = "",
    var phone: String = "",
    var paymentMethod: String = "", // Tambahkan ini agar cocok dengan Firestore
    var status: String = "PENDING",
    var timestamp: Timestamp? = null
)
