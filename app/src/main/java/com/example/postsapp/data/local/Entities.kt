package com.example.postsapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val body: String,
)

/**
 * Favorites live in their own table so that refreshing posts never overwrites them,
 * and are keyed by email so that each account keeps its own list.
 */
@Entity(tableName = "favorites", primaryKeys = ["userEmail", "postId"])
data class FavoriteEntity(
    val userEmail: String,
    val postId: Int,
)
