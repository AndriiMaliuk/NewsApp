package com.example.newsapp.ui.news

import com.example.newsapp.domain.model.Article

data class NewsUiState(
    val articles: List<Article>	= emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val query: String = "",
    val category: String = "technology",
    val country: String	= "us"
)
