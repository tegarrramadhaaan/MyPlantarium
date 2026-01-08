package com.example.myplantarium.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.myplantarium.api.ApiClient
import com.example.myplantarium.api.ApiInterface
import com.example.myplantarium.model.Tanaman
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlantScreen(onPlantAdded: () -> Unit) {
    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var stok by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = { TopAppBar(title = { Text("Tambah Tanaman Baru") }) }
    ) {
        paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Tanaman") })
            OutlinedTextField(value = jenis, onValueChange = { jenis = it }, label = { Text("Jenis") })
            OutlinedTextField(value = harga, onValueChange = { harga = it }, label = { Text("Harga") })
            OutlinedTextField(value = stok, onValueChange = { stok = it }, label = { Text("Stok") })
            OutlinedTextField(value = deskripsi, onValueChange = { deskripsi = it }, label = { Text("Deskripsi Perawatan") }, modifier = Modifier.weight(1f))

            Button(onClick = {
                // REQ-15: Validasi Input
                if (nama.isBlank() || harga.isBlank()) {
                    Toast.makeText(context, "Nama dan Harga tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                coroutineScope.launch {
                    try {
                        val apiService = ApiClient.getClient().create(ApiInterface::class.java)
                        val newPlant = Tanaman(
                            id_tanaman = 0, // ID akan di-generate oleh server
                            nama = nama,
                            jenis = jenis,
                            harga = harga.toDoubleOrNull() ?: 0.0,
                            stok = stok.toIntOrNull() ?: 0,
                            deskripsi_perawatan = deskripsi
                        )
                        val response = apiService.addTanaman(newPlant)
                        if (response.status == "success") {
                            Toast.makeText(context, "Tanaman berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                            onPlantAdded()
                        } else {
                            Toast.makeText(context, "Gagal: ${response.message}", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }

            }, modifier = Modifier.fillMaxWidth()) {
                Text("Simpan")
            }
        }
    }
}
