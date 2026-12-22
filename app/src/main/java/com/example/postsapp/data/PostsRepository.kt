package com.example.postsapp.data

import com.example.postsapp.data.local.FavoriteEntity
import com.example.postsapp.data.local.PostDao
import com.example.postsapp.data.local.PostEntity
import com.example.postsapp.data.remote.PostsApi
import com.example.postsapp.data.session.SessionStore
import com.google.gson.JsonParseException
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException

interface PostsRepository {
    /** Posts cached on the device. Emits again whenever posts or favorites change. */
    fun observePosts(): Flow<List<Post>>

    /** Downloads posts into the cache. Returns false if they could not be fetched. */
    suspend fun refreshPosts(): Boolean

    suspend fun setFavorite(postId: Int, isFavorite: Boolean)
}

/** Room is the single source of truth; the network only ever writes into it. */
class PostsRepositoryImpl @Inject constructor(
    private val api: PostsApi,
    private val postDao: PostDao,
    private val sessionStore: SessionStore,
) : PostsRepository {

    override fun observePosts(): Flow<List<Post>> = postDao.observePosts(currentUser())

    override suspend fun refreshPosts(): Boolean {
        val posts = try {
            api.getPosts()
        } catch (e: IOException) {
            return false // Offline or timed out
        } catch (e: HttpException) {
            return false // Non-2xx response
        } catch (e: JsonParseException) {
            return false // Not the expected JSON, e.g. a Wi-Fi login page
        }
        postDao.savePosts(posts.map { PostEntity(it.id, it.title, it.body) })
        return true
    }

    override suspend fun setFavorite(postId: Int, isFavorite: Boolean) {
        val favorite = FavoriteEntity(currentUser(), postId)
        if (isFavorite) postDao.addFavorite(favorite) else postDao.removeFavorite(favorite)
    }

    private fun currentUser(): String =
        checkNotNull(sessionStore.userEmail) { "Posts are only available after login" }
}
