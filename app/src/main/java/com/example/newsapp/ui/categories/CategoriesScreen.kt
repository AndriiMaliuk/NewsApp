package com.example.newsapp.ui.categories

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.newsapp.ui.news.NewsIntent
import com.example.newsapp.ui.news.NewsScreen
import com.example.newsapp.ui.news.NewsUiState
import com.example.newsapp.ui.news.components.CategorySelector

@Composable
fun CategoriesScreen(
    uiState: NewsUiState,
    onIntent: (NewsIntent) -> Unit
) {
    NewsScreen(
        uiState = uiState,
        onIntent = onIntent,
        title = "Categories",
        controls = {
            CategorySelector(
                selectedCategory = uiState.category,
                onCategoryChanged = {
                    onIntent(NewsIntent.CategoryChanged(it))
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    )
}