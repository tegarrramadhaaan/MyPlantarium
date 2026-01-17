package com.example.myplantarium

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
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

                if (timeout) {
                    TimeoutDialog { 
                        authViewModel.onLogoutComplete()
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { authViewModel.resetIdleTimer() })
                        }
                ) {
                    AppNavigation()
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
