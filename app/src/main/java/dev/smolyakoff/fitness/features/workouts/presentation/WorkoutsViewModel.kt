package dev.smolyakoff.fitness.features.workouts.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.smolyakoff.fitness.features.workouts.domain.FilterRequest
import dev.smolyakoff.fitness.features.workouts.domain.Workout
import dev.smolyakoff.fitness.features.workouts.domain.WorkoutType
import dev.smolyakoff.fitness.features.workouts.domain.WorkoutsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed class WorkoutsUiState {
    data object Loading : WorkoutsUiState()
    data object Empty : WorkoutsUiState()
    data object EmptySearch : WorkoutsUiState()
    data class Success(val items: List<Workout>) : WorkoutsUiState()
    data object Error : WorkoutsUiState()
}

@HiltViewModel
class WorkoutsViewModel @Inject constructor(
    private val repository: WorkoutsRepository
) : ViewModel() {

    private val _selectedFilter = MutableStateFlow<WorkoutType?>(null)
    val selectedFilter = _selectedFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val retryFlow = MutableStateFlow(0)

    fun onRetry() {
        retryFlow.value++
    }

    fun onFilterSelected(type: WorkoutType?) {
        _selectedFilter.value = type
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    @OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<WorkoutsUiState> = combine(
        searchQuery
            .debounce(400),
        selectedFilter,
        retryFlow
    ) { query, type, _ ->
        FilterRequest(
            query = query,
            type = type
        )
    }
        .mapLatest { request ->
            repository.getWorkouts(request).fold(
                onSuccess = { workouts ->

                    val newState = if (workouts.isEmpty()) {
                        val hasActiveFilters =
                            request.query.isNotBlank() ||
                                    request.type != null

                        if (hasActiveFilters) {
                            WorkoutsUiState.EmptySearch
                        } else {
                            WorkoutsUiState.Empty
                        }
                    } else {
                        WorkoutsUiState.Success(workouts)
                    }

                    newState
                },
                onFailure = {
                    WorkoutsUiState.Error
                }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = WorkoutsUiState.Loading
        )

}
