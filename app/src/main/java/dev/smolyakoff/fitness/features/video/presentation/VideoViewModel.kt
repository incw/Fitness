package dev.smolyakoff.fitness.features.video.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.smolyakoff.fitness.features.video.domain.VideoRepository
import dev.smolyakoff.fitness.features.video.presentation.VideoFragment.Companion.ARG_DESCRIPTION
import dev.smolyakoff.fitness.features.video.presentation.VideoFragment.Companion.ARG_TITLE
import dev.smolyakoff.fitness.features.video.presentation.VideoFragment.Companion.ARG_WORKOUT_ID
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
    ) : VideoUiState()

    data object Error : VideoUiState()
}

@HiltViewModel
class VideoViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repository: VideoRepository
) : ViewModel() {

    private val workoutId: Int? = savedStateHandle[ARG_WORKOUT_ID]

    private val title: String? = savedStateHandle[ARG_TITLE]

    private val description: String? = savedStateHandle[ARG_DESCRIPTION]

    private val _uiState = MutableStateFlow<VideoUiState>(VideoUiState.Loading)
    val uiState = _uiState.asStateFlow()

    fun onRetry() {
        loadVideo()
    }

    private fun loadVideo() {
        if (workoutId == null) return
        viewModelScope.launch {
            repository.getVideo(workoutId)
                .fold(
                    onSuccess = {
                        val newState = if (it.url.isNotBlank()) {
                            VideoUiState.Success(
                                videoUrl = it.url,
                                title = title,
                                description = description,
                                durationMinutes =
                                    it.durationMinutes
                            )
                        } else {
                            VideoUiState.Empty
                        }
                        _uiState.value = newState
                    },
                    onFailure = {
                        _uiState.value = VideoUiState.Error
                    }
                )
        }
    }

    init {
        loadVideo()
    }
}
