package com.practicum.playlistmaker.data.network

import com.practicum.playlistmaker.data.NetworkClient
import com.practicum.playlistmaker.data.dto.BaseResponse
import com.practicum.playlistmaker.data.dto.TrackSearchResponse
import com.practicum.playlistmaker.data.dto.TracksSearchRequest

class RetrofitNetworkClient(
    private val storage: Storage
) : NetworkClient {
    override fun doRequest(dto: Any): BaseResponse {
        return when (dto) {
            is TracksSearchRequest -> TrackSearchResponse(storage.getTracks()).apply {
                resultCode = HTTP_OK
            }
            else -> BaseResponse().apply {
                resultCode = HTTP_BAD_REQUEST
            }
        }
    }

    private companion object {
        const val HTTP_OK = 200
        const val HTTP_BAD_REQUEST = 400
    }
}
