package com.practicum.playlistmaker.data.network

import com.practicum.playlistmaker.data.NetworkClient
import com.practicum.playlistmaker.data.dto.TrackSearchResponse
import com.practicum.playlistmaker.data.dto.TracksSearchRequest
import com.practicum.playlistmaker.domain.api.TracksRepository
import com.practicum.playlistmaker.domain.model.Track
import java.util.Locale

class TracksRepositoryImpl(
    private val networkClient: NetworkClient
) : TracksRepository {
    override fun searchTracksContains(expression: String): List<Track> {
        val response = networkClient.doRequest(TracksSearchRequest(expression))
        if (response.resultCode != HTTP_OK || response !is TrackSearchResponse) {
            return emptyList()
        }

        return response.results.map { dto ->
            Track(
                id = dto.id,
                trackName = dto.trackName,
                artistName = dto.artistName,
                trackTime = formatDuration(dto.trackTimeMillis)
            )
        }
    }

    private fun formatDuration(durationMillis: Long): String {
        val totalSeconds = durationMillis / MILLIS_PER_SECOND
        val minutes = totalSeconds / SECONDS_PER_MINUTE
        val seconds = totalSeconds % SECONDS_PER_MINUTE
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    private companion object {
        const val HTTP_OK = 200
        const val MILLIS_PER_SECOND = 1_000L
        const val SECONDS_PER_MINUTE = 60L
    }
}
