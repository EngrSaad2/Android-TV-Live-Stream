package com.saad.tvapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val thumbnail: String,
    val videoUrl: String,
    val description: String,
    val duration: String,
    val isLive: Boolean
)
