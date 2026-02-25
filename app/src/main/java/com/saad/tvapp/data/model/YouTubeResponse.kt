package com.saad.tvapp.data.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class YouTubeResponse(
    val items: List<YouTubeItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class YouTubeItem(
    val id: YouTubeId,
    val snippet: YouTubeSnippet
)

@JsonClass(generateAdapter = true)
data class YouTubeId(
    @Json(name = "videoId") val videoId: String?
)

@JsonClass(generateAdapter = true)
data class YouTubeSnippet(
    val title: String,
    val description: String,
    val thumbnails: YouTubeThumbs,
    @Json(name = "liveBroadcastContent") val liveBroadcastContent: String = "none"
)

@JsonClass(generateAdapter = true)
data class YouTubeThumbs(
    val high: Thumb
)

@JsonClass(generateAdapter = true)
data class Thumb(val url: String)
