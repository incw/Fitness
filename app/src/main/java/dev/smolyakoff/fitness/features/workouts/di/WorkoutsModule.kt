package dev.smolyakoff.fitness.features.workouts.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.smolyakoff.fitness.features.workouts.api.WorkoutsApi
import dev.smolyakoff.fitness.features.workouts.data.WorkoutsRepositoryImpl
import dev.smolyakoff.fitness.features.workouts.domain.WorkoutsRepository
import retrofit2.Retrofit
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
class WorkoutsModule {

    @Provides
    @Singleton
    fun provideWorkoutsApi(retrofit: Retrofit): WorkoutsApi {
        return retrofit.create(WorkoutsApi::class.java)
    }
}

@InstallIn(SingletonComponent::class)
@Module
abstract class WorkoutsBinds {
    @Binds
    abstract fun provideWorkoutsRepository(impl: WorkoutsRepositoryImpl): WorkoutsRepository
}
