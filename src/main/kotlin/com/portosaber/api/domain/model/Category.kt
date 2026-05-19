package com.portosaber.api.domain.model

enum class Category(val label: String) {
    PAINTING("Painting"),
    SONG("Song"),
    MUSIC_VIDEO("Music Video"),
    ANDROID_APP("Android App");

    companion object {
        fun fromString(value: String): Category? =
            entries.firstOrNull { it.name.equals(value.replace("-", "_"), ignoreCase = true) }
    }
}
