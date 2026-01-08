package com.example.myplantarium.ui.screens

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.myplantarium.api.ApiClient
import com.example.myplantarium.api.ApiInterface
import com.example.myplantarium.model.Tanaman
import com.example.myplantarium.ui.components.TanamanItem
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantListScreen(isAdmin: Boolean, onNavigateToDetail: (Tanaman) -> Unit) {
    var plantList by remember { mutableStateOf<List<Tanaman>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val context = LocalContext.current

    LaunchedEffect(searchQuery) {
        val apiService = ApiClient.getClient().create(ApiInterface::class.java)
        try {
            isLoading = true
            // Debounce untuk mencegah panggilan API berlebihan
            delay(300)
            
            plantList = if (searchQuery.isBlank()) {
                apiService.getTanaman()
            } else {
                apiService.searchTanaman(searchQuery)
            }
            errorMessage = null
        } catch (e: Exception) {
            val friendlyMessage = "Gagal memuat data. Periksa koneksi internet Anda."
            errorMessage = friendlyMessage
            Toast.makeText(context, friendlyMessage, Toast.LENGTH_LONG).show()
        } finally {
            isLoading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Katalog Tanaman") })
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(onClick = { /* TODO: Navigasi ke halaman tambah tanaman */ }) {
                    Icon(Icons.Filled.Add, contentDescription = "Tambah Tanaman")
                }
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.padding(paddingValues)) {
            // REQ-14: Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Cari nama tanaman...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(modifier = Modifier.padding(top = 32.dp))
                    }
                    errorMessage != null -> {
                        Text(text = errorMessage!!, modifier = Modifier.padding(16.dp))
                    }
                    plantList.isEmpty() && searchQuery.isNotBlank() -> {
                        Text(text = "Tanaman tidak ditemukan", modifier = Modifier.padding(16.dp))
                    }
                    else -> {
                        LazyColumn {
                            items(plantList) { tanaman ->
                                TanamanItem(tanaman = tanaman, onDetailClick = { onNavigateToDetail(tanaman) })
                            }
                        }
                    }
                }
            }
        }
    }
}
