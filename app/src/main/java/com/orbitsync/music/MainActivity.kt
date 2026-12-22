package com.orbitsync.music

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.content.ContextCompat
import com.orbitsync.music.data.AppPreferencesRepository
import com.orbitsync.music.data.AppSettings
import com.orbitsync.music.ui.OrbitsyncApp
import com.orbitsync.music.ui.theme.OrbitsyncTheme

class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        System.setProperty("java.net.preferIPv4Stack", "true")
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            val prefs = remember { AppPreferencesRepository(applicationContext) }
            val loadedSettings by prefs.settings.collectAsState(initial = null)
            val settings = loadedSettings ?: AppSettings()
            OrbitsyncTheme(
                themeMode = settings.themeMode,
                pureOledBlack = settings.pureOledBlack,
                dynamicColor = settings.dynamicColor,
                accentPreset = settings.accentPreset,
                displayDensity = settings.displayDensity,
                fontStyle = settings.appFontStyle,
                customFontPath = settings.customFontPath,
            ) {
                OrbitsyncApp(
                    settings = settings,
                    prefs = prefs,
                    settingsLoaded = loadedSettings != null,
                )
            }
        }
    }
}
