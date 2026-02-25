package com.saad.tvapp.data.remote

import com.saad.tvapp.data.model.ContentItem
import com.saad.tvapp.data.model.YouTubeResponse
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

interface JsonFeedApi {
    @GET
    suspend fun getContent(@Url url: String): List<ContentItem>
}

interface YouTubeApi {
    @GET("youtube/v3/search")
    suspend fun search(
        @Query("part") part: String = "snippet",
        @Query("q") query: String,
        @Query("type") type: String = "video",
        @Query("maxResults") maxResults: Int = 12,
        @Query("key") apiKey: String
    ): YouTubeResponse
}
