package com.practicum.playlistmaker.data.network

import com.practicum.playlistmaker.data.NetworkClient
import com.practicum.playlistmaker.data.dto.TrackDto
import com.practicum.playlistmaker.data.dto.TrackSearchResponse
import com.practicum.playlistmaker.data.dto.TracksSearchRequest
import com.practicum.playlistmaker.domain.api.TracksRepository
import com.practicum.playlistmaker.domain.model.Track
import kotlinx.coroutines.delay
import java.io.IOException
import java.util.Locale

class TracksRepositoryImpl(
    private val networkClient: NetworkClient
) : TracksRepository {
    override suspend fun searchTracksContains(expression: String): List<Track> {
        delay(SIMULATED_NETWORK_DELAY_MS)
        val response = networkClient.doRequest(TracksSearchRequest(expression))
        if (response.resultCode != HTTP_OK || response !is TrackSearchResponse) {
            throw IOException("Network request failed with code ${response.resultCode}")
        }

        val source = response.results.ifEmpty { demoCatalog }
        return source
            .filter { dto ->
                dto.trackName.contains(expression, ignoreCase = true) ||
                    dto.artistName.contains(expression, ignoreCase = true)
            }
            .map { dto ->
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
        const val SIMULATED_NETWORK_DELAY_MS = 1_500L
        const val MILLIS_PER_SECOND = 1_000L
        const val SECONDS_PER_MINUTE = 60L

        val demoCatalog = listOf(
            TrackDto(1L, "Bohemian Rhapsody", "Queen", 354_000L),
            TrackDto(2L, "Do I Wanna Know?", "Arctic Monkeys", 272_000L),
            TrackDto(3L, "Creep", "Radiohead", 238_000L),
            TrackDto(4L, "Instant Crush", "Daft Punk", 337_000L),
            TrackDto(5L, "Time", "Pink Floyd", 413_000L),
            TrackDto(6L, "Feel Good Inc.", "Gorillaz", 222_000L),
            TrackDto(7L, "Starlight", "Muse", 240_000L),
            TrackDto(8L, "Clocks", "Coldplay", 307_000L),
            TrackDto(9L, "Smells Like Teen Spirit", "Nirvana", 301_000L),
            TrackDto(10L, "Zombie", "The Cranberries", 306_000L)
        )
    }
}
