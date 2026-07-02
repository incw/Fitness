package dev.smolyakoff.fitness.features.workouts.presentation

import dev.smolyakoff.fitness.R
import dev.smolyakoff.fitness.features.workouts.domain.WorkoutType

fun WorkoutType.toResId(): Int {
    return when (this) {
        WorkoutType.Workout -> R.string.workout_type_workout
        WorkoutType.LiveBroadcast -> R.string.workout_type_live
        WorkoutType.Complex -> R.string.workout_type_complex
    }
}
