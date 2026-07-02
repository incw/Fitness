package dev.smolyakoff.fitness.features.video.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.smolyakoff.fitness.features.video.domain.VideoRepository
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VideoViewModel @Inject constructor(
    private val repository: VideoRepository
) : ViewModel() {

    fun loadVideo(id: Int) {
        viewModelScope.launch {
            repository.getVideo(id)
        }
    }
}
