package dev.smolyakoff.fitness.features.video.domain

interface VideoRepository {
    suspend fun getVideo(id: Int): Result<Video>
}
