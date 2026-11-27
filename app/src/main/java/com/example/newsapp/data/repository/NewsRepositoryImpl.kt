package com.example.newsapp.data.repository

import com.example.newsapp.data.api.NewsApi
import com.example.newsapp.data.mapper.toDomain
import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.repository.NewsRepository

class NewsRepositoryImpl(
    private val newsApi: NewsApi,
    private val apiKey: String
) : NewsRepository {

    override suspend fun getTopHeadlines(
        country: String,
        category: String
    ): List<Article> {
        return newsApi.getTopHeadlines(country, category, apiKey).articles.map {
            it.toDomain()
        }
    }

    override suspend fun searchNews(query: String): List<Article> {
        return newsApi.searchNews(query,apiKey).articles.map {
            it.toDomain()
        }
    }
}
