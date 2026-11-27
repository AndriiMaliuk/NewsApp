package com.example.newsapp.domain.repository

import com.example.newsapp.domain.model.Article

interface NewsRepository {
    suspend fun getTopHeadlines(
        country: String,
        category: String,
    ): List<Article>

    suspend fun searchNews(
        query: String
    ): List<Article>
}
