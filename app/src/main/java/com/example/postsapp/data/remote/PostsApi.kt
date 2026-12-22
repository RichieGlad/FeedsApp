package com.example.postsapp.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET

interface PostsApi {
    @GET("posts")
    suspend fun getPosts(): List<PostDto>
}

data class PostDto(
    @SerializedName("id") val id: Int,
    @SerializedName("title") val title: String,
    @SerializedName("body") val body: String,
)
