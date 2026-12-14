package com.practicum.playlistmaker.data.dto

data class TrackSearchResponse(
    val results: List<TrackDto>
) : BaseResponse()
