package com.practicum.playlistmaker.ui.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.practicum.playlistmaker.R
import com.practicum.playlistmaker.domain.model.Track
import com.practicum.playlistmaker.ui.components.AppTopBar
import com.practicum.playlistmaker.ui.theme.spResource

@Composable
fun SearchScreen(
    searchViewModel: SearchViewModel,
    onTrackClick: (Track) -> Unit,
    onBackClick: () -> Unit
) {
    val screenState by searchViewModel.searchScreenState.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val horizontalPadding = dimensionResource(R.dimen.screen_padding_horizontal)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            AppTopBar(
                title = stringResource(R.string.title_search),
                onBackClick = onBackClick
            )

            SearchInputField(
                value = query,
                onValueChange = { query = it },
                onSubmit = {
                    searchViewModel.searchTracks(query)
                    focusManager.clearFocus()
                },
                onClear = {
                    query = ""
                    searchViewModel.clearSearch()
                    focusManager.clearFocus()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = horizontalPadding,
                        vertical = dimensionResource(R.dimen.search_field_padding_vertical)
                    )
            )

            SearchContent(
                state = screenState,
                onTrackClick = { track ->
                    searchViewModel.selectTrack(track)
                    onTrackClick(track)
                },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = horizontalPadding)
            )
        }
    }
}

@Composable
fun SearchInputField(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textSize = spResource(R.dimen.text_size_search_input)
    val cornerRadius = dimensionResource(R.dimen.search_field_corner_radius)

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = true,
        textStyle = TextStyle(
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = textSize
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { onSubmit() }),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.search_field_height))
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(cornerRadius)
                    )
                    .padding(
                        start = dimensionResource(R.dimen.search_field_inner_padding_start),
                        end = dimensionResource(R.dimen.search_field_inner_padding_end)
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = stringResource(R.string.search_action_icon),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(dimensionResource(R.dimen.icon_size_small))
                        .clickable(onClick = onSubmit)
                        .padding(dimensionResource(R.dimen.search_icon_padding))
                )
                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.search_field_icon_spacing)))
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = textSize
                        )
                    }
                    innerTextField()
                }
                if (value.isNotEmpty()) {
                    IconButton(
                        onClick = onClear,
                        modifier = Modifier.size(dimensionResource(R.dimen.search_clear_button_size))
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_clear),
                            contentDescription = stringResource(R.string.search_clear_icon),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_size_tiny))
                        )
                    }
                }
            }
        }
    )
}

@Composable
private fun SearchContent(
    state: SearchState,
    onTrackClick: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        SearchState.Initial -> Unit
        SearchState.Searching -> Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        is SearchState.Success -> {
            if (state.foundList.isEmpty()) {
                SearchInformer(
                    title = stringResource(R.string.search_empty_result),
                    modifier = modifier
                )
            } else {
                LazyColumn(
                    modifier = modifier,
                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.track_list_item_spacing)
                    )
                ) {
                    items(state.foundList, key = { it.id }) { track ->
                        TrackRow(
                            track = track,
                            onClick = { onTrackClick(track) }
                        )
                    }
                }
            }
        }
        is SearchState.Fail -> {
            SearchInformer(
                title = stringResource(R.string.search_error_title),
                subtitle = state.error.ifBlank {
                    stringResource(R.string.search_error_subtitle)
                },
                modifier = modifier
            )
        }
    }
}

@Composable
private fun SearchInformer(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(dimensionResource(R.dimen.screen_padding_horizontal)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = spResource(R.dimen.text_size_informer_title),
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.informer_spacing)))
            Text(
                text = subtitle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = spResource(R.dimen.text_size_informer_subtitle),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TrackRow(
    track: Track,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = dimensionResource(R.dimen.track_item_padding_vertical)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.track_artwork_size))
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.track_artwork_corner_radius))
                )
                .padding(dimensionResource(R.dimen.track_artwork_icon_padding)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_track_placeholder),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxSize()
            )
        }
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.track_text_spacing_start)))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.trackName,
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = spResource(R.dimen.text_size_track_title),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.track_meta_spacing_top)))
            Text(
                text = stringResource(
                    R.string.track_meta_format,
                    track.artistName,
                    track.trackTime
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = spResource(R.dimen.text_size_track_subtitle),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = stringResource(R.string.track_open_details),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(dimensionResource(R.dimen.icon_size_standard))
        )
    }
}

@Composable
fun TrackDetailsScreen(
    track: Track?,
    onBackClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            AppTopBar(
                title = stringResource(R.string.track_details_title),
                onBackClick = onBackClick
            )
            if (track != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = dimensionResource(R.dimen.screen_padding_horizontal),
                            vertical = dimensionResource(R.dimen.screen_padding_vertical)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .size(dimensionResource(R.dimen.details_cover_size))
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(
                                    dimensionResource(R.dimen.details_cover_corner_radius)
                                )
                            )
                            .padding(dimensionResource(R.dimen.details_cover_icon_padding)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_track_placeholder),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.details_section_spacing)))
                    Text(
                        text = track.trackName,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = spResource(R.dimen.text_size_details_title),
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.informer_spacing)))
                    Text(
                        text = track.artistName,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = spResource(R.dimen.text_size_details_artist)
                    )
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.informer_spacing)))
                    Text(
                        text = stringResource(R.string.track_duration_label, track.trackTime),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = spResource(R.dimen.text_size_informer_subtitle)
                    )
                }
            }
        }
    }
}
