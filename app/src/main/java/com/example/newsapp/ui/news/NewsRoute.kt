package com.example.newsapp.ui.news

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import com.example.newsapp.ui.NewsEffect

@Composable
fun NewsRoute(viewModel: NewsViewModel) {
    val state by viewModel.uiState
        .collectAsStateWithLifecycle()

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel, context, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(
            Lifecycle.State.STARTED
        ) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    is NewsEffect.OpenArticle -> {
                        val uri = Uri.parse(effect.url)

                        if (uri.scheme in listOf("http", "https")
                            && !uri.host.isNullOrBlank()
                        ) {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                uri
                            )

                            try {
                                context.startActivity(intent)
                            } catch (e: ActivityNotFoundException) {
                                Log.e("NEWS", "Cannot open article", e)
                            }
                        }
                    }
                }
            }
        }
    }

    NewsScreen(
        uiState = state,
        onIntent = viewModel::onIntent
    )
}