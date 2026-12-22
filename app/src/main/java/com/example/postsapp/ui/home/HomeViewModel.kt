package com.example.postsapp.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.postsapp.data.Post
import com.example.postsapp.data.PostsRepository
import com.example.postsapp.data.session.SessionStore
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

data class PostsUiState(
    val posts: List<Post>,
    val isRefreshing: Boolean,
)

/** One-off messages, which must not be shown again after a rotation. */
sealed interface HomeEvent {
    data object RefreshFailed : HomeEvent
    data class FavoriteRemoved(val postId: Int) : HomeEvent
}

/** Shared by [HomeActivity] and both of its tabs. */
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: PostsRepository,
    private val sessionStore: SessionStore,
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val _events = Channel<HomeEvent>(Channel.BUFFERED)

    val events: Flow<HomeEvent> = _events.receiveAsFlow()

    val postsState: LiveData<PostsUiState> =
        combine(repository.observePosts(), isRefreshing, ::PostsUiState).asLiveData()

    val favorites: LiveData<List<Post>> =
        repository.observePosts()
            .map { posts -> posts.filter(Post::isFavorite) }
            .asLiveData()

    init {
        refresh()
    }

    fun refresh() {
        if (isRefreshing.value) return
        isRefreshing.value = true
        viewModelScope.launch {
            val succeeded = repository.refreshPosts()
            isRefreshing.value = false
            if (!succeeded) _events.send(HomeEvent.RefreshFailed)
        }
    }

    fun toggleFavorite(post: Post) {
        viewModelScope.launch { repository.setFavorite(post.id, !post.isFavorite) }
    }

    fun removeFavorite(postId: Int) {
        viewModelScope.launch {
            repository.setFavorite(postId, false)
            _events.send(HomeEvent.FavoriteRemoved(postId))
        }
    }

    fun undoRemoveFavorite(postId: Int) {
        viewModelScope.launch { repository.setFavorite(postId, true) }
    }

    fun logOut() = sessionStore.logOut()
}
