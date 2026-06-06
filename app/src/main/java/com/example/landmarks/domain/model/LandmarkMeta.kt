package com.example.landmarks.domain.model

import java.util.Locale

data class LandmarkMeta(
    val label: Int,
    val latitude: Double,
    val longitude: Double,
    val street: String
) {
    val formattedCoordinate: String
        get() = String.format(Locale("ru", "RU"), "%.4f° с.ш., %.4f° в.д.", latitude, longitude)
}
