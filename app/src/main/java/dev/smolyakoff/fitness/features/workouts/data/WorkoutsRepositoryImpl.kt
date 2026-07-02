package dev.smolyakoff.fitness.features.workouts.data

import dev.smolyakoff.fitness.features.workouts.api.WorkoutsApi
import dev.smolyakoff.fitness.features.workouts.domain.FilterRequest
import dev.smolyakoff.fitness.features.workouts.domain.Workout
import dev.smolyakoff.fitness.features.workouts.domain.WorkoutsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WorkoutsRepositoryImpl @Inject constructor(
    private val api: WorkoutsApi
) : WorkoutsRepository {

    private val mutex = Mutex()
    private var cached: List<Workout>? = null

    override suspend fun getWorkouts(
        filterRequest: FilterRequest
    ): Result<List<Workout>> {
        return try {
            val response = getOrLoadWorkouts()

            val query = filterRequest.query
            val type = filterRequest.type
            val normalizedQuery = query.trim()

            val filteredItems = response
                .filter { workout ->
                    val matchesQuery =
                        normalizedQuery.isEmpty() || workout.title.contains(
                            other = normalizedQuery,
                            ignoreCase = true
                        )

                    val matchesType = type == null || workout.type == type

                    matchesQuery && matchesType
                }

            Result.success(filteredItems)

        } catch (c: CancellationException) {
            throw c
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun getOrLoadWorkouts(): List<Workout> {
        return mutex.withLock {
            cached?.let {
                return@withLock it
            }
            api.getWorkouts()
                .map { it.toWorkout() }
                .also { cached = it }
        }
    }

}
