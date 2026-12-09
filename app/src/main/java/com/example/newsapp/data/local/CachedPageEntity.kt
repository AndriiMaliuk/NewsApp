package com.example.newsapp.data.local

import androidx.room.Entity

@Entity(
    tableName = "cached_pages",
    primaryKeys = ["requestKey", "page", "pageSize"]
)
data class CachedPageEntity(
    val requestKey: String,
    val page: Int,
    val pageSize: Int,
    val totalResults: Int
)