package dev.smolyakoff.fitness.features.workouts.domain

data class FilterRequest(
    val query: String,
    val type: WorkoutType?
)
