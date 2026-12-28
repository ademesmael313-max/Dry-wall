package com.ceilingcraft.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ceilingcraft.app.ui.navigation.CeilingCraftNavHost
import com.ceilingcraft.app.ui.theme.CeilingCraftTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val settings by mainViewModel.settings.collectAsStateWithLifecycle()

            CeilingCraftTheme(themeMode = settings.themeMode) {
                CeilingCraftNavHost(
                    onboardingCompleted = settings.onboardingCompleted,
                    themeMode = settings.themeMode,
                    onThemeModeChange = mainViewModel::setThemeMode,
                    onOnboardingComplete = mainViewModel::setOnboardingCompleted
                )
            }
        }
    }
}
