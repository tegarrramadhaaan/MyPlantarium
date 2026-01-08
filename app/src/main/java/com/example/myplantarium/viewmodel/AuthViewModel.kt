package com.example.myplantarium.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val _onTimeout = MutableStateFlow(false)
    val onTimeout = _onTimeout.asStateFlow()

    private var idleTimerJob: Job? = null

    // Waktu timeout: 15 menit
    private val TIMEOUT_MS = 15 * 60 * 1000L

    fun startIdleTimer() {
        idleTimerJob?.cancel()
        idleTimerJob = viewModelScope.launch {
            delay(TIMEOUT_MS)
            _onTimeout.value = true
        }
    }

    fun resetIdleTimer() {
        // Me-reset timer setiap kali ada interaksi
        startIdleTimer()
    }

    fun onLogoutComplete() {
        _onTimeout.value = false
    }

    override fun onCleared() {
        super.onCleared()
        idleTimerJob?.cancel()
    }
}
