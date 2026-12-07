package com.example.newsapp.fake

import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.model.NewsPage
import com.example.newsapp.domain.repository.NewsRepository
import kotlinx.coroutines.delay
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class FakeNewsRepository : NewsRepository {
    var articles = emptyList<Article>()
    var shouldThrowError = false
    var delayMillis = 0L

    var totalResults: Int? = null

    var lastPage: Int? = null
        private set

    var lastPageSize: Int? = null
        private set
    var lastQuery: String? = null
        private set
    var lastCountry: String? = null
        private set
    var lastCategory: String? = null
        private set
    var searchCallCount = 0
        private set
    var headlinesCallCount = 0
        private set
    var cancelledCallCount = 0
        private set


    private suspend fun executeRequest(): NewsPage {
        try {
            delay(delayMillis)
            throwIfNeeded()
            return NewsPage(
                articles = articles,
                totalResults = totalResults ?: articles.size
            )
        } catch (e: CancellationException) {
            cancelledCallCount++
            throw e
        }
    }

    private fun throwIfNeeded() {
        if(shouldThrowError) {
            throw IOException("Network error")
        }
    }

    override suspend fun getTopHeadlines(
        country: String,
        category: String,
        page: Int,
        pageSize: Int
    ): NewsPage {
        lastPage = page
        lastPageSize = pageSize
        lastCountry = country
        lastCategory = category
        headlinesCallCount++
        return executeRequest()
    }

    override suspend fun searchNews(
        query: String,
        page: Int,
        pageSize: Int
    ): NewsPage {
        lastPage = page
        lastPageSize = pageSize
        lastQuery = query
        searchCallCount++
        return executeRequest()
    }
}