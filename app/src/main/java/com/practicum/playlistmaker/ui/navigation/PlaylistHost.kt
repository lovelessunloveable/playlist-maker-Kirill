package com.practicum.playlistmaker.ui.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.domain.model.Track
import com.practicum.playlistmaker.ui.library.LibraryPlaceholderScreen
import com.practicum.playlistmaker.ui.main.MainMenuScreen
import com.practicum.playlistmaker.ui.search.SearchScreen
import com.practicum.playlistmaker.ui.search.SearchViewModel
import com.practicum.playlistmaker.ui.search.TrackDetailsScreen
import com.practicum.playlistmaker.ui.setting.SettingsScreen
import org.json.JSONObject

enum class AppRoute(val path: String) {
    MAIN("main"),
    SEARCH("search"),
    TRACK_DETAILS("track_details"),
    PLAYLISTS("playlists"),
    FAVORITES("favorites"),
    SETTINGS("settings")
}

private const val TRACK_DETAILS_ARG = "track"

@Composable
fun PlaylistHost(
    navController: NavHostController,
    searchViewModel: SearchViewModel,
    isDarkTheme: Boolean,
    onDarkThemeToggle: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val trackDetailsRoute = "${AppRoute.TRACK_DETAILS.path}/{$TRACK_DETAILS_ARG}"

    fun navigateTo(screen: AppRoute) {
        navController.navigate(screen.path)
    }

    fun navigateBack() {
        navController.popBackStack()
    }

    fun navigateToTrackDetails(track: Track) {
        navController.navigate("${AppRoute.TRACK_DETAILS.path}/${encodeTrack(track)}")
    }

    NavHost(
        navController = navController,
        startDestination = AppRoute.MAIN.path
    ) {
        composable(AppRoute.MAIN.path) {
            MainMenuScreen(
                onSearchClick = { navigateTo(AppRoute.SEARCH) },
                onPlaylistsClick = { navigateTo(AppRoute.PLAYLISTS) },
                onFavoritesClick = { navigateTo(AppRoute.FAVORITES) },
                onSettingsClick = { navigateTo(AppRoute.SETTINGS) }
            )
        }

        composable(AppRoute.SEARCH.path) {
            SearchScreen(
                searchViewModel = searchViewModel,
                onTrackClick = { track -> navigateToTrackDetails(track) },
                onBackClick = { navigateBack() }
            )
        }

        composable(
            route = trackDetailsRoute,
            arguments = listOf(navArgument(TRACK_DETAILS_ARG) { type = NavType.StringType })
        ) { backStackEntry ->
            val encodedTrack = backStackEntry.arguments?.getString(TRACK_DETAILS_ARG)
            val track = remember(encodedTrack) { decodeTrack(encodedTrack) }
            TrackDetailsScreen(
                track = track,
                onBackClick = { navigateBack() }
            )
        }

        composable(AppRoute.PLAYLISTS.path) {
            LibraryPlaceholderScreen(
                title = stringResource(R.string.menu_playlists),
                onBackClick = { navigateBack() }
            )
        }

        composable(AppRoute.FAVORITES.path) {
            LibraryPlaceholderScreen(
                title = stringResource(R.string.menu_favorites),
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

private fun encodeTrack(track: Track): String {
    val json = JSONObject()
        .put("id", track.id)
        .put("trackName", track.trackName)
        .put("artistName", track.artistName)
        .put("trackTime", track.trackTime)
        .toString()
    return Uri.encode(json)
}

private fun decodeTrack(encodedTrack: String?): Track? {
    if (encodedTrack.isNullOrBlank()) return null
    return runCatching {
        val jsonText = if (encodedTrack.startsWith("{")) encodedTrack else Uri.decode(encodedTrack)
        val json = JSONObject(jsonText)
        Track(
            id = json.getLong("id"),
            trackName = json.getString("trackName"),
            artistName = json.getString("artistName"),
            trackTime = json.getString("trackTime")
        )
    }.getOrNull()
}
