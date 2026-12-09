package com.example.newsapp.data.local

data class CachedPage(
    val articles: List<ArticleEntity>,
    val totalResults: Int
)