package com.example.newsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.newsapp.data.api.RetrofitClient
import com.example.newsapp.data.repository.NewsRepositoryImpl
import com.example.newsapp.ui.news.NewsViewModel
import com.example.newsapp.ui.news.NewsViewModelFactory
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator

class MainActivity : ComponentActivity() {

    private val repository by lazy {
        NewsRepositoryImpl(
            apiKey = "af3f29b44e38472899fbc979a2bfbed7",
            newsApi = RetrofitClient.api
        )
    }

    private val newsViewModel: NewsViewModel by viewModels {
        NewsViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val state by newsViewModel.uiState
                .collectAsStateWithLifecycle()

            when {
                state.isLoading -> {
                    CircularProgressIndicator()
                }

                state.error != null -> {
                    Text(text = state.error ?: "Unknown error")
                }

                state.articles.isEmpty() -> {
                    Text("No articles found")
                }

                else -> {
                    LazyColumn {
                        items(state.articles) { article ->
                            Text(text = article.title)
                        }
                    }
                }
            }
        }
    }
}