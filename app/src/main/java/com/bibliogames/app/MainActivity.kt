package com.bibliogames.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bibliogames.app.data.repository.AppPreferences
import com.bibliogames.app.data.repository.AuthRepository
import com.bibliogames.app.data.repository.ThemeMode
import com.bibliogames.app.ui.navigation.AppNavGraph
import com.bibliogames.app.ui.navigation.Home
import com.bibliogames.app.ui.navigation.Login
import com.bibliogames.app.ui.theme.BiblioGamesTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var authRepository: AuthRepository

    @Inject
    lateinit var appPreferences: AppPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Si ya hay sesión iniciada en Firebase, se entra directamente al inicio.
        val startDestination: Any = if (authRepository.isLoggedIn) Home else Login

        setContent {
            // El tema elegido en Configuración se aplica al instante en toda la app.
            val themeMode by appPreferences.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            LaunchedEffect(darkTheme) {
                val barStyle = if (darkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }
            BiblioGamesTheme(darkTheme = darkTheme) {
                AppNavGraph(startDestination = startDestination)
            }
        }
    }
}
