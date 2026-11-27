package com.example.newsapp.data.api

import com.example.newsapp.data.dto.NewsResponseDto
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface NewsApi {

    @GET("v2/top-headlines")
    suspend fun getTopHeadlines(
        @Query("country") country: String,
        @Query("category") category: String,
        @Header("X-Api-Key") apiKey: String
    ): NewsResponseDto

    @GET("v2/everything")
    suspend fun searchNews(
        @Query("q") query: String,
        @Header("X-Api-Key") apiKey: String
    ): NewsResponseDto
}