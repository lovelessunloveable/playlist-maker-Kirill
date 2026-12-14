package com.practicum.playlistmaker

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import com.practicum.playlistmaker.ui.theme.PlaylistMakerTheme
import com.practicum.playlistmaker.ui.theme.spResource

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PlaylistMakerTheme {
                MainMenuScreen(
                    onSearchClick = {
                        startActivity(Intent(this, SearchActivity::class.java))
                    },
                    onPlaylistsClick = {
                        showSectionToast(getString(R.string.menu_playlists))
                    },
                    onFavoritesClick = {
                        showSectionToast(getString(R.string.menu_favorites))
                    },
                    onSettingsClick = {
                        startActivity(Intent(this, SettingsActivity::class.java))
                    }
                )
            }
        }
    }

    private fun showSectionToast(sectionName: String) {
        val message = getString(R.string.toast_section_selected, sectionName)
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun MainMenuScreen(
    onSearchClick: () -> Unit,
    onPlaylistsClick: () -> Unit,
    onFavoritesClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val headerColor = colorResource(R.color.yp_blue)
    val headerTextColor = colorResource(R.color.yp_white)
    val cornerRadius = dimensionResource(R.dimen.surface_top_corner_radius)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(headerColor)
            .statusBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.main_header_height))
                .padding(horizontal = dimensionResource(R.dimen.screen_padding_horizontal)),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = stringResource(R.string.main_title),
                color = headerTextColor,
                fontSize = spResource(R.dimen.text_size_main_title),
                fontWeight = FontWeight.Medium
            )
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = dimensionResource(R.dimen.content_top_spacing))
            ) {
                MenuNavigationRow(
                    label = stringResource(R.string.menu_search),
                    iconRes = R.drawable.ic_search,
                    onClick = onSearchClick
                )
                MenuNavigationRow(
                    label = stringResource(R.string.menu_playlists),
                    iconRes = R.drawable.ic_playlists,
                    onClick = onPlaylistsClick
                )
                MenuNavigationRow(
                    label = stringResource(R.string.menu_favorites),
                    iconRes = R.drawable.ic_favorites,
                    onClick = onFavoritesClick
                )
                MenuNavigationRow(
                    label = stringResource(R.string.menu_settings),
                    iconRes = R.drawable.ic_settings,
                    onClick = onSettingsClick
                )
            }
        }
    }
}

@Composable
private fun MenuNavigationRow(
    label: String,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.menu_item_height))
            .clickable(onClick = onClick)
            .padding(horizontal = dimensionResource(R.dimen.screen_padding_horizontal)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(dimensionResource(R.dimen.icon_size_standard))
        )
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.menu_item_icon_spacing)))
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = spResource(R.dimen.text_size_menu_item),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = colorResource(R.color.yp_text_gray),
            modifier = Modifier.size(dimensionResource(R.dimen.icon_size_standard))
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MainMenuScreenPreview() {
    PlaylistMakerTheme {
        MainMenuScreen(
            onSearchClick = {},
            onPlaylistsClick = {},
            onFavoritesClick = {},
            onSettingsClick = {}
        )
    }
}
