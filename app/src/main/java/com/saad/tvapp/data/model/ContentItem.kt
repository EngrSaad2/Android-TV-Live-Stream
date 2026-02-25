package com.saad.tvapp.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ContentItem(
    val id: String,
    val title: String,
    val type: String,
    val category: String,
    val thumbnail: String,
    val videoUrl: String,
    val description: String = "",
    val duration: String = "",
    val isLive: Boolean = false,
    val programTitle: String? = null
)
