package dev.smolyakoff.fitness.features.video.data

import dev.smolyakoff.fitness.BuildConfig
import dev.smolyakoff.fitness.features.video.domain.Video

fun VideoDto.toVideo(): Video {

    val absoluteUrl =
        if (
            url.startsWith("http://") ||
            url.startsWith("https://")
        ) {
            url
        } else {
            BuildConfig.BASE_URL.trimEnd('/') +
                    "/" +
                    url.trimStart('/')
        }

    return Video(
        durationMinutes = duration.toIntOrNull(),
        url = absoluteUrl
    )
}
