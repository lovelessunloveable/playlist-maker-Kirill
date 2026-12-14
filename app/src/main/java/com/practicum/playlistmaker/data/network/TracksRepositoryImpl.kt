package com.practicum.playlistmaker.data.network

import com.practicum.playlistmaker.data.NetworkClient
import com.practicum.playlistmaker.data.dto.TrackSearchResponse
import com.practicum.playlistmaker.data.dto.TracksSearchRequest
import com.practicum.playlistmaker.domain.api.TracksRepository
import com.practicum.playlistmaker.domain.model.Track
import kotlinx.coroutines.delay
import java.io.IOException
import java.util.Locale

class TracksRepositoryImpl(
    private val networkClient: NetworkClient,
    private val simulatedDelayMs: Long = SIMULATED_NETWORK_DELAY_MS,
    private val errorMessageFormat: String? = null
) : TracksRepository {
    override suspend fun searchTracksContains(expression: String): List<Track> {
        if (simulatedDelayMs > 0L) {
            delay(simulatedDelayMs)
        }
        val response = networkClient.doRequest(TracksSearchRequest(expression))
        if (response.resultCode != HTTP_OK || response !is TrackSearchResponse) {
            val message = errorMessageFormat?.let {
                String.format(Locale.getDefault(), it, response.resultCode)
            } ?: response.resultCode.toString()
            throw IOException(message)
        }

        return response.results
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
        const val SIMULATED_NETWORK_DELAY_MS = 3_000L
        const val MILLIS_PER_SECOND = 1_000L
        const val SECONDS_PER_MINUTE = 60L
    }
}
