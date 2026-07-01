package dev.smolyakoff.fitness.features.workouts.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.smolyakoff.fitness.features.workouts.domian.Workout
import dev.smolyakoff.fitness.features.workouts.domian.WorkoutsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class WorkoutsUiState {
    data object Loading : WorkoutsUiState()
    data object Empty : WorkoutsUiState()
    data class Success(val items: List<Workout>) : WorkoutsUiState()
    data class Error(val errorMessage: String?) : WorkoutsUiState()
}

@HiltViewModel
class WorkoutsViewModel @Inject constructor(
    private val repository: WorkoutsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<WorkoutsUiState>(WorkoutsUiState.Loading)
    val uiState = _uiState.asStateFlow()

    fun loadWorkouts() {
        viewModelScope.launch {
            val workouts = repository.getWorkouts()
            Log.i("workouts", workouts.toString())
        }
    }

    init {
        loadWorkouts()
    }

}
