package com.example.myplantarium

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myplantarium.api.ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HistoryActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check login status
        val sharedPreferences = getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
        val isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false)
        val userId = sharedPreferences.getInt("user_id", -1)

        if (!isLoggedIn || userId == -1) {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        setContentView(R.layout.activity_history)

        val rvHistory = findViewById<RecyclerView>(R.id.rv_history)
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        // REQ-Portability: Use GridLayout for tablets, LinearLayout for phones
        val screenWidthDp = resources.configuration.screenWidthDp
        if (screenWidthDp >= 600) { // A common breakpoint for tablets
            rvHistory.layoutManager = GridLayoutManager(this, 2)
        } else {
            rvHistory.layoutManager = LinearLayoutManager(this)
        }

        // Fetch history data
        CoroutineScope(Dispatchers.IO).launch {
            withContext(Dispatchers.Main) {
                progressBar.visibility = View.VISIBLE
            }
            try {
                val history = ApiClient.apiService.getHistory(userId)
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    val adapter = HistoryAdapter(history)
                    rvHistory.adapter = adapter
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    Toast.makeText(this@HistoryActivity, "Gagal memuat riwayat", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
