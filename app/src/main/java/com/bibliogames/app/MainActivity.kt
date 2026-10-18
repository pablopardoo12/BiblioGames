package com.bibliogames.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.bibliogames.app.data.repository.AuthRepository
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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Si ya hay sesión iniciada en Firebase, se entra directamente al inicio.
        val startDestination: Any = if (authRepository.isLoggedIn) Home else Login

        setContent {
            BiblioGamesTheme {
                AppNavGraph(startDestination = startDestination)
            }
        }
    }
}
