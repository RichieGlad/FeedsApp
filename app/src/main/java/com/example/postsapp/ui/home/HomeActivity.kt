package com.example.postsapp.ui.home

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.postsapp.R
import com.example.postsapp.databinding.ActivityHomeBinding
import com.example.postsapp.ui.login.LoginActivity
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeActivity : AppCompatActivity() {

    private val viewModel: HomeViewModel by viewModels()
    private lateinit var binding: ActivityHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_logout) {
                logOut()
                true
            } else {
                false
            }
        }

        binding.pager.adapter = TabsAdapter(this)
        // Paging by swipe would compete with swipe-to-delete, so tabs are switched by tapping.
        binding.pager.isUserInputEnabled = false
        TabLayoutMediator(binding.tabs, binding.pager) { tab, position ->
            tab.setText(if (position == 0) R.string.tab_posts else R.string.tab_favorites)
        }.attach()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect(::showEvent)
            }
        }
    }

    private fun showEvent(event: HomeEvent) {
        when (event) {
            HomeEvent.RefreshFailed ->
                Snackbar.make(binding.root, R.string.refresh_failed, Snackbar.LENGTH_LONG)
                    .setAction(R.string.retry) { viewModel.refresh() }
                    .show()

            is HomeEvent.FavoriteRemoved ->
                Snackbar.make(binding.root, R.string.favorite_removed, Snackbar.LENGTH_LONG)
                    .setAction(R.string.undo) { viewModel.undoRemoveFavorite(event.postId) }
                    .show()
        }
    }

    private fun logOut() {
        viewModel.logOut()
        startActivity(Intent(this, LoginActivity::class.java))
        finish()
    }

    private class TabsAdapter(activity: HomeActivity) : FragmentStateAdapter(activity) {
        override fun getItemCount() = 2

        override fun createFragment(position: Int): Fragment =
            if (position == 0) PostsFragment() else FavoritesFragment()
    }
}
