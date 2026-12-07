package com.example.newsapp.ui.news

import com.example.newsapp.domain.model.Article

sealed interface NewsIntent {
    data object LoadNews : NewsIntent
    data object SearchNews : NewsIntent
    data object Retry : NewsIntent
    data class QueryChanged(val query: String) : NewsIntent
    data class CategoryChanged(val category: String) : NewsIntent
    data class ArticleClicked(val article: Article) : NewsIntent
    data object LoadNextPage : NewsIntent
}