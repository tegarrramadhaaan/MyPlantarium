package com.example.myplantarium.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myplantarium.R
import com.example.myplantarium.ui.theme.GreenPlantarium

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentInstructionScreen(orderId: String, totalPrice: Double, onFinish: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pembayaran", color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenPlantarium)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Scan QRIS untuk Membayar", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            
            // Simulasi Kode QR (Menggunakan placeholder icon atau image)
            Box(
                modifier = Modifier
                    .size(250.dp)
                    .background(Color.White, shape = MaterialTheme.shapes.medium)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Ganti dengan gambar QRIS asli jika ada di drawable
                Icon(
                    painter = painterResource(id = R.drawable.ic_launcher_background), // Placeholder
                    contentDescription = "QRIS Code",
                    modifier = Modifier.fillMaxSize(),
                    tint = Color.Black
                )
                Text("QRIS SIMULASI", color = Color.Gray, fontWeight = FontWeight.Bold)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = GreenPlantarium.copy(alpha = 0.1f))
            ) {
                Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "Total Tagihan", fontSize = 14.sp)
                    Text(
                        text = "Rp ${String.format("%,.0f", totalPrice)}",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = GreenPlantarium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "Order ID: #$orderId", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Text(
                text = "Silakan simpan kode QR di atas dan lakukan pembayaran melalui aplikasi e-wallet favorit Anda.",
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                color = Color.DarkGray
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPlantarium)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Saya Sudah Bayar")
            }
        }
    }
}
