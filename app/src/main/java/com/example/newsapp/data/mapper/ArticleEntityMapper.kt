package com.example.newsapp.data.mapper

import com.example.newsapp.data.local.ArticleEntity
import com.example.newsapp.domain.model.Article

fun Article.toEntity(): ArticleEntity {
    return ArticleEntity(
        url = url,
        title = title,
        author = author,
        description = description,
        imageUrl = imageUrl,
        publishedAt = publishedAt,
        sourceName = sourceName
    )
}

fun ArticleEntity.toDomain(): Article {
    return Article(
        url = url,
        title = title,
        author = author,
        description = description,
        imageUrl = imageUrl.orEmpty(),
        publishedAt = publishedAt,
        sourceName = sourceName
    )
}