package dev.smolyakoff.fitness.features.workouts.domian

data class Workout(
    val id: Int,
    val title: String,
    val description: String?,
    val type: WorkoutType,
    val durationDesc: String,
)
