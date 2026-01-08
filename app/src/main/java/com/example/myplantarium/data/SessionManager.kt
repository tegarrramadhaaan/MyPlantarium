package com.example.myplantarium.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Inisialisasi DataStore
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

class SessionManager(context: Context) {

    private val dataStore = context.dataStore

    companion object {
        val USER_ROLE_KEY = stringPreferencesKey("user_role")
    }

    // Fungsi untuk menyimpan peran (role) pengguna
    suspend fun saveUserRole(role: String) {
        dataStore.edit {
            preferences -> preferences[USER_ROLE_KEY] = role
        }
    }

    // Flow untuk mendapatkan peran (role) pengguna secara real-time
    val userRoleFlow: Flow<String?> = dataStore.data.map {
        preferences -> preferences[USER_ROLE_KEY]
    }

    // Fungsi untuk menghapus sesi (logout)
    suspend fun clearSession() {
        dataStore.edit {
            preferences -> preferences.clear()
        }
    }
}
