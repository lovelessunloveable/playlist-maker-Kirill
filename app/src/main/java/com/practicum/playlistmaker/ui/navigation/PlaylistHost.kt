package com.practicum.playlistmaker.ui.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.ui.main.MainMenuScreen
import com.practicum.playlistmaker.ui.search.SearchScreen
import com.practicum.playlistmaker.ui.search.SearchViewModel
import com.practicum.playlistmaker.ui.search.TrackDetailsScreen
import com.practicum.playlistmaker.ui.setting.SettingsScreen

enum class AppRoute(val path: String) {
    MAIN("main"),
    SEARCH("search"),
    TRACK_DETAILS("track_details"),
    SETTINGS("settings")
}

@Composable
fun PlaylistHost(
    navController: NavHostController,
    searchViewModel: SearchViewModel,
    isDarkTheme: Boolean,
    onDarkThemeToggle: (Boolean) -> Unit
) {
    val context = LocalContext.current

    NavHost(
        navController = navController,
        startDestination = AppRoute.MAIN.path
    ) {
        composable(AppRoute.MAIN.path) {
            MainMenuScreen(
                onSearchClick = { navController.navigate(AppRoute.SEARCH.path) },
                onPlaylistsClick = {
                    showSectionToast(context, context.getString(R.string.menu_playlists))
                },
                onFavoritesClick = {
                    showSectionToast(context, context.getString(R.string.menu_favorites))
                },
                onSettingsClick = { navController.navigate(AppRoute.SETTINGS.path) }
            )
        }

        composable(AppRoute.SEARCH.path) {
            SearchScreen(
                searchViewModel = searchViewModel,
                onTrackClick = { navController.navigate(AppRoute.TRACK_DETAILS.path) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(AppRoute.TRACK_DETAILS.path) {
            TrackDetailsScreen(
                track = searchViewModel.selectedTrack,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(AppRoute.SETTINGS.path) {
            SettingsScreen(
                isDarkTheme = isDarkTheme,
                onDarkThemeToggle = onDarkThemeToggle,
                onBackClick = { navController.popBackStack() },
                onShareClick = { message, chooserTitle ->
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, message)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
                    }
                },
                onSupportClick = { email, subject, body ->
                    val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.fromParts("mailto", email, null)
                        putExtra(Intent.EXTRA_SUBJECT, subject)
                        putExtra(Intent.EXTRA_TEXT, body)
                    }
                    runCatching { context.startActivity(emailIntent) }
                },
                onAgreementClick = { url ->
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    runCatching { context.startActivity(browserIntent) }
                }
            )
        }
    }
}

private fun showSectionToast(context: Context, sectionName: String) {
    val message = context.getString(R.string.toast_section_selected, sectionName)
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}
