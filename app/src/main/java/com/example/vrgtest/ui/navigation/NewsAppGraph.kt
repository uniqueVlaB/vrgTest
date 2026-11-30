package com.example.vrgtest.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.vrgtest.ui.screens.CategoryDestination
import com.example.vrgtest.ui.screens.CategoryScreen
import com.example.vrgtest.ui.screens.HomeDestination
import com.example.vrgtest.ui.screens.HomeScreen
import com.example.vrgtest.ui.screens.NewsDetailsDestination
import com.example.vrgtest.ui.screens.NewsDetailsScreen
import com.example.vrgtest.ui.screens.NewsViewModel
import com.example.vrgtest.ui.screens.shared.NewsBottomNavigationBar

@Composable
fun NewsNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val newsViewModel: NewsViewModel =
        viewModel(factory = NewsViewModel.Factory)
    val newsUiState by newsViewModel.uiState.collectAsStateWithLifecycle()

    val onNavigateToDestination: (NavigationDestination) -> Unit = { destination ->
        if(destination == HomeDestination){
            newsViewModel.getNews()
        }

        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = HomeDestination.route,
        modifier = modifier
    ) {
        composable(route = HomeDestination.route) {
            HomeScreen(
                uiState = newsUiState,
                onQueryChange = { newsViewModel.updateQuery(it) },
                onSearch = { newsViewModel.searchNews() },
                onResetQuery = { newsViewModel.resetQuery() },
                bottomBar = {
                    NewsBottomNavigationBar(
                        currentRoute = currentRoute,
                        onNavigateToDestination = onNavigateToDestination
                    )
                },
                onNewsClick = { newsItem ->
                    newsViewModel.selectNewsItem(newsItem)
                    navController.navigate(NewsDetailsDestination.route)
                }
            )
        }
        composable(route = CategoryDestination.route) {
            CategoryScreen(
                uiState = newsUiState,
                bottomBar = {
                    NewsBottomNavigationBar(
                        currentRoute = currentRoute,
                        onNavigateToDestination = onNavigateToDestination
                    )
                },
                onNewsClick = { newsItem ->
                    newsViewModel.selectNewsItem(newsItem)
                    navController.navigate(NewsDetailsDestination.route)
                },
                onCategoryClick = {
                    newsViewModel.selectCategory(it)
                    newsViewModel.getNewsByCategory()
                }
            )
        }
        composable(route = NewsDetailsDestination.route) {
            NewsDetailsScreen(
                newsItem = newsUiState.selectedNewsItem,
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}