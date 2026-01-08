package com.example.myplantarium.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myplantarium.R
import com.example.myplantarium.api.ApiClient
import com.example.myplantarium.api.ApiInterface
import com.example.myplantarium.api.DeleteRequest
import com.example.myplantarium.model.Tanaman
import com.example.myplantarium.ui.theme.GreenPlantarium
import com.example.myplantarium.ui.theme.MyPlantariumTheme
import com.example.myplantarium.ui.theme.WhitePlantarium
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    tanaman: Tanaman,
    isAdmin: Boolean,
    onBeliClick: () -> Unit,
    onDeleteSuccess: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // REQ-13: Dialog Konfirmasi Hapus
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Konfirmasi") },
            text = { Text("apa kamu yakin?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        coroutineScope.launch {
                            try {
                                val apiService = ApiClient.getClient().create(ApiInterface::class.java)
                                val response = apiService.deleteTanaman(DeleteRequest(tanaman.id_tanaman))
                                if (response.status == "success") {
                                    Toast.makeText(context, "Tanaman berhasil dihapus", Toast.LENGTH_SHORT).show()
                                    onDeleteSuccess()
                                } else {
                                    Toast.makeText(context, "Gagal: ${response.message}", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) {
                    Text("Ya")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Tidak")
                }
            }
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(tanaman.nama) }) },
        content = {
            paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WhitePlantarium)
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_launcher_background), // Placeholder
                    contentDescription = tanaman.nama,
                    modifier = Modifier.fillMaxWidth().height(300.dp),
                    contentScale = ContentScale.Crop
                )

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = tanaman.nama, fontSize = 24.sp, color = GreenPlantarium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Rp ${String.format("%,.0f", tanaman.harga)}", fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Stok: ${tanaman.stok}")
                    Divider(modifier = Modifier.padding(vertical = 12.dp))
                    Text(text = "Informasi Perawatan:", fontWeight = FontWeight.Bold, color = GreenPlantarium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = tanaman.deskripsi_perawatan)

                    Spacer(modifier = Modifier.weight(1f))

                    // REQ-11, 12, 13: Tampilkan tombol berdasarkan hak akses
                    if (isAdmin) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { /* TODO: Navigasi ke AddPlantScreen dengan data tanaman */ },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                            ) {
                                Text("Edit")
                            }
                            Button(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Hapus")
                            }
                        }
                    } else {
                        Button(
                            onClick = onBeliClick,
                            modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GreenPlantarium)
                        ) {
                            Text("Beli Sekarang")
                        }
                    }
                }
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun DetailScreenAdminPreview() {
    val dummyTanaman = Tanaman(1, "Monstera", "Indoor", 250000.0, 15, "Siram tiap minggu.")
    MyPlantariumTheme {
        DetailScreen(tanaman = dummyTanaman, isAdmin = true, onBeliClick = {}, onDeleteSuccess = {})
    }
}
