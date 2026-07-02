package dev.smolyakoff.fitness.features.video.api

import dev.smolyakoff.fitness.features.video.data.VideoDto
import retrofit2.http.GET
import retrofit2.http.Query

interface VideoApi {
    @GET("get_video")
    suspend fun getVideo(@Query("id") id: Int): VideoDto
}
