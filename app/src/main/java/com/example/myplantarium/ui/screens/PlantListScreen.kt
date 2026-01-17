package com.example.myplantarium.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.myplantarium.HistoryActivity
import com.example.myplantarium.model.Tanaman
import com.example.myplantarium.ui.components.TanamanItem
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantListScreen(
    isAdmin: Boolean, 
    onNavigateToDetail: (Tanaman) -> Unit,
    onNavigateToAddPlant: () -> Unit
) {
    var plantList by remember { mutableStateOf<List<Tanaman>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }

    LaunchedEffect(searchQuery) {
        try {
            isLoading = true
            if (searchQuery.isNotEmpty()) delay(500)

            val collectionRef = db.collection("plants")
            
            val task = if (searchQuery.isBlank()) {
                collectionRef.get()
            } else {
                collectionRef
                    .whereGreaterThanOrEqualTo("nama", searchQuery)
                    .whereLessThanOrEqualTo("nama", searchQuery + "\uf8ff")
                    .get()
            }

            task.addOnSuccessListener { result ->
                val plants = ArrayList<Tanaman>()
                for (document in result) {
                    val plant = document.toObject(Tanaman::class.java)
                    plant.id_tanaman = document.id
                    plants.add(plant)
                }
                plantList = plants
                isLoading = false
                errorMessage = null
            }.addOnFailureListener { e ->
                errorMessage = "Gagal memuat data: ${e.message}"
                isLoading = false
            }
            
        } catch (e: Exception) {
            errorMessage = "Gagal memuat data. Periksa koneksi internet Anda."
            isLoading = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Katalog Tanaman") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Cari nama tanaman...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )

                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isLoading -> CircularProgressIndicator()
                        errorMessage != null -> Text(text = errorMessage!!)
                        plantList.isEmpty() -> Text(text = "Belum ada data tanaman")
                        else -> {
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                items(plantList) { tanaman ->
                                    TanamanItem(
                                        tanaman = tanaman, 
                                        onDetailClick = { onNavigateToDetail(tanaman) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Tombol riwayat hanya untuk User (Opsional, Admin juga bisa lihat jika mau)
                Button(
                    onClick = { context.startActivity(Intent(context, HistoryActivity::class.java)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("Riwayat Pembelian")
                }
            }
        }

        // KEMBALIKAN LOGIKA: Tombol (+) HANYA muncul jika isAdmin = true
        if (isAdmin) {
            FloatingActionButton(
                onClick = onNavigateToAddPlant,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 90.dp, end = 16.dp),
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = Color.White
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah Tanaman")
            }
        }
    }
}
