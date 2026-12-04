package com.vibeyoutube.player.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vibeyoutube.player.data.model.VideoDetails
import com.vibeyoutube.player.data.model.VideoStream
import com.vibeyoutube.player.data.repository.VideoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val videoRepository: VideoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState

    fun loadVideo(videoId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            videoRepository.getVideoDetails(videoId, forceRefresh = true)
                .onSuccess { details ->
                    val videoStream = details.streams.firstOrNull()
                    val audioStream = details.audioStreams.firstOrNull()
                    _uiState.value = _uiState.value.copy(
                        videoDetails = details,
                        currentVideoStream = videoStream,
                        currentAudioStream = audioStream,
                        availableStreams = details.streams,
                        availableAudioStreams = details.audioStreams,
                        sponsorSegments = details.comments?.let { it.comments }?.map { _ ->
                            // Will be loaded separately
                        } ?: emptyList(),
                        isLoading = false
                    )
                    // Load sponsor segments
                    loadSponsorSegments(videoId)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = error.message ?: "Failed to load video"
                    )
                }
        }
    }

    private fun loadSponsorSegments(videoId: String) {
        viewModelScope.launch {
            val segments = videoRepository.getSponsorSegments(videoId)
            _uiState.value = _uiState.value.copy(sponsorSegments = segments)
        }
    }

    fun updateQuality(stream: VideoStream) {
        _uiState.value = _uiState.value.copy(currentVideoStream = stream)
    }

    fun updateSpeed(speed: Float) {
        _uiState.value = _uiState.value.copy(playbackSpeed = speed)
    }

    fun toggleFullscreen() {
        _uiState.value = _uiState.value.copy(isFullscreen = !_uiState.value.isFullscreen)
    }

    fun updatePosition(position: Long, duration: Long, bufferedPosition: Long) {
        _uiState.value = _uiState.value.copy(
            currentPosition = position,
            duration = duration,
            bufferedPosition = bufferedPosition
        )
    }

    fun updatePlayingState(isPlaying: Boolean) {
        _uiState.value = _uiState.value.copy(isPlaying = isPlaying)
    }

    data class PlayerUiState(
        val videoDetails: VideoDetails? = null,
        val currentVideoStream: VideoStream? = null,
        val currentAudioStream: VideoStream? = null,
        val availableStreams: List<VideoStream> = emptyList(),
        val availableAudioStreams: List<VideoStream> = emptyList(),
        val sponsorSegments: List<com.vibeyoutube.player.data.model.SponsorSegment> = emptyList(),
        val isLoading: Boolean = false,
        val error: String? = null,
        val isPlaying: Boolean = false,
        val currentPosition: Long = 0,
        val duration: Long = 0,
        val bufferedPosition: Long = 0,
        val playbackSpeed: Float = 1f,
        val isFullscreen: Boolean = false,
        val showControls: Boolean = true,
        val showQualitySelector: Boolean = false,
        val showSpeedSelector: Boolean = false
    )
}