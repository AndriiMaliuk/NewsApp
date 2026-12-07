package com.example.newsapp.domain.repository

import com.example.newsapp.domain.model.NewsPage

interface NewsRepository {

    suspend fun getTopHeadlines(
        country: String,
        category: String,
        page: Int = 1,
        pageSize: Int = 20
    ): NewsPage

    suspend fun searchNews(
        query: String,
        page: Int = 1,
        pageSize: Int = 20
    ): NewsPage
}