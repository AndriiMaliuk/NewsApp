package com.example.newsapp.ui.news.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import com.example.newsapp.R

@Composable
fun EmptyContent(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.news_empty),
        modifier = modifier
    )
}