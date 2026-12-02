package com.example.vrgtest.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
        when (destination) {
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

    BoxWithConstraints(modifier = modifier) {
        val isLargeScreen = maxWidth >= 840.dp
        val selectedNewsItem = mainUiState.selectedNewsItem ?: categoryUiState.selectedNewsItem
        val showTwoPane = isLargeScreen && selectedNewsItem != null

        val listColumns = when {
            showTwoPane -> 1
            isLargeScreen -> 2
            else -> null
        }

        val isTopLevelDestination = currentRoute == HomeDestination.route || currentRoute == CategoryDestination.route

        NavigationSuiteScaffold(
            navigationSuiteItems = {
                if (isTopLevelDestination || isLargeScreen) {
                    item(
                        icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        selected = currentRoute == HomeDestination.route,
                        onClick = {
                            mainViewModel.selectNewsItem(null)
                            categoryViewModel.selectNewsItem(null)
                            onNavigateToDestination(HomeDestination)
                        }
                    )
                    item(
                        icon = { Icon(Icons.Filled.Category, contentDescription = "Category") },
                        label = { Text("Category") },
                        selected = currentRoute == CategoryDestination.route,
                        onClick = {
                            mainViewModel.selectNewsItem(null)
                            categoryViewModel.selectNewsItem(null)
                            onNavigateToDestination(CategoryDestination)
                        }
                    )
                }
            }
        ) {
            if (showTwoPane) {
                Row(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(0.45f)) {
                        NavHost(
                            navController = navController,
                            startDestination = HomeDestination.route
                        ) {
                            composable(route = HomeDestination.route) {
                                HomeScreen(
                                    uiState = mainUiState,
                                    paginationValues = mainPaginationValues,
                                    columnsCount = listColumns,
                                    onPageChange = { mainViewModel.switchPage(it) },
                                    onQueryChange = { mainViewModel.updateQuery(it) },
                                    onSearch = {
                                        mainViewModel.searchNews(resetPage = true)
                                    },
                                    onResetQuery = { mainViewModel.resetQuery() },
                                    onNewsClick = { newsItem ->
                                        mainViewModel.selectNewsItem(newsItem)
                                        categoryViewModel.selectNewsItem(null)
                                    },
                                    onItemsPerPageSelected = { mainViewModel.changeItemsPerPage(it) }
                                )
                            }
                            composable(route = CategoryDestination.route) {
                                CategoryScreen(
                                    uiState = categoryUiState,
                                    paginationValues = categoryPaginationValues,
                                    columnsCount = listColumns,
                                    onNewsClick = { newsItem ->
                                        categoryViewModel.selectNewsItem(newsItem)
                                        mainViewModel.selectNewsItem(null)
                                    },
                                    onCategoryClick = { category ->
                                        categoryViewModel.selectCategory(category)
                                        categoryViewModel.getNewsByCategory(resetPage = true)
                                    },
                                    onPageChange = { categoryViewModel.switchPage(it) },
                                    onItemsPerPageSelected = { categoryViewModel.changeItemsPerPage(it) }
                                )
                            }
                        }
                    }

                    VerticalDivider()

                    Box(Modifier.weight(0.55f)) {
                        NewsDetailsScreen(
                            newsItem = selectedNewsItem,
                            onNavigateUp = {
                                mainViewModel.selectNewsItem(null)
                                categoryViewModel.selectNewsItem(null)
                            }
                        )
                    }
                }
            } else {
                NavHost(
                    navController = navController,
                    startDestination = HomeDestination.route
                ) {
                    composable(route = HomeDestination.route) {
                        HomeScreen(
                            uiState = mainUiState,
                            paginationValues = mainPaginationValues,
                            columnsCount = listColumns,
                            onPageChange = { mainViewModel.switchPage(it) },
                            onQueryChange = { mainViewModel.updateQuery(it) },
                            onSearch = {
                                mainViewModel.searchNews(resetPage = true)
                            },
                            onResetQuery = { mainViewModel.resetQuery() },
                            onNewsClick = { newsItem ->
                                mainViewModel.selectNewsItem(newsItem)
                                categoryViewModel.selectNewsItem(null)
                                if (!isLargeScreen) {
                                    navController.navigate(NewsDetailsDestination.route)
                                }
                            },
                            onItemsPerPageSelected = { mainViewModel.changeItemsPerPage(it) }
                        )
                    }
                    composable(route = CategoryDestination.route) {
                        CategoryScreen(
                            uiState = categoryUiState,
                            paginationValues = categoryPaginationValues,
                            columnsCount = listColumns,
                            onNewsClick = { newsItem ->
                                categoryViewModel.selectNewsItem(newsItem)
                                mainViewModel.selectNewsItem(null)
                                if (!isLargeScreen) {
                                    navController.navigate(NewsDetailsDestination.route)
                                }
                            },
                            onCategoryClick = { category ->
                                categoryViewModel.selectCategory(category)
                                categoryViewModel.getNewsByCategory(resetPage = true)
                            },
                            onPageChange = { categoryViewModel.switchPage(it) },
                            onItemsPerPageSelected = { categoryViewModel.changeItemsPerPage(it) }
                        )
                    }
                    composable(route = NewsDetailsDestination.route) {
                        NewsDetailsScreen(
                            newsItem = selectedNewsItem,
                            onNavigateUp = { navController.navigateUp() }
                        )
                    }
                }
            }
        }
    }
}
