package com.practicum.playlistmaker.domain.api

import com.practicum.playlistmaker.domain.model.Track

interface TrackSearchInteractor {
    fun searchTracks(expression: String): List<Track>
}
