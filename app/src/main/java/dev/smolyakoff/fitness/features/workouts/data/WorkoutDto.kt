package dev.smolyakoff.fitness.features.workouts.data

import com.google.gson.annotations.SerializedName

/**
 * @param id ID тренировки
 * @param title Заголовок
 * @param description Описание
 * @param type 1 - тренировка, 2 - эфир, 3 - комплекс
 * @param duration Длительность
 */
data class WorkoutDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("title")
    val title: String,

    @SerializedName("description")
    val description: String?,
    @SerializedName("type")
    val type: Int,

    @SerializedName("duration")
    val duration: String
)
