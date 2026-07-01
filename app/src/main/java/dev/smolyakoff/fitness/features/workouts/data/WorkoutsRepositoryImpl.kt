package dev.smolyakoff.fitness.features.workouts.data

import dev.smolyakoff.fitness.features.workouts.api.WorkoutsApi
import dev.smolyakoff.fitness.features.workouts.domian.Workout
import dev.smolyakoff.fitness.features.workouts.domian.WorkoutsRepository
import javax.inject.Inject

class WorkoutsRepositoryImpl @Inject constructor(
    private val api: WorkoutsApi
) : WorkoutsRepository {

    override suspend fun getWorkouts(): List<Workout> {
        return api.getWorkouts().map { it.toWorkout() }
    }
}
