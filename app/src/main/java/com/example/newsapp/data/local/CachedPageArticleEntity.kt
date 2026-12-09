package com.example.newsapp.data.local

import androidx.room.Entity

@Entity(
    tableName = "cached_page_articles",
    primaryKeys = [
        "requestKey",
        "page",
        "pageSize",
        "position"
    ]
)
data class CachedPageArticleEntity(
    val requestKey: String,
    val page: Int,
    val pageSize: Int,
    val position: Int,
    val articleUrl: String
)