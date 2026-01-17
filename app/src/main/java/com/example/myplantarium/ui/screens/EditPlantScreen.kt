package com.example.myplantarium.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myplantarium.ui.theme.GreenPlantarium
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPlantScreen(plantId: String, onNavigateBack: () -> Unit) {
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current

    var name by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var priceString by remember { mutableStateOf("") }
    var stokString by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    // State untuk scroll
    val scrollState = rememberScrollState()

    // 1. AMBIL DATA LAMA
    LaunchedEffect(plantId) {
        db.collection("plants").document(plantId).get()
            .addOnSuccessListener { document ->
                if (document != null && document.exists()) {
                    name = document.getString("nama") ?: ""
                    jenis = document.getString("jenis") ?: ""
                    val price = document.getDouble("harga") ?: 0.0
                    priceString = price.toString()
                    val stok = document.getLong("stok") ?: 0L
                    stokString = stok.toString()
                    description = document.getString("deskripsi_perawatan") ?: ""
                }
                isLoading = false
            }
            .addOnFailureListener {
                Toast.makeText(context, "Gagal memuat data!", Toast.LENGTH_SHORT).show()
                isLoading = false
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Tanaman") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GreenPlantarium, titleContentColor = MaterialTheme.colorScheme.onPrimary, navigationIconContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            // Tambahkan .verticalScroll(scrollState) agar bisa discroll
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(scrollState), 
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Tanaman") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = jenis,
                    onValueChange = { jenis = it },
                    label = { Text("Jenis") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = priceString,
                    onValueChange = { priceString = it },
                    label = { Text("Harga") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = stokString,
                    onValueChange = { stokString = it },
                    label = { Text("Stok") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Deskripsi Perawatan") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val priceDouble = priceString.toDoubleOrNull() ?: 0.0
                        val stokInt = stokString.toIntOrNull() ?: 0
                        
                        val updatedData = mapOf(
                            "nama" to name,
                            "jenis" to jenis,
                            "harga" to priceDouble,
                            "stok" to stokInt,
                            "deskripsi_perawatan" to description
                        )

                        db.collection("plants").document(plantId)
                            .update(updatedData)
                            .addOnSuccessListener {
                                Toast.makeText(context, "Data berhasil diupdate!", Toast.LENGTH_SHORT).show()
                                onNavigateBack()
                            }
                            .addOnFailureListener {
                                Toast.makeText(context, "Gagal update!", Toast.LENGTH_SHORT).show()
                            }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPlantarium)
                ) {
                    Text("Update Data")
                }
                
                // Tambahkan Spacer di paling bawah agar tidak tertutup tombol global
                Spacer(modifier = Modifier.height(100.dp))
            }
        }
    }
}
