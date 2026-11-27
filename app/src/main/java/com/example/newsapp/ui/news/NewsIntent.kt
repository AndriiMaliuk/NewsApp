package com.example.newsapp.ui.news

sealed interface NewsIntent {
    data object LoadNews : NewsIntent
    data object SearchNews : NewsIntent
    data object Retry : NewsIntent
    data class QueryChanged(val query: String) : NewsIntent
    data class CategoryChanged(val category: String) : NewsIntent
}