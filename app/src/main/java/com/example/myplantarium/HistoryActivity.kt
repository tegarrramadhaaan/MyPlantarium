package com.example.myplantarium

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class HistoryActivity : AppCompatActivity() {

    private lateinit var rvHistory: RecyclerView
    private lateinit var progressBar: ProgressBar
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val currentUser = auth.currentUser
        if (currentUser == null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val userId = currentUser.uid
        Log.d("HistoryActivity", "User Login ID: $userId")

        rvHistory = findViewById(R.id.rv_history)
        progressBar = findViewById(R.id.progressBar)
        rvHistory.layoutManager = LinearLayoutManager(this)

        fetchHistoryData(userId)
    }

    private fun fetchHistoryData(userId: String) {
        progressBar.visibility = View.VISIBLE

        db.collection("orders")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { documents ->
                progressBar.visibility = View.GONE
                val transactionList = ArrayList<Transaction>()

                for (document in documents) {
                    try {
                        // Membaca data secara manual untuk menghindari error tipe data angka (Long vs Double)
                        val transaction = Transaction(
                            orderId = document.id,
                            userId = document.getString("userId") ?: "",
                            plantName = document.getString("plantName") ?: "",
                            totalPrice = document.get("totalPrice")?.toString()?.toDoubleOrNull() ?: 0.0,
                            recipientName = document.getString("recipientName") ?: "",
                            address = document.getString("address") ?: "",
                            phone = document.getString("phone") ?: "",
                            paymentMethod = document.getString("paymentMethod") ?: "",
                            status = document.getString("status") ?: "PENDING",
                            timestamp = document.getTimestamp("timestamp")
                        )
                        transactionList.add(transaction)
                    } catch (e: Exception) {
                        Log.e("HistoryActivity", "Gagal memproses dokumen ${document.id}: ${e.message}")
                    }
                }

                if (transactionList.isEmpty()) {
                    Toast.makeText(this, "Tidak ada riwayat untuk ID Anda", Toast.LENGTH_SHORT).show()
                } else {
                    val sortedList = transactionList.sortedByDescending { it.timestamp }
                    rvHistory.adapter = HistoryAdapter(sortedList)
                }
            }
            .addOnFailureListener { e ->
                progressBar.visibility = View.GONE
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
