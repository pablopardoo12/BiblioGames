package com.bibliogames.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bibliogames.app.ui.detail.DetailScreen
import com.bibliogames.app.ui.home.HomeScreen
import com.bibliogames.app.ui.library.LibraryScreen
import com.bibliogames.app.ui.login.LoginScreen
import com.bibliogames.app.ui.profile.ProfileScreen
import com.bibliogames.app.ui.register.RegisterScreen
import com.bibliogames.app.ui.settings.SettingsScreen
import com.bibliogames.app.ui.stats.StatsScreen

/**
 * Grafo de navegación con los destinos de la app.
 * Las pantallas no conocen el NavController: reciben lambdas (onBack, onGameClick...)
 * y es aquí donde se decide a dónde se navega. Así cada pantalla es independiente.
 */
@Composable
fun AppNavGraph(
    startDestination: Any,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(navController = navController, startDestination = startDestination) {

        composable<Login> {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Home) {
                        popUpTo<Login> { inclusive = true }
                    }
                },
                onGoToRegister = { navController.navigate(Register) },
            )
        }

        composable<Register> {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Home) {
                        popUpTo<Login> { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable<Home> {
            HomeScreen(
                onGameClick = { gameId -> navController.navigate(Detail(gameId)) },
                onProfileClick = { navController.navigate(Profile) },
                onStatsClick = { navController.navigate(Stats) },
                onLibraryClick = { navController.navigate(Library) },
            )
        }

        composable<Detail> {
            // El gameId lo lee el DetailViewModel desde el SavedStateHandle.
            DetailScreen(onBack = { navController.popBackStack() })
        }

        composable<Profile> {
            ProfileScreen(
                onGameClick = { gameId -> navController.navigate(Detail(gameId)) },
                onBack = { navController.popBackStack() },
                onSettingsClick = { navController.navigate(Settings) },
            )
        }

        composable<Settings> {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    // Al cerrar sesión se vacía toda la pila: "Atrás" no puede volver a pantallas privadas.
                    navController.navigate(Login) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
            )
        }

        composable<Stats> {
            StatsScreen(onBack = { navController.popBackStack() })
        }

        composable<Library> {
            LibraryScreen(
                onBack = { navController.popBackStack() },
                onGameClick = { gameId -> navController.navigate(Detail(gameId)) },
            )
        }
    }
}
