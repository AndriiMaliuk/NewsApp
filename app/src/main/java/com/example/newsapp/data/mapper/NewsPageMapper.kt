package com.example.newsapp.data.mapper

import com.example.newsapp.data.dto.NewsResponseDto
import com.example.newsapp.domain.model.NewsPage

fun NewsResponseDto.toDomain(): NewsPage {
    return NewsPage(
        articles = articles.map { it.toDomain() },
        totalResults = totalResults
    )
}