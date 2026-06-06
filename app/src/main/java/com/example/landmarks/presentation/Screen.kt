package com.example.landmarks.presentation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Camera : Screen("camera")
    object Result : Screen("result/{entryMode}") {
        fun createRouteNew(photoUri: String) = "result/new_${UriEncoder.encode(photoUri)}"
        fun createRouteHistory(historyId: Long) = "result/history_$historyId"
    }
    object History : Screen("history")
    object Settings : Screen("settings")
}

object UriEncoder {
    fun encode(uri: String): String {
        return android.util.Base64.encodeToString(uri.toByteArray(Charsets.UTF_8), android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP)
    }
    fun decode(base64Uri: String): String {
        return try {
            String(android.util.Base64.decode(base64Uri, android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP), Charsets.UTF_8)
        } catch (e: Exception) {
            base64Uri
        }
    }
}
