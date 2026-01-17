package com.example.myplantarium.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import coil.compose.rememberAsyncImagePainter
import com.example.myplantarium.R
import com.example.myplantarium.model.Tanaman
import com.example.myplantarium.ui.theme.GreenPlantarium
import com.example.myplantarium.ui.theme.MyPlantariumTheme
import com.example.myplantarium.ui.theme.WhitePlantarium
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    initialTanaman: Tanaman,
    isAdmin: Boolean,
    onBeliClick: () -> Unit,
    onDeleteSuccess: () -> Unit,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    val db = remember { FirebaseFirestore.getInstance() }
    
    var tanaman by remember { mutableStateOf(initialTanaman) }

    LaunchedEffect(initialTanaman.id_tanaman) {
        db.collection("plants").document(initialTanaman.id_tanaman)
            .addSnapshotListener { snapshot, e ->
                if (e != null) return@addSnapshotListener
                if (snapshot != null && snapshot.exists()) {
                    val updatedPlant = snapshot.toObject(Tanaman::class.java)
                    if (updatedPlant != null) {
                        updatedPlant.id_tanaman = snapshot.id
                        tanaman = updatedPlant
                    }
                }
            }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Konfirmasi") },
            text = { Text("Apa kamu yakin ingin menghapus tanaman ini?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        coroutineScope.launch {
                            try {
                                db.collection("plants").document(tanaman.id_tanaman).delete()
                                    .addOnSuccessListener {
                                        Toast.makeText(context, "Tanaman berhasil dihapus", Toast.LENGTH_SHORT).show()
                                        onDeleteSuccess()
                                    }
                                    .addOnFailureListener { e ->
                                        Toast.makeText(context, "Gagal: ${e.message}", Toast.LENGTH_SHORT).show()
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
        topBar = {
            TopAppBar(
                title = { Text(tanaman.nama, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = GreenPlantarium
                )
            )
        },
        content = {
            paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(WhitePlantarium)
                    .verticalScroll(rememberScrollState())
                    .padding(paddingValues)
            ) {
                if (tanaman.imageUrl.isNotEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(tanaman.imageUrl),
                        contentDescription = tanaman.nama,
                        modifier = Modifier.fillMaxWidth().height(300.dp),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher_background),
                        contentDescription = tanaman.nama,
                        modifier = Modifier.fillMaxWidth().height(300.dp),
                        contentScale = ContentScale.Crop
                    )
                }

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(text = tanaman.nama, fontSize = 24.sp, color = GreenPlantarium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Rp ${String.format(Locale.getDefault(), "%,.0f", tanaman.harga)}", fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Stok: ${tanaman.stok}")
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                    
                    Text(text = "Informasi Perawatan:", fontWeight = FontWeight.Bold, color = GreenPlantarium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = tanaman.deskripsi_perawatan)

                    Spacer(modifier = Modifier.weight(1f))

                    // KEMBALIKAN LOGIKA: Hanya munculkan tombol Edit/Hapus jika Admin
                    if (isAdmin) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onEditClick,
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
                        // Jika bukan admin, hanya muncul tombol Beli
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
    val dummyTanaman = Tanaman(
        id_tanaman = "1", 
        nama = "Monstera", 
        jenis = "Indoor", 
        harga = 250000.0, 
        stok = 15, 
        deskripsi_perawatan = "Siram tiap minggu."
    )
    MyPlantariumTheme {
        DetailScreen(initialTanaman = dummyTanaman, isAdmin = true, onBeliClick = {}, onDeleteSuccess = {}, onBackClick = {}, onEditClick = {})
    }
}
