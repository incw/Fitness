package dev.smolyakoff.fitness.features.workouts.domain

interface WorkoutsRepository {
    suspend fun getWorkouts(): List<Workout>
}
