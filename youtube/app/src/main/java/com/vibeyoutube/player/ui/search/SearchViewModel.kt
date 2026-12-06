package com.vibeyoutube.player.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.cachedIn
import com.vibeyoutube.player.data.model.SearchResult
import com.vibeyoutube.player.data.model.UiVideo
import com.vibeyoutube.player.data.repository.VideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val videoRepository: VideoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState

    private val _searchResultsPager = Pager(PagingConfig(pageSize = 20)) {
        object : androidx.paging.PagingSource<Int, UiVideo>() {
            override suspend fun load(params: PagingSource.LoadParams<Int>): PagingSource.LoadResult<Int, UiVideo> {
                val query = _uiState.value.query
                if (query.isBlank()) return PagingSource.LoadResult.Page(emptyList(), null, null)

                return try {
                    val page = params.key ?: 1
                    val result = videoRepository.search(query, if (page > 1) "page=$page" else null).getOrThrow()
                    PagingSource.LoadResult.Page(
                        data = result.videos,
                        prevKey = if (page == 1) null else page - 1,
                        nextKey = if (result.videos.size < 20) null else page + 1
                    )
                } catch (e: Exception) {
                    PagingSource.LoadResult.Error(e)
                }
            }

            override fun getRefreshKey(state: androidx.paging.PagingState<Int, UiVideo>): Int? {
                return state.anchorPosition?.let { state.closestPageToPosition(it)?.prevKey?.plus(1) }
            }
        }
    }.flow.cachedIn(viewModelScope)

    val searchResultsFlow = _searchResultsPager

    fun search(query: String) {
        val trimmed = query.trim()
        if (trimmed.isBlank()) {
            _uiState.value = _uiState.value.copy(query = "", videos = emptyList(), showResults = false)
            return
        }
        _uiState.value = _uiState.value.copy(query = trimmed, isLoading = true, showResults = true)
    }

    fun clearSearch() {
        _uiState.value = SearchUiState()
    }

    fun addToHistory(query: String) {
        viewModelScope.launch { videoRepository.addSearchHistory(query) }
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