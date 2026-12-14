package com.practicum.playlistmaker.data.network

import com.practicum.playlistmaker.data.NetworkClient
import com.practicum.playlistmaker.data.dto.BaseResponse
import com.practicum.playlistmaker.data.dto.TrackSearchResponse
import com.practicum.playlistmaker.data.dto.TracksSearchRequest
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class TracksRepositoryImplTest {

    @Test
    fun searchTracksContains_filtersByTrackNameAndArtistCaseInsensitively() = runBlocking {
        val repository = TracksRepositoryImpl(
            networkClient = RetrofitNetworkClient(Storage()),
            simulatedDelayMs = 0L
        )

        val byArtist = repository.searchTracksContains("queen")
        assertEquals(1, byArtist.size)
        assertEquals("Bohemian Rhapsody", byArtist.first().trackName)
        assertEquals("05:54", byArtist.first().trackTime)

        val byTitle = repository.searchTracksContains("STARLIGHT")
        assertEquals(1, byTitle.size)
        assertEquals("Muse", byTitle.first().artistName)
        assertEquals("04:00", byTitle.first().trackTime)
    }

    @Test
    fun searchTracksContains_returnsEmptyListWhenNothingMatches() = runBlocking {
        val repository = TracksRepositoryImpl(
            networkClient = RetrofitNetworkClient(Storage()),
            simulatedDelayMs = 0L
        )

        val result = repository.searchTracksContains("nonexistent-track-query")
        assertTrue(result.isEmpty())
    }

    @Test(expected = IOException::class)
    fun searchTracksContains_throwsIOExceptionOnErrorResponse(): Unit = runBlocking {
        val failingClient = object : NetworkClient {
            override fun doRequest(dto: Any): BaseResponse {
                return BaseResponse().apply { resultCode = 500 }
            }
        }
        val repository = TracksRepositoryImpl(
            networkClient = failingClient,
            simulatedDelayMs = 0L
        )

        repository.searchTracksContains("queen")
    }

    @Test
    fun searchTracksContains_formatsErrorWithInjectedTemplate() = runBlocking {
        val failingClient = object : NetworkClient {
            override fun doRequest(dto: Any): BaseResponse {
                return BaseResponse().apply { resultCode = 500 }
            }
        }
        val repository = TracksRepositoryImpl(
            networkClient = failingClient,
            simulatedDelayMs = 0L,
            errorMessageFormat = "Search failed (code %1\$d)"
        )

        val error = runCatching { repository.searchTracksContains("queen") }.exceptionOrNull()
        assertTrue(error is IOException)
        assertEquals("Search failed (code 500)", error?.message)
    }

    @Test
    fun retrofitNetworkClient_returnsOkForSearchRequestAndBadRequestOtherwise() {
        val client = RetrofitNetworkClient(Storage())

        val validResponse = client.doRequest(TracksSearchRequest("queen"))
        assertEquals(200, validResponse.resultCode)
        assertTrue(validResponse is TrackSearchResponse)
        assertEquals(10, (validResponse as TrackSearchResponse).results.size)

        val invalidResponse = client.doRequest("unsupported")
        assertEquals(400, invalidResponse.resultCode)
    }
}
