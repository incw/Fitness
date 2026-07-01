package dev.smolyakoff.fitness.features.workouts.domian

interface WorkoutsRepository {
    suspend fun getWorkouts(): List<Workout>
}
