package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PharmacyDatabase
import com.example.data.local.entity.AppSettings
import com.example.data.repository.MedicineRepository
import com.example.navigation.PharmacyAppShell
import com.example.ui.theme.SKPharmacyTheme
import com.example.util.NetworkMonitor
import com.example.viewmodel.PharmacyViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = PharmacyDatabase.getInstance(applicationContext)
        val repository = MedicineRepository(database)
        val factory = PharmacyViewModelFactory(repository)
        val networkMonitor = NetworkMonitor(applicationContext)

        setContent {
            val loadedSettings by repository.settingsFlow.collectAsStateWithLifecycle(initialValue = null)
            val settings = loadedSettings ?: AppSettings()
            val isOnlineFlow = remember(networkMonitor) { networkMonitor.isOnlineFlow }
            val isOnline by isOnlineFlow.collectAsStateWithLifecycle(initialValue = false)

            SKPharmacyTheme(
                darkThemeMode = settings.darkThemeMode,
                languageCode = settings.languageCode,
            ) {
                PharmacyAppShell(
                    factory = factory,
                    settings = settings,
                    settingsLoaded = loadedSettings != null,
                    isOnline = isOnline,
                )
            }
        }
    }
}
