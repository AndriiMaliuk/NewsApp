package com.example.newsapp.ui.news

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.domain.model.Article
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
    private val repository: NewsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(NewsUiState())

    private var requestJob: Job? = null

    private var lastRequest:
            (suspend () -> List<Article>)? = null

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
            is NewsIntent.QueryChanged -> queryChanged(intent.query)
            is NewsIntent.CategoryChanged -> categoryChanged(intent.category)
            is NewsIntent.ArticleClicked -> openArticle(intent.article)
        }
    }
    private val _effect = Channel<NewsEffect>()
    val effect = _effect.receiveAsFlow()

    private fun openArticle(article: Article) {
        viewModelScope.launch {
            _effect.send(
                NewsEffect.OpenArticle(article.url)
            )
        }
    }
    private fun executeRequest(
        request: suspend () -> List<Article>
    ) {
        lastRequest = request

        requestJob?.cancel()

        requestJob = viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }

            try {
                val response = request()

                ensureActive()

                _uiState.update {
                    it.copy(articles = response)
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                ensureActive()

                Log.e("NEWS_API", "Request failed", e)

                _uiState.update {
                    it.copy(error = "Failed to load news")
                }

            } finally {
                if (isActive) {
                    _uiState.update {
                        it.copy(isLoading = false)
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
        lastRequest?.let { request ->
            executeRequest(request)
        }
    }

    private fun loadNews() {
        val currentState = _uiState.value

        executeRequest {
            repository.getTopHeadlines(
                currentState.country, currentState.category)
        }
    }

    private fun searchNews() {
        val currentState = _uiState.value

        if (currentState.query.isBlank()) {
            return
        }

        executeRequest {
            repository.searchNews(
                currentState.query
            )
        }
    }
}