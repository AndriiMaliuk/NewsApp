package com.example.newsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.newsapp.ui.navigation.BottomNavigationBar
import com.example.newsapp.ui.navigation.NewsNavHost
import androidx.compose.foundation.layout.consumeWindowInsets
import com.example.newsapp.ui.theme.NewsAppTheme

class MainActivity : ComponentActivity() {

    private val repository by lazy {
        (application as NewsApplication)
            .appComponent
            .newsRepository()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val navController = rememberNavController()
            NewsAppTheme {
                Scaffold(
                    bottomBar = {
                        BottomNavigationBar(navController)
                    }
                ) { innerPadding ->

                    NewsNavHost(
                        navController = navController,
                        repository = repository,
                        modifier = Modifier
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    )
                }
            }
        }
    }
}
