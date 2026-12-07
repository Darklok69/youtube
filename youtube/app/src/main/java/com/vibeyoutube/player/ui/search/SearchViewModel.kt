package com.vibeyoutube.player.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibeyoutube.player.data.model.UiVideo
import com.vibeyoutube.player.data.repository.VideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val videoRepository: VideoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SearchUiState(
            trendingSearches = listOf("Music videos", "Gaming", "Learning", "Trending videos")
        )
    )
    val uiState: StateFlow<SearchUiState> = _uiState

    private var searchJob: Job? = null

    init {
        refreshRecentSearches()
    }

    fun search(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            clearSearch()
            return
        }

        searchJob?.cancel()
        _uiState.value = _uiState.value.copy(
            query = trimmed,
            videos = emptyList(),
            isLoading = true,
            showResults = true,
            error = null
        )

        searchJob = viewModelScope.launch {
            val result = videoRepository.search(trimmed)
            if (!isActive) return@launch

            result.onSuccess { searchResult ->
                _uiState.value = _uiState.value.copy(
                    videos = searchResult.videos,
                    isLoading = false,
                    showResults = true,
                    error = null
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    videos = emptyList(),
                    isLoading = false,
                    showResults = true,
                    error = error.message ?: "Search failed. Check your connection and try again."
                )
            }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _uiState.value = _uiState.value.copy(
            query = "",
            videos = emptyList(),
            isLoading = false,
            showResults = false,
            error = null
        )
    }

    fun addToHistory(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            videoRepository.addSearchHistory(trimmed)
            refreshRecentSearches()
        }
    }

    private fun refreshRecentSearches() {
        viewModelScope.launch {
            val recent = runCatching { videoRepository.getSearchHistory(10) }.getOrDefault(emptyList())
            _uiState.value = _uiState.value.copy(recentSearches = recent)
        }
    }

    data class SearchUiState(
        val query: String = "",
        val videos: List<UiVideo> = emptyList(),
        val isLoading: Boolean = false,
        val showResults: Boolean = false,
        val error: String? = null,
        val recentSearches: List<String> = emptyList(),
        val trendingSearches: List<String> = emptyList()
    )
}
