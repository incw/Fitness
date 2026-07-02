package dev.smolyakoff.fitness.features.video.di

import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.smolyakoff.fitness.features.video.api.VideoApi
import dev.smolyakoff.fitness.features.video.data.VideoRepositoryImpl
import dev.smolyakoff.fitness.features.video.domain.VideoRepository
import retrofit2.Retrofit
import javax.inject.Singleton

@InstallIn(SingletonComponent::class)
@Module
abstract class VideoModule {

    @Binds
    abstract fun provideVideoRepository(impl: VideoRepositoryImpl): VideoRepository

    companion object {
        @Provides
        @Singleton
        fun provideVideoApi(retrofit: Retrofit): VideoApi {
            return retrofit.create(VideoApi::class.java)
        }
    }

}


