package com.example.postsapp.data

import com.example.postsapp.FakePostDao
import com.example.postsapp.FakePostsApi
import com.example.postsapp.FakeSessionStore
import com.example.postsapp.data.remote.PostDto
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PostsRepositoryTest {

    private val api = FakePostsApi { listOf(PostDto(1, "one", "a"), PostDto(2, "two", "b")) }
    private val session = FakeSessionStore("a@example.com")
    private val repository = PostsRepositoryImpl(api, FakePostDao(), session)

    @Test
    fun `cached posts stay available when the network fails`() = runBlocking {
        assertTrue(repository.refreshPosts())

        api.response = { throw IOException("offline") }

        assertFalse(repository.refreshPosts())
        assertEquals(listOf(1, 2), repository.observePosts().first().map { it.id })
    }

    @Test
    fun `favorites survive a refresh`() = runBlocking {
        repository.refreshPosts()
        repository.setFavorite(2, true)
        repository.refreshPosts()

        assertEquals(listOf(2), favoriteIds())
    }

    @Test
    fun `favorite can be removed`() = runBlocking {
        repository.refreshPosts()
        repository.setFavorite(2, true)
        repository.setFavorite(2, false)

        assertEquals(emptyList<Int>(), favoriteIds())
    }

    @Test
    fun `each account has its own favorites`() = runBlocking {
        repository.refreshPosts()
        repository.setFavorite(1, true)

        session.logIn("b@example.com")
        assertEquals(emptyList<Int>(), favoriteIds())

        session.logIn("a@example.com")
        assertEquals(listOf(1), favoriteIds())
    }

    private suspend fun favoriteIds() =
        repository.observePosts().first().filter { it.isFavorite }.map { it.id }
}
