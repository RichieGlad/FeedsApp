package com.example.postsapp.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.postsapp.R
import com.example.postsapp.data.Post
import com.example.postsapp.databinding.ItemPostBinding

/** Used by both tabs. Pass a null [onClick] for rows that should not react to taps. */
class PostsAdapter(
    private val onClick: ((Post) -> Unit)?,
) : ListAdapter<Post, PostsAdapter.PostViewHolder>(PostDiff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PostViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return PostViewHolder(ItemPostBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: PostViewHolder, position: Int) {
        val post = getItem(position)
        holder.bind(post)
        if (onClick != null) {
            holder.itemView.setOnClickListener { onClick.invoke(post) }
        }
    }

    class PostViewHolder(
        private val binding: ItemPostBinding,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(post: Post) {
            binding.title.text = post.title
            binding.body.text = post.body
            binding.favoriteIcon.setImageResource(
                if (post.isFavorite) R.drawable.ic_favorite else R.drawable.ic_favorite_border
            )
            binding.favoriteIcon.contentDescription = binding.root.context.getString(
                if (post.isFavorite) R.string.is_favorite else R.string.is_not_favorite
            )
        }
    }

    private object PostDiff : DiffUtil.ItemCallback<Post>() {
        override fun areItemsTheSame(oldItem: Post, newItem: Post) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Post, newItem: Post) = oldItem == newItem
    }
}
