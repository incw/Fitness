package dev.smolyakoff.fitness.features.workouts.api

import dev.smolyakoff.fitness.features.workouts.data.WorkoutDto
import retrofit2.http.GET

interface WorkoutsApi {

    @GET("get_workouts")
    suspend fun getWorkouts(): List<WorkoutDto>
}
