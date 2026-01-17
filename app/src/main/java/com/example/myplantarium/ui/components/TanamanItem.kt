package com.example.myplantarium.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.myplantarium.R
import com.example.myplantarium.model.Tanaman

@Composable
fun TanamanItem(tanaman: Tanaman, onDetailClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Menampilkan Gambar menggunakan URL (via Coil)
            if (tanaman.imageUrl.isNotEmpty()) {
                Image(
                    painter = rememberAsyncImagePainter(tanaman.imageUrl),
                    contentDescription = tanaman.nama,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                // Gambar default jika URL kosong
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_background),
                    contentDescription = tanaman.nama,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentScale = ContentScale.Crop
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = tanaman.nama,
                color = Color(0xFF2E7D32),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Rp ${String.format("%,.0f", tanaman.harga)}",
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onDetailClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "Detail")
            }
        }
    }
}
