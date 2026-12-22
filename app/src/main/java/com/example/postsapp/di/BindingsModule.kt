package com.example.postsapp.di

import com.example.postsapp.data.PostsRepository
import com.example.postsapp.data.PostsRepositoryImpl
import com.example.postsapp.data.session.SessionStore
import com.example.postsapp.data.session.SharedPreferencesSessionStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface BindingsModule {

    @Binds
    @Singleton
    fun bindPostsRepository(impl: PostsRepositoryImpl): PostsRepository

    @Binds
    @Singleton
    fun bindSessionStore(impl: SharedPreferencesSessionStore): SessionStore
}
