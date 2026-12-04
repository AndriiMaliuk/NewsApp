package com.example.newsapp.fake

import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.repository.NewsRepository
import kotlinx.coroutines.delay
import java.io.IOException
import kotlin.time.Duration.Companion.milliseconds

class FakeNewsRepository : NewsRepository {
    var articles = emptyList<Article>()
    var shouldThrowError = false
    var delayMillis = 0L

    override suspend fun getTopHeadlines(
        country: String,
        category: String
    ): List<Article> {
        return executeRequest()
    }

    override suspend fun searchNews(query: String): List<Article> {
        return executeRequest()
    }

    private suspend fun executeRequest(): List<Article> {
        delay(delayMillis)
        throwIfNeeded()
        return articles
    }

    private fun throwIfNeeded() {
        if(shouldThrowError) {
            throw IOException("Network error")
        }
    }
}