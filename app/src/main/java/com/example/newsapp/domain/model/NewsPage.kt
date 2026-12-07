package com.example.newsapp.domain.model

data class NewsPage(
    val articles: List<Article>,
    val totalResults: Int
)