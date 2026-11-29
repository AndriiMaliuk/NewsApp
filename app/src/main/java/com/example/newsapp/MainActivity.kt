package com.example.newsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.newsapp.data.api.RetrofitClient
import com.example.newsapp.data.repository.NewsRepositoryImpl
import com.example.newsapp.ui.news.NewsViewModel
import com.example.newsapp.ui.news.NewsViewModelFactory
import com.example.newsapp.ui.news.NewsRoute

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
            NewsRoute(newsViewModel)
        }
    }
}
