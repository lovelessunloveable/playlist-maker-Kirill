package com.practicum.playlistmaker.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.practicum.playlistmaker.domain.api.TrackSearchInteractor
import com.practicum.playlistmaker.domain.model.Track
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(
    private val trackSearchInteractor: TrackSearchInteractor
) : ViewModel() {
    private val _searchScreenState = MutableStateFlow<SearchState>(SearchState.Initial)
    val searchScreenState: StateFlow<SearchState> = _searchScreenState.asStateFlow()

    private var activeSearchJob: Job? = null

    var selectedTrack: Track? = null
        private set

    fun searchTracks(rawQuery: String) {
        val expression = rawQuery.trim()
        if (expression.isEmpty()) {
            clearSearch()
            return
        }

        activeSearchJob?.cancel()
        activeSearchJob = viewModelScope.launch(Dispatchers.IO) {
            _searchScreenState.value = SearchState.Searching
            try {
                val tracks = trackSearchInteractor.searchTracks(expression)
                _searchScreenState.value = SearchState.Success(tracks)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                _searchScreenState.value = SearchState.Fail(error.message.orEmpty())
            }
        }
    }

    fun clearSearch() {
        activeSearchJob?.cancel()
        _searchScreenState.value = SearchState.Initial
        selectedTrack = null
    }

    fun selectTrack(track: Track) {
        selectedTrack = track
    }
}
