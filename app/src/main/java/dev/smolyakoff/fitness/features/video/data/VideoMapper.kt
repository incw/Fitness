package dev.smolyakoff.fitness.features.video.data

import dev.smolyakoff.fitness.features.video.domain.Video

fun VideoDto.toVideo(): Video {
    return Video(
        durationMinutes = duration.toIntOrNull(),
        url = url
    )
}
