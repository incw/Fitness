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
        1 -> WorkoutType.Workout
        2 -> WorkoutType.LiveBroadcast
        3 -> WorkoutType.Complex
        else -> null
    }
