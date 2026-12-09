
package com.example.newsapp.data.repository

import android.database.sqlite.SQLiteException
import android.util.Log
import com.example.newsapp.data.api.NewsApi
import com.example.newsapp.data.local.ArticleDao
import com.example.newsapp.data.local.CachedPageEntity
import com.example.newsapp.data.mapper.toDomain
import com.example.newsapp.data.mapper.toEntity
import com.example.newsapp.domain.model.NewsPage
import com.example.newsapp.domain.repository.NewsRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Named

class NewsRepositoryImpl @Inject constructor(
    private val newsApi: NewsApi,
    @param:Named("news_api_key")
    private val apiKey: String,
    private val articleDao: ArticleDao
) : NewsRepository {

    override suspend fun getTopHeadlines(
        country: String,
        category: String,
        page: Int,
        pageSize: Int
    ): NewsPage {

        return loadPage(
            requestKey = headlinesKey(country, category),
            page = page,
            pageSize = pageSize
        ) {
            newsApi.getTopHeadlines(
                country = country,
                category = category,
                apiKey = apiKey,
                page = page,
                pageSize = pageSize
            ).toDomain()
        }
    }

    override suspend fun searchNews(
        query: String,
        page: Int,
        pageSize: Int
    ): NewsPage {

        return loadPage(
            requestKey = searchKey(query),
            page = page,
            pageSize = pageSize
        ) {
            newsApi.searchNews(
                query = query,
                page = page,
                pageSize = pageSize,
                apiKey = apiKey
            ).toDomain()
        }
    }

    private suspend fun loadPage(
        requestKey: String,
        page: Int,
        pageSize: Int,
        request: suspend () -> NewsPage
    ): NewsPage {

        val newsPage = try {
            request()
        } catch (e: IOException) {

            val cachedPage = articleDao.getCachedPage(
                requestKey = requestKey,
                page = page,
                pageSize = pageSize
            ) ?: throw e

            return NewsPage(
                articles = cachedPage.articles.map {
                    it.toDomain()
                },
                totalResults = cachedPage.totalResults
            )
        }

        val entities = newsPage.articles.map { it.toEntity() }

        try {
            articleDao.savePage(
                page = CachedPageEntity(
                    requestKey = requestKey,
                    page = page,
                    pageSize = pageSize,
                    totalResults = newsPage.totalResults
                ),
                articles = entities
            )
        } catch (e: SQLiteException) {
            Log.e(
                "NEWS_CACHE",
                "Failed to save news page to cache",
                e
            )
        }

        return newsPage
    }

    private fun headlinesKey(
        country: String,
        category: String
    ): String {
        return "headlines:$country:$category"
    }

    private fun searchKey(query: String): String {
        return "search:$query"
    }
}
