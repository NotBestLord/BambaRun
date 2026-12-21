package com.notlord.bambarun.model

data class Score(
    val name: String,
    val score: Long,
    val timestamp: Long,
    val lat: Double? = null,
    val lng: Double? = null
) {
    val hasLocation: Boolean
        get() = lat != null && lng != null
}