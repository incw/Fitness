package dev.smolyakoff.fitness.features.video.di

import android.content.Context
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.Cache
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.smolyakoff.fitness.features.video.api.VideoApi
import dev.smolyakoff.fitness.features.video.data.VideoRepositoryImpl
import dev.smolyakoff.fitness.features.video.domain.VideoRepository
import retrofit2.Retrofit
import java.io.File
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

        @Provides
        @Singleton
        fun provideVideoCache(
            @ApplicationContext context: Context
        ): Cache {
            return SimpleCache(
                File(context.cacheDir, "video_cache"),
                LeastRecentlyUsedCacheEvictor(
                    256L * 1024 * 1024 // 256 МБ
                ),
                StandaloneDatabaseProvider(context)
            )
        }

        @Provides
        @Singleton
        fun provideCacheDataSourceFactory(
            cache: Cache
        ): CacheDataSource.Factory {
            val networkFactory = DefaultHttpDataSource.Factory()
                .setAllowCrossProtocolRedirects(true)

            return CacheDataSource.Factory()
                .setCache(cache)
                .setUpstreamDataSourceFactory(networkFactory)
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
        }
    }

}


