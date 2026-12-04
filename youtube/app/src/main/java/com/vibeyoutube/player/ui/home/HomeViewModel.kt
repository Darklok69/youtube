package com.vibeyoutube.player.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.vibeyoutube.player.data.model.UiVideo
import com.vibeyoutube.player.data.repository.VideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val videoRepository: VideoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    private val _trendingPager = Pager(PagingConfig(pageSize = 20)) {
        videoRepository.getTrendingPaged()
    }.flow.cachedIn(viewModelScope)

    private val _shortsPager = Pager(PagingConfig(pageSize = 20)) {
        videoRepository.getShortsPaged()
    }.flow.cachedIn(viewModelScope)

    val trendingFlow = _trendingPager
    val shortsFlow = _shortsPager

    init {
        loadHomeFeed()
    }

    private fun loadHomeFeed() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            videoRepository.getHomeFeed().onSuccess { videos ->
                _uiState.value = _uiState.value.copy(
                    trendingVideos = videos,
                    isLoading = false
                )
            }.onFailure { error ->
                _uiState.value = _uiState.value.copy(
                    error = error.message,
                    isLoading = false
                )
            }
        }
    }

    fun refresh() {
        loadHomeFeed()
    }

    data class HomeUiState(
        val trendingVideos: List<UiVideo> = emptyList(),
        val recommendedVideos: List<UiVideo> = emptyList(),
        val shortsVideos: List<UiVideo> = emptyList(),
        val liveVideos: List<UiVideo> = emptyList(),
        val musicVideos: List<UiVideo> = emptyList(),
        val gamingVideos: List<UiVideo> = emptyList(),
        val learningVideos: List<UiVideo> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null
    )
}