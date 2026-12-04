package com.vibeyoutube.player.ui.library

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
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val videoRepository: VideoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LibraryUiState())
    val uiState: StateFlow<LibraryUiState> = _uiState

    // History
    val historyFlow = Pager(PagingConfig(pageSize = 20)) {
        videoRepository.getHistoryPaged()
    }.flow.cachedIn(viewModelScope)

    // Watch Later
    val watchLaterFlow = Pager(PagingConfig(pageSize = 20)) {
        videoRepository.getWatchLaterPaged()
    }.flow.cachedIn(viewModelScope)

    // Liked Videos
    val likedFlow = Pager(PagingConfig(pageSize = 20)) {
        videoRepository.getLikedPaged()
    }.flow.cachedIn(viewModelScope)

    // Downloads
    val downloadsFlow = Pager(PagingConfig(pageSize = 20)) {
        videoRepository.getAllDownloadsPaged()
    }.flow.cachedIn(viewModelScope)

    fun refreshAll() {
        // Triggers refresh of all paging sources
    }

    data class LibraryUiState(
        val selectedTab: LibraryTab = LibraryTab.History,
        val isLoading: Boolean = false
    )

    enum class LibraryTab {
        History, WatchLater, Liked, Downloads, Playlists
    }
}