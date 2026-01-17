package com.example.myplantarium

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myplantarium.api.ApiClient
import com.example.myplantarium.api.CartItem
import com.example.myplantarium.api.CheckoutRequest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CheckoutActivity : AppCompatActivity() {

    // Assume cartItems are passed from CartActivity
    private var cartItems: ArrayList<CartItem> = arrayListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_checkout)

        // Retrieve cart items from intent
        cartItems = intent.getParcelableArrayListExtra("cart_items") ?: arrayListOf()

        val etName = findViewById<EditText>(R.id.et_name)
        val etAddress = findViewById<EditText>(R.id.et_address)
        val etPhone = findViewById<EditText>(R.id.et_phone)
        val btnConfirmPurchase = findViewById<Button>(R.id.btn_confirm_purchase)

        btnConfirmPurchase.setOnClickListener {
            val name = etName.text.toString().trim()
            val address = etAddress.text.toString().trim()
            val phone = etPhone.text.toString().trim()

            if (name.isEmpty() || address.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Harap isi semua kolom", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val sharedPreferences = getSharedPreferences("login_prefs", Context.MODE_PRIVATE)
            val userId = sharedPreferences.getInt("user_id", -1)

            if (userId == -1) {
                Toast.makeText(this, "Error: User tidak ditemukan", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val checkoutRequest = CheckoutRequest(
                userId = userId,
                items = cartItems,
                recipientName = name,
                shippingAddress = address
            )

            // Perform checkout
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val response = ApiClient.apiService.checkout(checkoutRequest)
                    withContext(Dispatchers.Main) {
                        if (response.status == "success") {
                            showSuccessDialog(response.message)
                        } else {
                            showFailureDialog(response.message)
                        }
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        showFailureDialog("Gagal terhubung ke server")
                    }
                }
            }
        }
    }

    private fun showSuccessDialog(message: String) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_success, null)
        val dialogBuilder = AlertDialog.Builder(this).setView(dialogView).setCancelable(false)
        val successDialog = dialogBuilder.create()

        val tvSuccessMessage = dialogView.findViewById<TextView>(R.id.tv_success_message)
        tvSuccessMessage.text = message

        val btnOk = dialogView.findViewById<Button>(R.id.btn_ok)
        btnOk.setOnClickListener {
            successDialog.dismiss()
            finish() // Go back to the previous activity
        }
        successDialog.show()
    }

    private fun showFailureDialog(message: String) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_failure, null)
        val dialogBuilder = AlertDialog.Builder(this).setView(dialogView).setCancelable(false)
        val failureDialog = dialogBuilder.create()

        val tvFailureMessage = dialogView.findViewById<TextView>(R.id.tv_failure_message)
        tvFailureMessage.text = message

        val btnOk = dialogView.findViewById<Button>(R.id.btn_ok)
        btnOk.setOnClickListener {
            failureDialog.dismiss()
        }
        failureDialog.show()
    }
}