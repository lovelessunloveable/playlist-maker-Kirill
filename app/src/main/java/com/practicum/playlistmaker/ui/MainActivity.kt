package com.practicum.playlistmaker.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.practicum.playlistmaker.ui.navigation.AppRoute
import com.practicum.playlistmaker.ui.navigation.PlaylistHost
import com.practicum.playlistmaker.ui.search.SearchViewModel
import com.practicum.playlistmaker.ui.theme.PlaylistMakerTheme
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val searchViewModel: SearchViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val navController = rememberNavController()
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by rememberSaveable { mutableStateOf(systemDark) }
            val view = LocalView.current

            SideEffect {
                val controller = WindowCompat.getInsetsController(this@MainActivity.window, view)
                val useLightStatusBarIcons =
                    isDarkTheme || currentRoute == AppRoute.MAIN.path
                controller.isAppearanceLightStatusBars = !useLightStatusBarIcons
                controller.isAppearanceLightNavigationBars = !isDarkTheme
            }

            PlaylistMakerTheme(darkTheme = isDarkTheme) {
                PlaylistHost(
                    navController = navController,
                    searchViewModel = searchViewModel,
                    isDarkTheme = isDarkTheme,
                    onDarkThemeToggle = { isDarkTheme = it }
                )
            }
        }
    }
}
