package dev.smolyakoff.fitness.features.workouts.presentation

import dev.smolyakoff.fitness.R
import dev.smolyakoff.fitness.features.workouts.domain.WorkoutType

fun WorkoutType.toResId(): Int {
    return when (this) {
        WorkoutType.WORKOUT -> R.string.workout_type_workout
        WorkoutType.LIVE_BROADCAST -> R.string.workout_type_live
        WorkoutType.COMPLEX -> R.string.workout_type_complex
    }
}
