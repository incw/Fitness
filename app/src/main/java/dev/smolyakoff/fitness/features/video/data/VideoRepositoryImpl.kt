package dev.smolyakoff.fitness.features.video.data

import dev.smolyakoff.fitness.features.video.api.VideoApi
import dev.smolyakoff.fitness.features.video.domain.Video
import dev.smolyakoff.fitness.features.video.domain.VideoRepository
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class VideoRepositoryImpl @Inject constructor(
    private val api: VideoApi
) : VideoRepository {

    override suspend fun getVideo(id: Int): Result<Video> {
        return try {
            val response = api.getVideo(id).toVideo()
            Result.success(response)
        } catch (c: CancellationException) {
            throw c
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}
