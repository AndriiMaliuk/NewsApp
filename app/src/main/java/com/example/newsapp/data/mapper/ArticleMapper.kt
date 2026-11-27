package com.example.newsapp.data.mapper

import com.example.newsapp.data.dto.ArticleDto
import com.example.newsapp.domain.model.Article

fun ArticleDto.toDomain(): Article {
    return Article(
        title = title,
        author = author?: "Unknown author",
        description = description?: "",
        url = url,
        imageUrl = urlToImage,
        publishedAt = publishedAt,
        sourceName = source.name
    )
}