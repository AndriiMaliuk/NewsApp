package com.example.newsapp.ui.news.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.newsapp.domain.model.Article
import kotlinx.coroutines.flow.first

@Composable
fun NewsList(
    articles: List<Article>,
    onArticleClick: (Article) -> Unit,
    currentPage: Int,
    canLoadMore: Boolean,
    isLoadingMore: Boolean,
    paginationError: String?,
    onLoadNextPage: () -> Unit,
    onRetry: () -> Unit
) {
    val listState = rememberLazyListState()
    val loadNextPage by rememberUpdatedState(onLoadNextPage)

    LaunchedEffect(listState, currentPage, canLoadMore, articles.size) {
        if (!canLoadMore) {
            return@LaunchedEffect
        }

        snapshotFlow {
            val layoutInfo = listState.layoutInfo

            val lastVisibleIndex = layoutInfo
                .visibleItemsInfo
                .lastOrNull()
                ?.index ?: -1

            lastVisibleIndex >= 0 &&
                    layoutInfo.totalItemsCount == articles.size &&
                    lastVisibleIndex >= articles.size - 1 - 3
        }.first { it }

        loadNextPage()
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        state = listState
    ) {
        items(
            items = articles,
            key = { article -> article.url }
        ) { article ->
            NewsCard(
                article = article,
                onClick = { onArticleClick(article) }
            )
        }
        if (isLoadingMore) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        if (paginationError != null) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(paginationError)

                    Button(onClick = onRetry) {
                        Text("Retry")
                    }
                }
            }
        }
    }
}