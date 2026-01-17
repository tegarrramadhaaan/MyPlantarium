package com.example.myplantarium.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myplantarium.model.Tanaman
import com.example.myplantarium.ui.theme.GreenPlantarium
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    tanaman: Tanaman, 
    onCheckoutSuccess: (orderId: String) -> Unit, 
    onBackClick: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedPayment by remember { mutableStateOf("QRIS") } // Default QRIS
    var isProcessing by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    val auth = remember { FirebaseAuth.getInstance() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenPlantarium)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Ringkasan Pesanan", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = tanaman.nama)
                    Text(text = "Rp ${String.format("%,.0f", tanaman.harga)}", fontWeight = FontWeight.Bold)
                }
            }

            Text(text = "Data Pengiriman", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nama Lengkap") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Alamat Lengkap") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Nomor HP") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))

            Text(text = "Metode Pembayaran", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            
            // Opsi QRIS
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedPayment = "QRIS" },
                border = if (selectedPayment == "QRIS") BorderStroke(2.dp, GreenPlantarium) else null,
                colors = CardDefaults.cardColors(containerColor = if (selectedPayment == "QRIS") GreenPlantarium.copy(alpha = 0.1f) else MaterialTheme.colorScheme.surface)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = if (selectedPayment == "QRIS") GreenPlantarium else Color.Gray)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = "QRIS", fontWeight = FontWeight.Bold)
                        Text(text = "Bayar otomatis pakai Dana, OVO, ShopeePay, dll", fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (name.isBlank() || address.isBlank() || phone.isBlank()) {
                        Toast.makeText(context, "Harap lengkapi semua data!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    isProcessing = true
                    val orderId = UUID.randomUUID().toString().substring(0, 8).uppercase()
                    val orderData = mapOf(
                        "orderId" to orderId,
                        "userId" to (auth.currentUser?.uid ?: "anonymous"),
                        "plantName" to tanaman.nama,
                        "totalPrice" to tanaman.harga,
                        "recipientName" to name,
                        "address" to address,
                        "phone" to phone,
                        "paymentMethod" to selectedPayment,
                        "status" to "PENDING",
                        "timestamp" to com.google.firebase.Timestamp.now()
                    )

                    db.collection("orders").document(orderId).set(orderData)
                        .addOnSuccessListener {
                            onCheckoutSuccess(orderId)
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(context, "Gagal: ${e.message}", Toast.LENGTH_SHORT).show()
                            isProcessing = false
                        }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPlantarium),
                enabled = !isProcessing
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                } else {
                    Text("Bayar Sekarang", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
