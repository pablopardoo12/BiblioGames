package com.bibliogames.app.ui.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.bibliogames.app.R
import com.bibliogames.app.ui.detail.DetailScreen
import com.bibliogames.app.ui.home.HomeScreen
import com.bibliogames.app.ui.library.LibraryScreen
import com.bibliogames.app.ui.login.LoginScreen
import com.bibliogames.app.ui.profile.ProfileScreen
import com.bibliogames.app.ui.register.RegisterScreen
import com.bibliogames.app.ui.settings.SettingsScreen
import com.bibliogames.app.ui.stats.StatsScreen

private enum class MainTab(val route: Any, val label: String, val icon: Int) {
    HOME(Home, "Inicio", R.drawable.ic_home),
    LIBRARY(Library, "Biblioteca", R.drawable.ic_library),
    STATS(Stats, "Estadísticas", R.drawable.ic_stats),
    PROFILE(Profile, "Perfil", R.drawable.ic_profile),
}

@Composable
private fun MainTabBar(selected: MainTab, navController: NavHostController) {
    NavigationBar {
        MainTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = {
                    if (tab != selected) {
                        navController.navigate(tab.route) {
                            popUpTo<Home> { saveState = true }
                            launchSingleTop = true
                            restoreState = tab != MainTab.HOME
                        }
                    }
                },
                icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                label = { Text(tab.label, fontWeight = if (tab == selected) FontWeight.Bold else null) },
                colors = NavigationBarItemDefaults.colors(selectedTextColor = MaterialTheme.colorScheme.onSurface),
            )
        }
    }
}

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
                onGoToRegister = { navController.navigate(Register) { launchSingleTop = true } },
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
                onGameClick = { gameId -> navController.navigate(Detail(gameId)) { launchSingleTop = true } },
                bottomBar = { MainTabBar(MainTab.HOME, navController) },
            )
        }

        composable<Detail> {
            // El gameId lo lee el DetailViewModel desde el SavedStateHandle.
            DetailScreen(onBack = { navController.popBackStack() })
        }

        composable<Profile> {
            ProfileScreen(
                onGameClick = { gameId -> navController.navigate(Detail(gameId)) { launchSingleTop = true } },
                bottomBar = { MainTabBar(MainTab.PROFILE, navController) },
                onSettingsClick = { navController.navigate(Settings) { launchSingleTop = true } },
            )
        }

        composable<Settings> {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onLogout = {
                    // Al cerrar sesión se vacía toda la pila: "Atrás" no puede volver a pantallas privadas.
                    navController.clearBackStack<Library>()
                    navController.clearBackStack<Stats>()
                    navController.clearBackStack<Profile>()
                    navController.navigate(Login) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
            )
        }

        composable<Stats> {
            StatsScreen(bottomBar = { MainTabBar(MainTab.STATS, navController) })
        }

        composable<Library> {
            LibraryScreen(
                bottomBar = { MainTabBar(MainTab.LIBRARY, navController) },
                onGameClick = { gameId -> navController.navigate(Detail(gameId)) { launchSingleTop = true } },
            )
        }
    }
}
