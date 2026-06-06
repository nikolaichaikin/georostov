package com.example.landmarks.data.local.assets

import android.content.Context
import com.example.landmarks.domain.model.LandmarkMeta
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LandmarkMetadataProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private data class JsonMeta(
        val street: String,
        val lat: Double,
        val lon: Double
    )

    val metadata: Map<Int, LandmarkMeta> by lazy { loadFromAssets() }

    private fun loadFromAssets(): Map<Int, LandmarkMeta> {
        return try {
            val json = context.assets.open("metadata.json")
                .bufferedReader().readText()
            val type = object : TypeToken<Map<String, JsonMeta>>() {}.type
            val parsed: Map<String, JsonMeta> = Gson().fromJson(json, type)
            parsed.entries.mapNotNull { (key, value) ->
                val label = key.toIntOrNull() ?: return@mapNotNull null
                LandmarkMeta(
                    label = label,
                    latitude = value.lat,
                    longitude = value.lon,
                    street = value.street
                )
            }.associateBy { it.label }
        } catch (e: Exception) {
            emptyMap()
        }
    }
}
