package com.example.newsapp.ui.news

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.newsapp.ui.news.components.CategorySelector
import com.example.newsapp.ui.news.components.EmptyContent
import com.example.newsapp.ui.news.components.ErrorContent
import com.example.newsapp.ui.news.components.LoadingContent
import com.example.newsapp.ui.news.components.NewsCard
import com.example.newsapp.ui.news.components.NewsList
import com.example.newsapp.ui.news.components.NewsSearchBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(
    uiState: NewsUiState,
    onIntent: (NewsIntent) -> Unit,
    title: String,
    controls: @Composable () -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(title) }
            )

        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize()
                .padding(innerPadding)
        ) {
            controls()
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when {
                    uiState.isLoading -> {
                        LoadingContent()
                    }

                    uiState.error != null -> {
                        ErrorContent(
                            message = uiState.error,
                            onRetry = {
                                onIntent(NewsIntent.Retry)
                            }
                        )
                    }

                    uiState.articles.isEmpty() -> {
                        EmptyContent()
                    }

                    else -> {
                        NewsList(
                            articles = uiState.articles,
                            currentPage = uiState.currentPage,

                            canLoadMore =
                                !uiState.isLoading &&
                                        !uiState.isLoadingMore &&
                                        !uiState.endReached &&
                                        uiState.currentPage > 0 &&
                                        uiState.paginationError == null,

                            isLoadingMore = uiState.isLoadingMore,
                            paginationError = uiState.paginationError,

                            onArticleClick = { article ->
                                onIntent(NewsIntent.ArticleClicked(article))
                            },

                            onLoadNextPage = {
                                onIntent(NewsIntent.LoadNextPage)
                            },

                            onRetry = {
                                onIntent(NewsIntent.Retry)
                            },
                        )
                    }
                }
            }
        }

    }
}
