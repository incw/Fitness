package dev.smolyakoff.fitness.features.workouts.domain

data class Workout(
    val id: Int,
    val title: String,
    val description: String?,
    val type: WorkoutType?,
    val durationMinutes: Int?,
)
