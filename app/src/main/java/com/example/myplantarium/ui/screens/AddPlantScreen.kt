package com.example.myplantarium.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import com.example.myplantarium.model.Tanaman
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPlantScreen(onPlantAdded: () -> Unit) {
    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var stok by remember { mutableStateOf("") }
    var deskripsi by remember { mutableStateOf("") }
    var imageUrl by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val db = remember { FirebaseFirestore.getInstance() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Tambah Tanaman Baru") }) }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Preview Gambar dari URL
            if (imageUrl.isNotEmpty()) {
                Image(
                    painter = rememberAsyncImagePainter(imageUrl),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    contentScale = ContentScale.Crop
                )
            }

            OutlinedTextField(
                value = imageUrl, 
                onValueChange = { imageUrl = it }, 
                label = { Text("Link URL Foto Tanaman") }, 
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("https://example.com/foto.jpg") }
            )

            OutlinedTextField(value = nama, onValueChange = { nama = it }, label = { Text("Nama Tanaman") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = jenis, onValueChange = { jenis = it }, label = { Text("Jenis") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = harga, onValueChange = { harga = it }, label = { Text("Harga") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = stok, onValueChange = { stok = it }, label = { Text("Stok") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = deskripsi, onValueChange = { deskripsi = it }, label = { Text("Deskripsi Perawatan") }, modifier = Modifier.fillMaxWidth(), minLines = 3)

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (nama.isBlank() || harga.isBlank() || imageUrl.isBlank()) {
                        Toast.makeText(context, "Nama, Harga, dan URL Foto wajib diisi!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    isSaving = true
                    coroutineScope.launch {
                        try {
                            val newPlant = Tanaman(
                                nama = nama,
                                jenis = jenis,
                                harga = harga.toDoubleOrNull() ?: 0.0,
                                stok = stok.toIntOrNull() ?: 0,
                                deskripsi_perawatan = deskripsi,
                                imageUrl = imageUrl
                            )

                            db.collection("plants").add(newPlant)
                                .addOnSuccessListener {
                                    Toast.makeText(context, "Berhasil disimpan!", Toast.LENGTH_SHORT).show()
                                    onPlantAdded()
                                }
                                .addOnFailureListener { e ->
                                    Toast.makeText(context, "Gagal: ${e.message}", Toast.LENGTH_LONG).show()
                                    isSaving = false
                                }
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                            isSaving = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isSaving
            ) {
                if (isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Simpan Tanaman")
                }
            }

            // PENTING: Tambahkan Spacer di paling bawah agar tidak tertutup tombol biru MainActivity
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}
