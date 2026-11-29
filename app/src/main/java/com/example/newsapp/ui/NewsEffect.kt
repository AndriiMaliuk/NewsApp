package com.example.newsapp.ui

sealed interface NewsEffect {
    data class OpenArticle(
        val url: String
    ) : NewsEffect
}