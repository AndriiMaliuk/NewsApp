package com.example.newsapp.ui.home

import androidx.compose.runtime.Composable
import com.example.newsapp.ui.news.NewsIntent
import com.example.newsapp.ui.news.NewsScreen
import com.example.newsapp.ui.news.NewsUiState
import com.example.newsapp.ui.news.components.NewsSearchBar

@Composable
fun HomeScreen(
    uiState: NewsUiState,
    onIntent: (NewsIntent) -> Unit
) {
    NewsScreen(
        uiState = uiState,
        onIntent = onIntent,
        overlayControls = true,
        controls = {
            NewsSearchBar(
                query = uiState.query,
                onQueryChanged = {
                    onIntent(NewsIntent.QueryChanged(it))
                },
                onSearch = {
                    onIntent(NewsIntent.SearchNews)
                }
            )
        }
    )
}
