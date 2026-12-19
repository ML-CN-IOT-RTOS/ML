package com.marwanisawi.specpc

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.marwanisawi.specpc.settings.AppThemeMode
import com.marwanisawi.specpc.ui.theme.SpecPCTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var themeMode by rememberSaveable { mutableStateOf(value = AppThemeMode.SYSTEM) }
            val isDark = when (themeMode) {
                AppThemeMode.DARK   -> true
                AppThemeMode.LIGHT  -> false
                AppThemeMode.SYSTEM -> isSystemInDarkTheme()
            }
            SpecPCTheme(darkTheme = isDark) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = MaterialTheme.colorScheme.background)
                        .safeDrawingPadding()
                ) {
                    MainNavigation(
                        onThemeChanged = { newMode ->
                            themeMode = newMode
                        },
                    )
                }
            }
        }
    }
}