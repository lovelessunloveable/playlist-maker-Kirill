package com.practicum.playlistmaker

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

enum class AppRoute(val path: String) {
    MAIN("main"),
    SEARCH("search"),
    SETTINGS("settings")
}

@Composable
fun PlaylistHost(
    navController: NavHostController,
    isDarkTheme: Boolean,
    onDarkThemeToggle: (Boolean) -> Unit
) {
    val context = LocalContext.current

    fun navigateTo(screen: AppRoute) {
        navController.navigate(screen.path)
    }

    fun navigateBack() {
        navController.popBackStack()
    }

    NavHost(
        navController = navController,
        startDestination = AppRoute.MAIN.path
    ) {
        composable(AppRoute.MAIN.path) {
            MainMenuScreen(
                onSearchClick = { navigateTo(AppRoute.SEARCH) },
                onPlaylistsClick = {
                    showSectionToast(context, context.getString(R.string.menu_playlists))
                },
                onFavoritesClick = {
                    showSectionToast(context, context.getString(R.string.menu_favorites))
                },
                onSettingsClick = { navigateTo(AppRoute.SETTINGS) }
            )
        }

        composable(AppRoute.SEARCH.path) {
            SearchScreen(
                onBackClick = { navigateBack() }
            )
        }

        composable(AppRoute.SETTINGS.path) {
            SettingsScreen(
                isDarkTheme = isDarkTheme,
                onDarkThemeToggle = onDarkThemeToggle,
                onBackClick = { navigateBack() },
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
