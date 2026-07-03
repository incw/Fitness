package dev.smolyakoff.fitness.features.video.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.smolyakoff.fitness.features.video.domain.VideoRepository
import dev.smolyakoff.fitness.features.workouts.domain.WorkoutType
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class VideoUiState {

    data object Loading : VideoUiState()

    data object Empty : VideoUiState()

    data class Success(
        val videoUrl: String,
        val title: String?,
        val description: String?,
        val durationMinutes: Int?,
        val workoutType: WorkoutType?,
    ) : VideoUiState()

    data object Error : VideoUiState()
}

@HiltViewModel
class VideoViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val repository: VideoRepository
) : ViewModel() {

    private val workoutId: Int? = savedStateHandle[VideoArgs.WORKOUT_ID]

    private val title: String? = savedStateHandle[VideoArgs.TITLE]

    private val description: String? = savedStateHandle[VideoArgs.DESCRIPTION]

    private val workoutType: WorkoutType? =
        savedStateHandle.get<String>(VideoArgs.WORKOUT_TYPE)
            ?.let { typeName ->
                WorkoutType.entries.find { it.name == typeName }
            }

    val playbackPosition: Long
        get() = savedStateHandle[KEY_PLAYBACK_POSITION] ?: 0L

    val playWhenReady: Boolean
        get() = savedStateHandle[KEY_PLAY_WHEN_READY] ?: true

    private val _uiState = MutableStateFlow<VideoUiState>(VideoUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun onRetry() {
        loadVideo()
    }

    fun savePlaybackState(
        position: Long,
        playWhenReady: Boolean
    ) {
        savedStateHandle[KEY_PLAYBACK_POSITION] =
            position.coerceAtLeast(0L)
        savedStateHandle[KEY_PLAY_WHEN_READY] = playWhenReady
    }

    private fun loadVideo() {
        val id = workoutId
        if (id == null) {
            _uiState.value = VideoUiState.Error
            return
        }

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = VideoUiState.Loading

            repository.getVideo(id)
                .fold(
                    onSuccess = { video ->
                        val newState = if (video.url.isNotBlank()) {
                            VideoUiState.Success(
                                videoUrl = video.url,
                                title = title,
                                description = description,
                                durationMinutes = video.durationMinutes,
                                workoutType = workoutType,
                            )
                        } else {
                            VideoUiState.Empty
                        }
                        _uiState.value = newState
                    },
                    onFailure = {
                        _uiState.value = VideoUiState.Error
                    },
                )
        }
    }

    init {
        loadVideo()
    }

    private companion object {
        const val KEY_PLAYBACK_POSITION = "playback_position"
        const val KEY_PLAY_WHEN_READY = "play_when_ready"
    }
}
