package com.example.postsapp.data

/** A post as the UI sees it, including whether the current user has favorited it. */
data class Post(
    val id: Int,
    val title: String,
    val body: String,
    val isFavorite: Boolean,
)
