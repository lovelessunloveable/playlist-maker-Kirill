package com.practicum.playlistmaker.ui.theme

import androidx.annotation.DimenRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.unit.TextUnit

@Composable
@ReadOnlyComposable
fun spResource(@DimenRes id: Int): TextUnit {
    val dpValue = dimensionResource(id = id)
    return with(LocalDensity.current) { dpValue.toSp() }
}
