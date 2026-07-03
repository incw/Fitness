package dev.smolyakoff.fitness.features.workouts.data

import dev.smolyakoff.fitness.features.workouts.domain.Workout
import dev.smolyakoff.fitness.features.workouts.domain.WorkoutType

fun WorkoutDto.toWorkout() =
    Workout(
        id = this.id,
        title = this.title,
        description = this.description,
        type = this.type.toWorkoutType(),
        durationMinutes = this.duration.toIntOrNull(),
    )

private fun Int.toWorkoutType(): WorkoutType? =
    when (this) {
        1 -> WorkoutType.WORKOUT
        2 -> WorkoutType.LIVE_BROADCAST
        3 -> WorkoutType.COMPLEX
        else -> null
    }
