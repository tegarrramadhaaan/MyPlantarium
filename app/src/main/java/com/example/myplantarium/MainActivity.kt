package com.example.myplantarium

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.myplantarium.ui.theme.MyPlantariumTheme
import com.example.myplantarium.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyPlantariumTheme {
                val timeout by authViewModel.onTimeout.collectAsState()
                val context = LocalContext.current

                if (timeout) {
                    TimeoutDialog { 
                        // TODO: Navigate to login and clear backstack
                        authViewModel.onLogoutComplete()
                    }
                }

                Column {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .pointerInput(Unit) {
                                detectTapGestures(onTap = { authViewModel.resetIdleTimer() })
                            }
                    ) {
                        AppNavigation()
                    }

                    Button(
                        onClick = { context.startActivity(Intent(context, HistoryActivity::class.java)) },
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    ) {
                        Text("Riwayat Pembelian")
                    }
                }
            }
        }
    }
}

@Composable
fun TimeoutDialog(onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = { onConfirm() },
        title = { Text("Sesi Berakhir") },
        text = { Text("Anda tidak aktif selama 15 menit. Silakan login kembali.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("OK")
            }
        }
    )
}

// Assuming AppNavigation composable exists somewhere in your code
@Composable
fun AppNavigation() {
    // Your navigation graph goes here
    // For example, Text("Main App Screen")
    Text("Main App Screen - Content would be here")
}
