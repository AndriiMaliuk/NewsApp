package com.example.newsapp.fake

import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.repository.NewsRepository
import kotlinx.coroutines.delay
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

class FakeNewsRepository : NewsRepository {
    var articles = emptyList<Article>()
    var shouldThrowError = false
    var delayMillis = 0L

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


    override suspend fun getTopHeadlines(
        country: String,
        category: String
    ): List<Article> {
        lastCountry = country
        lastCategory = category
        headlinesCallCount++
        return executeRequest()
    }

    override suspend fun searchNews(query: String): List<Article> {
        lastQuery = query
        searchCallCount++
        return executeRequest()
    }

    private suspend fun executeRequest(): List<Article> {
        try {
            delay(delayMillis)
            throwIfNeeded()
            return articles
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
}