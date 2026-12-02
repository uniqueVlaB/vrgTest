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
import com.example.vrgtest.ui.screens.CategoryScreenViewModel
import com.example.vrgtest.ui.screens.HomeDestination
import com.example.vrgtest.ui.screens.HomeScreen
import com.example.vrgtest.ui.screens.MainScreenViewModel
import com.example.vrgtest.ui.screens.NewsDetailsDestination
import com.example.vrgtest.ui.screens.NewsDetailsScreen
import com.example.vrgtest.ui.screens.shared.NewsBottomNavigationBar

@Composable
fun NewsNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val mainViewModel: MainScreenViewModel =
        viewModel(factory = MainScreenViewModel.Factory)
    val mainUiState by mainViewModel.uiState.collectAsStateWithLifecycle()
    val mainPaginationValues by mainViewModel.paginationValuesState.collectAsStateWithLifecycle()

    val categoryViewModel: CategoryScreenViewModel =
        viewModel(factory = CategoryScreenViewModel.Factory)
    val categoryUiState by categoryViewModel.uiState.collectAsStateWithLifecycle()
    val categoryPaginationValues by categoryViewModel.paginationValuesState.collectAsStateWithLifecycle()

    val onNavigateToDestination: (NavigationDestination) -> Unit = { destination ->
        when(destination){
            HomeDestination -> {
                mainViewModel.getNews(resetPage = true)
            }
            CategoryDestination -> {
                categoryViewModel.getNewsByCategory(resetPage = true)
            }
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
                uiState = mainUiState,
                paginationValues = mainPaginationValues,
                onPageChange = { mainViewModel.switchPage(it) },
                onQueryChange = { mainViewModel.updateQuery(it) },
                onSearch = {
                    mainViewModel.searchNews(resetPage = true)
                },
                onResetQuery = { mainViewModel.resetQuery() },
                bottomBar = {
                    NewsBottomNavigationBar(
                        currentRoute = currentRoute,
                        onNavigateToDestination = onNavigateToDestination
                    )
                },
                onNewsClick = { newsItem ->
                    mainViewModel.selectNewsItem(newsItem)
                    categoryViewModel.selectNewsItem(null)

                    navController.navigate(NewsDetailsDestination.route)
                },
                onItemsPerPageSelected = {mainViewModel.changeItemsPerPage(it)}
            )
        }
        composable(route = CategoryDestination.route) {
            CategoryScreen(
                uiState = categoryUiState,
                paginationValues = categoryPaginationValues,
                bottomBar = {
                    NewsBottomNavigationBar(
                        currentRoute = currentRoute,
                        onNavigateToDestination = onNavigateToDestination
                    )
                },
                onNewsClick = { newsItem ->
                    categoryViewModel.selectNewsItem(newsItem)
                    mainViewModel.selectNewsItem(null)

                    navController.navigate(NewsDetailsDestination.route)
                },
                onCategoryClick = { category ->
                    categoryViewModel.selectCategory(category)
                    categoryViewModel.getNewsByCategory(resetPage = true)
                },
                onPageChange = { categoryViewModel.switchPage(it) },
                onItemsPerPageSelected = {
                    categoryViewModel.changeItemsPerPage(it)
                }
            )
        }
        composable(route = NewsDetailsDestination.route) {
            val selectedNewsItem = mainUiState.selectedNewsItem ?: categoryUiState.selectedNewsItem
            NewsDetailsScreen(
                newsItem = selectedNewsItem,
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}
