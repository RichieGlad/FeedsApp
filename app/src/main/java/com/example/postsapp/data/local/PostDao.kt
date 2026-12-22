package com.example.postsapp.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.postsapp.data.Post
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {

    @Query(
        """
        SELECT p.id, p.title, p.body, f.postId IS NOT NULL AS isFavorite
        FROM posts p
        LEFT JOIN favorites f ON f.postId = p.id AND f.userEmail = :userEmail
        ORDER BY p.id
        """
    )
    fun observePosts(userEmail: String): Flow<List<Post>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePosts(posts: List<PostEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Delete
    suspend fun removeFavorite(favorite: FavoriteEntity)
}
