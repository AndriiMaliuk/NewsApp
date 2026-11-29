package com.example.newsapp.ui.news.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.newsapp.domain.model.NewsCategory

@Composable
fun CategorySelector(
    selectedCategory: String,
    onCategoryChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            items = NewsCategory.entries
        ) { category ->
            FilterChip(
                selected = category.apiValue == selectedCategory,
                onClick = { onCategoryChanged(category.apiValue) },
                label = { Text(category.displayName) }
            )
        }
    }
}