package com.example.newsapp.data.repository

import com.example.newsapp.data.api.NewsApi
import com.example.newsapp.data.mapper.toDomain
import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.model.NewsPage
import com.example.newsapp.domain.repository.NewsRepository
import javax.inject.Inject
import javax.inject.Named

class NewsRepositoryImpl @Inject constructor(
    private val newsApi: NewsApi,
    @param:Named("news_api_key")
    private val apiKey: String
) : NewsRepository {

    override suspend fun getTopHeadlines(
        country: String,
        category: String,
        page: Int,
        pageSize: Int
    ): NewsPage {

        val response = newsApi.getTopHeadlines(
            country = country,
            category = category,
            apiKey = apiKey,
            page = page,
            pageSize = pageSize
        )

        return response.toDomain()
    }

    override suspend fun searchNews(
        query: String,
        page: Int,
        pageSize: Int
    ): NewsPage {
        val response = newsApi.searchNews(
            query = query,
            page = page,
            pageSize = pageSize,
            apiKey = apiKey
        )

        return response.toDomain()
    }
}
