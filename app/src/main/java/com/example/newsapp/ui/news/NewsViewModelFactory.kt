package com.example.newsapp.ui.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.newsapp.domain.repository.NewsRepository

class NewsViewModelFactory(
    private val repository: NewsRepository,
    private val initialCategory: String = "technology"
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        return NewsViewModel(
            repository = repository,
            initialCategory = initialCategory
        ) as T

    }
}