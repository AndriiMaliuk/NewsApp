package com.example.newsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.newsapp.ui.theme.NewsAppTheme
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import android.util.Log
import com.example.newsapp.data.api.RetrofitClient
import kotlin.coroutines.cancellation.CancellationException

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
        }
        lifecycleScope.launch {
            try {
                val topHeadlines = RetrofitClient.api.getTopHeadlines(
                    country = "us",
                    category = "technology",
                    apiKey = "af3f29b44e38472899fbc979a2bfbed7"
                )
                Log.d("!!!",topHeadlines.totalResults.toString())
                topHeadlines.articles.forEach {
                    Log.d("!!!",it.title)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("NEWS_API", "Request failed", e)
            }
        }
    }
}