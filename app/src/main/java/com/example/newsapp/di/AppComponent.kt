package com.example.newsapp.di

import com.example.newsapp.domain.repository.NewsRepository
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(
    modules = [
        NetworkModule::class,
        RepositoryModule::class
    ]
)
interface AppComponent {

    fun newsRepository(): NewsRepository
}