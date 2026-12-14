package com.practicum.playlistmaker.data.network

import com.practicum.playlistmaker.data.dto.TrackDto

class Storage {
    fun getTracks(): List<TrackDto> = catalog

    private val catalog = listOf(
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
