package com.example.postsapp.ui.home

import com.example.postsapp.FakePostDao
import com.example.postsapp.FakePostsApi
import com.example.postsapp.FakeSessionStore
import com.example.postsapp.data.PostsRepositoryImpl
import com.example.postsapp.data.remote.PostDto
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val api = FakePostsApi { listOf(PostDto(1, "one", "a")) }
    private val session = FakeSessionStore("user@example.com")
    private val repository = PostsRepositoryImpl(api, FakePostDao(), session)

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `clicking a post adds it to favorites and clicking again removes it`() = runBlocking {
        val viewModel = HomeViewModel(repository, session)

        viewModel.toggleFavorite(post())
        assertEquals(true, post().isFavorite)

        viewModel.toggleFavorite(post())
        assertEquals(false, post().isFavorite)
    }

    @Test
    fun `removing a favorite can be undone`() = runBlocking {
        val viewModel = HomeViewModel(repository, session)
        viewModel.toggleFavorite(post())

        viewModel.removeFavorite(1)
        assertEquals(false, post().isFavorite)
        assertEquals(HomeEvent.FavoriteRemoved(1), viewModel.events.first())

        viewModel.undoRemoveFavorite(1)
        assertEquals(true, post().isFavorite)
    }

    @Test
    fun `failed refresh is reported`() = runBlocking {
        api.response = { throw IOException("offline") }

        val viewModel = HomeViewModel(repository, session)

        assertEquals(HomeEvent.RefreshFailed, viewModel.events.first())
    }

    @Test
    fun `logging out clears the session`() {
        HomeViewModel(repository, session).logOut()

        assertNull(session.userEmail)
    }

    private suspend fun post() = repository.observePosts().first().single()
}
