package com.example.postsapp.ui.home

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.postsapp.R
import com.example.postsapp.databinding.FragmentPostsBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PostsFragment : Fragment(R.layout.fragment_posts) {

    private val viewModel: HomeViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val binding = FragmentPostsBinding.bind(view)
        val adapter = PostsAdapter(onClick = viewModel::toggleFavorite)

        binding.postsList.adapter = adapter
        binding.swipeRefresh.setOnRefreshListener { viewModel.refresh() }

        viewModel.postsState.observe(viewLifecycleOwner) { state ->
            adapter.submitList(state.posts)
            binding.swipeRefresh.isRefreshing = state.isRefreshing
            binding.emptyText.isVisible = state.posts.isEmpty() && !state.isRefreshing
        }
    }
}
