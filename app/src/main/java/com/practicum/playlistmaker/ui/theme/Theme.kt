package com.practicum.playlistmaker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.practicum.playlistmaker.R

@Composable
fun PlaylistMakerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val primaryBlue = colorResource(R.color.yp_blue)
    val black = colorResource(R.color.yp_black)
    val white = colorResource(R.color.yp_white)
    val lightGray = colorResource(R.color.yp_light_gray)
    val textGray = colorResource(R.color.yp_text_gray)
    val darkSurfaceVariant = colorResource(R.color.yp_dark_surface_variant)

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryBlue,
            onPrimary = white,
            background = black,
            onBackground = white,
            surface = black,
            onSurface = white,
            surfaceVariant = darkSurfaceVariant,
            onSurfaceVariant = textGray
        )
    } else {
        lightColorScheme(
            primary = primaryBlue,
            onPrimary = white,
            background = white,
            onBackground = black,
            surface = white,
            onSurface = black,
            surfaceVariant = lightGray,
            onSurfaceVariant = textGray
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
