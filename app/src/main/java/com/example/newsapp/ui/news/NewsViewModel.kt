package com.example.newsapp.ui.news

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.domain.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class NewsViewModel(
    private val repository: NewsRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(NewsUiState())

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
        }
    }

    private fun categoryChanged(category: String) {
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
    }

    private fun loadNews() {
        viewModelScope.launch {
            val currentState = _uiState.value

            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }
            try {
                val response = repository.getTopHeadlines(
                    currentState.country, currentState.category)
                _uiState.update {
                    it.copy(
                        articles = response
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NEWS_API", "Request failed", e)
                _uiState.update {
                    it.copy(
                        error = "Failed to load news"
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                    )
                }
            }
        }
    }

    private fun searchNews() {
        viewModelScope.launch {
            val currentState = _uiState.value

            if (currentState.query.isBlank()) {
                return@launch
            }

            _uiState.update {
                it.copy(
                    isLoading = true,
                    error = null
                )
            }
            try {
                val response = repository.searchNews(currentState.query)
                _uiState.update {
                    it.copy(
                        articles = response
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NEWS_API", "Request failed", e)
                _uiState.update {
                    it.copy(
                        error = "Failed to load news"
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                    )
                }
            }
        }
    }
}