package com.example.postsapp

import com.example.postsapp.data.Post
import com.example.postsapp.data.local.FavoriteEntity
import com.example.postsapp.data.local.PostDao
import com.example.postsapp.data.local.PostEntity
import com.example.postsapp.data.remote.PostDto
import com.example.postsapp.data.remote.PostsApi
import com.example.postsapp.data.session.SessionStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

class FakeSessionStore(override var userEmail: String? = null) : SessionStore {
    override fun logIn(email: String) {
        userEmail = email
    }

    override fun logOut() {
        userEmail = null
    }
}

class FakePostsApi(var response: () -> List<PostDto>) : PostsApi {
    override suspend fun getPosts(): List<PostDto> = response()
}

class FakePostDao : PostDao {
    private val posts = MutableStateFlow(emptyMap<Int, PostEntity>())
    private val favorites = MutableStateFlow(emptySet<FavoriteEntity>())

    override fun observePosts(userEmail: String): Flow<List<Post>> =
        combine(posts, favorites) { posts, favorites ->
            posts.values.sortedBy { it.id }.map {
                Post(it.id, it.title, it.body, FavoriteEntity(userEmail, it.id) in favorites)
            }
        }

    override suspend fun savePosts(posts: List<PostEntity>) {
        this.posts.value += posts.associateBy { it.id }
    }

    override suspend fun addFavorite(favorite: FavoriteEntity) {
        favorites.value += favorite
    }

    override suspend fun removeFavorite(favorite: FavoriteEntity) {
        favorites.value -= favorite
    }
}
