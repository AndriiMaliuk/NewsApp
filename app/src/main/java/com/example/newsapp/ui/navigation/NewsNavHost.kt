package com.example.newsapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.newsapp.domain.repository.NewsRepository
import com.example.newsapp.ui.news.NewsViewModel
import com.example.newsapp.ui.news.NewsViewModelFactory
import com.example.newsapp.ui.news.NewsRoute

@Composable
fun NewsNavHost(
    navController: NavHostController,
    repository: NewsRepository,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        composable(Screen.Home.route) { backStackEntry ->

            val newsViewModel: NewsViewModel = viewModel(
                viewModelStoreOwner = backStackEntry,
                factory = NewsViewModelFactory(
                    repository = repository,
                    initialCategory = "general"
                )
            )

            NewsRoute(
                viewModel = newsViewModel,
                screen = Screen.Home
            )
        }

        composable(Screen.Categories.route) { backStackEntry ->

            val newsViewModel: NewsViewModel = viewModel(
                viewModelStoreOwner = backStackEntry,
                factory = NewsViewModelFactory(
                    repository = repository,
                    initialCategory = "technology"
                )
            )

            NewsRoute(
                viewModel = newsViewModel,
                screen = Screen.Categories
            )
        }
    }
}