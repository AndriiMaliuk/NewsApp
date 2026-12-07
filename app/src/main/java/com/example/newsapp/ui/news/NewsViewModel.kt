package com.example.newsapp.ui.news

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.domain.model.Article
import com.example.newsapp.domain.model.NewsPage
import com.example.newsapp.domain.repository.NewsRepository
import com.example.newsapp.ui.NewsEffect
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.isActive

class NewsViewModel(
    private val repository: NewsRepository,
    initialCategory: String = "technology"
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        NewsUiState(category = initialCategory)
    )

    private var requestJob: Job? = null

    private var lastRequest:
            (suspend (Int) -> NewsPage)? = null

    val uiState: StateFlow<NewsUiState> =
        _uiState.asStateFlow()

    init {
        onIntent(NewsIntent.LoadNews)
    }

    fun onIntent(intent: NewsIntent) {
        when (intent) {
            NewsIntent.SearchNews -> searchNews()
            NewsIntent.LoadNews -> loadNews()
            NewsIntent.Retry -> retry()
            NewsIntent.LoadNextPage -> loadNextPage()
            is NewsIntent.QueryChanged -> queryChanged(intent.query)
            is NewsIntent.CategoryChanged -> categoryChanged(intent.category)
            is NewsIntent.ArticleClicked -> openArticle(intent.article)
        }
    }
    private val _effect = Channel<NewsEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private fun openArticle(article: Article) {
        viewModelScope.launch {
            _effect.send(
                NewsEffect.OpenArticle(article.url)
            )
        }
    }
    private fun executeRequest(
        request: suspend (Int) -> NewsPage,
        page: Int
    ) {
        lastRequest = request

        requestJob?.cancel()

        val isFirstPage = page == 1

        _uiState.update {
            if (isFirstPage) {
                it.copy(
                    articles = emptyList(),
                    currentPage = 0,
                    totalResults = 0,
                    isLoading = true,
                    isLoadingMore = false,
                    endReached = false,
                    error = null,
                    paginationError = null
                )
            } else {
                it.copy(
                    isLoadingMore = true,
                    paginationError = null
                )
            }
        }

        requestJob = viewModelScope.launch {
            try {
                val response = request(page)

                ensureActive()

                _uiState.update {
                    it.copy(
                        articles = (
                                if (isFirstPage) {
                                    response.articles
                                } else {
                                    it.articles + response.articles
                                }
                                ).distinctBy { article -> article.url },

                        currentPage = page,

                        totalResults = response.totalResults,

                        endReached =
                            response.articles.isEmpty() ||
                                    page * it.pageSize >= response.totalResults
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                ensureActive()

                Log.e("NEWS_API", "Request failed", e)

                _uiState.update {
                    if (isFirstPage) {
                        it.copy(
                            error = "Failed to load news"
                        )
                    } else {
                        it.copy(
                            paginationError = "Failed to load next page"
                        )
                    }
                }

            } finally {
                if (isActive) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isLoadingMore = false
                        )
                    }
                }
            }
        }
    }

    private fun categoryChanged(category: String) {
        if (_uiState.value.category == category) {
            return
        }

        _uiState.update {
            it.copy(
                category = category
            )
        }

        loadNews()

    }

    private fun queryChanged(query: String) {
        _uiState.update {
            it.copy(
                query = query
            )
        }
    }

    private fun retry() {
        val currentState = _uiState.value

        if (
            currentState.isLoading ||
            currentState.isLoadingMore
        ) {
            return
        }

        val page = if (currentState.paginationError != null) {
            currentState.currentPage + 1
        } else {
            1
        }

        lastRequest?.let { request ->
            executeRequest(
                request = request,
                page = page
            )
        }
    }

    private fun loadNews() {
        val currentState = _uiState.value

        executeRequest(
            request = { page ->
                repository.getTopHeadlines(
                    country = currentState.country,
                    category = currentState.category,
                    page = page,
                    pageSize = currentState.pageSize
                )
            },
            page = 1
        )
    }

    private fun searchNews() {
        val currentState = _uiState.value

        if (currentState.query.isBlank()) {
            return
        }

        executeRequest(
            request = { page ->
                repository.searchNews(
                    query = currentState.query,
                    page = page,
                    pageSize = currentState.pageSize
                )
            },
            page = 1
        )
    }

    private fun loadNextPage() {
        val currentState = _uiState.value

        if (
            currentState.isLoading ||
            currentState.isLoadingMore ||
            currentState.endReached ||
            currentState.currentPage == 0 ||
            currentState.paginationError != null
        ) {
            return
        }

        lastRequest?.let { request ->
            executeRequest(
                request = request,
                page = currentState.currentPage + 1
            )
        }
    }
}