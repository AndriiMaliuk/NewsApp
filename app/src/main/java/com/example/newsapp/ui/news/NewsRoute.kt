package com.example.newsapp.ui.news

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.newsapp.ui.NewsEffect
import com.example.newsapp.ui.home.HomeScreen
import com.example.newsapp.ui.categories.CategoriesScreen
import com.example.newsapp.ui.navigation.Screen

@Composable
fun NewsRoute(
    viewModel: NewsViewModel,
    screen: Screen
) {
    val uiState by viewModel.uiState
        .collectAsStateWithLifecycle()

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel, lifecycleOwner, context) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(
            Lifecycle.State.STARTED
        ) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    is NewsEffect.OpenArticle -> {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(effect.url)
                        )

                        context.startActivity(intent)
                    }
                }
            }
        }
    }

    when (screen) {
        Screen.Home -> HomeScreen(
            uiState = uiState,
            onIntent = viewModel::onIntent
        )

        Screen.Categories -> CategoriesScreen(
            uiState = uiState,
            onIntent = viewModel::onIntent
        )
    }
}