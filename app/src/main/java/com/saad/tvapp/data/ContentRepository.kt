package com.saad.tvapp.data

import com.saad.tvapp.data.local.FavoriteEntity
import com.saad.tvapp.data.local.FavoritesDao
import com.saad.tvapp.data.model.ContentItem
import com.saad.tvapp.data.remote.ApiClient
import kotlinx.coroutines.flow.Flow

class ContentRepository(private val favoritesDao: FavoritesDao) {

    suspend fun fetchHomeData(githubJsonUrl: String, youtubeApiKey: String?): List<ContentItem> {
        val localFeed = runCatching { ApiClient.jsonFeedApi.getContent(githubJsonUrl) }.getOrElse { fallbackItems() }
        val youtube = if (youtubeApiKey.isNullOrBlank()) {
            emptyList()
        } else {
            runCatching {
                ApiClient.youtubeApi.search(query = "Islamic lectures nasheed live", apiKey = youtubeApiKey)
                    .items
                    .mapNotNull { item ->
                        item.id.videoId?.let { videoId ->
                            ContentItem(
                                id = "yt_$videoId",
                                title = item.snippet.title,
                                type = "youtube",
                                category = if (item.snippet.liveBroadcastContent == "live") "Live Islamic Channels" else "Trending",
                                thumbnail = item.snippet.thumbnails.high.url,
                                videoUrl = "https://www.youtube.com/watch?v=$videoId",
                                description = item.snippet.description,
                                duration = "YouTube",
                                isLive = item.snippet.liveBroadcastContent == "live"
                            )
                        }
                    }
            }.getOrElse { emptyList() }
        }
        return (localFeed + youtube).distinctBy { it.id }
    }

    fun observeFavorites(): Flow<List<FavoriteEntity>> = favoritesDao.observeAll()

    suspend fun toggleFavorite(item: ContentItem) {
        if (favoritesDao.isFavorite(item.id) > 0) {
            favoritesDao.remove(item.id)
        } else {
            favoritesDao.add(
                FavoriteEntity(
                    id = item.id,
                    title = item.title,
                    category = item.category,
                    thumbnail = item.thumbnail,
                    videoUrl = item.videoUrl,
                    description = item.description,
                    duration = item.duration,
                    isLive = item.isLive
                )
            )
        }
    }

    private fun fallbackItems() = listOf(
        ContentItem(
            id = "movie_1",
            title = "The Message",
            type = "movie",
            category = "Islamic Movies",
            thumbnail = "https://i.ytimg.com/vi/edrzQ87f5fw/hqdefault.jpg",
            videoUrl = "https://www.youtube.com/watch?v=edrzQ87f5fw",
            description = "Classic historical Islamic movie.",
            duration = "2h 57m"
        ),
        ContentItem(
            id = "nasheed_1",
            title = "Hasbi Rabbi",
            type = "nasheed",
            category = "Nasheed",
            thumbnail = "https://i.ytimg.com/vi/8fB5g8V3Vx4/hqdefault.jpg",
            videoUrl = "https://www.youtube.com/watch?v=8fB5g8V3Vx4",
            description = "Popular nasheed collection.",
            duration = "6m"
        ),
        ContentItem(
            id = "live_1",
            title = "Makkah Live",
            type = "live",
            category = "Live Islamic Channels",
            thumbnail = "https://i.ytimg.com/vi/vD0PZQnh4X4/hqdefault.jpg",
            videoUrl = "https://www.youtube.com/watch?v=vD0PZQnh4X4",
            description = "Live stream from Makkah.",
            duration = "Live",
            isLive = true,
            programTitle = "Live Tawaf"
        )
    )
}
