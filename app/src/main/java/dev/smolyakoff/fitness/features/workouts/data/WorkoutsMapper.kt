package dev.smolyakoff.fitness.features.workouts.data

import dev.smolyakoff.fitness.features.workouts.domian.Workout
import dev.smolyakoff.fitness.features.workouts.domian.WorkoutType

fun WorkoutDto.toWorkout() =
    Workout(
        id = this.id,
        title = this.title,
        description = this.description,
        type = this.type.toWorkoutType(),
        durationDesc = this.duration,
    )

private fun Int.toWorkoutType() =
    when (this) {
        1 -> WorkoutType.Workout
        2 -> WorkoutType.LiveBroadcast
        3 -> WorkoutType.Complex
        else -> WorkoutType.Unknown
    }
