package com.example.newsapp.ui.news

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.newsapp.ui.news.components.EmptyContent
import com.example.newsapp.ui.news.components.ErrorContent
import com.example.newsapp.ui.news.components.LoadingContent
import com.example.newsapp.ui.news.components.NewsList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsScreen(
    uiState: NewsUiState,
    onIntent: (NewsIntent) -> Unit,
    title: String? = null,
    overlayControls: Boolean = false,
    controls: @Composable () -> Unit
) {
    val backgroundColor = MaterialTheme.colorScheme.background
    val density = LocalDensity.current
    var controlsHeightPx by remember(density) {
        mutableIntStateOf(with(density) { 64.dp.roundToPx() })
    }
    val listTopPadding = if (overlayControls) {
        with(density) { controlsHeightPx.toDp() } + 16.dp
    } else {
        16.dp
    }

    Scaffold(
        topBar = {
            if (title != null) {
                CenterAlignedTopAppBar(
                    title = { Text(title) }
                )
            }

        }
    ) { innerPadding ->
        Box(
            modifier = Modifier.fillMaxSize()
                .padding(innerPadding)
                .padding(top = if (overlayControls) 12.dp else 0.dp)
                .clipToBounds()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        drawContent()
                        if (overlayControls) {
                            // Fade the list edge behind the rounded search field.
                            val fadeHeight = 24.dp.toPx()
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        backgroundColor,
                                        backgroundColor.copy(alpha = 0f)
                                    ),
                                    endY = fadeHeight
                                ),
                                size = Size(size.width, fadeHeight)
                            )
                        }
                    }
            ) {
                if (!overlayControls) {
                    Box(modifier = Modifier.padding(vertical = 8.dp)) {
                        controls()
                    }
                }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clipToBounds(),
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
                            contentPadding = PaddingValues(
                                start = 16.dp,
                                top = listTopPadding,
                                end = 16.dp,
                                bottom = 16.dp
                            ),
                        )
                    }
                }
            }
            }
            if (overlayControls) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .onSizeChanged { controlsHeightPx = it.height }
                        .padding(bottom = 8.dp)
                ) {
                    controls()
                }
            }
        }

    }
}
