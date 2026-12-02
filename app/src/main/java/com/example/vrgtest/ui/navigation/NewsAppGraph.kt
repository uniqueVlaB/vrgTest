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
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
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
        val isLandscape = maxWidth > maxHeight
        val isTopLevelDestination = currentRoute == HomeDestination.route || currentRoute == CategoryDestination.route

        val navLayoutType = when {
            !isTopLevelDestination && !isLargeScreen -> NavigationSuiteType.None
            isLandscape || maxWidth >= 600.dp -> NavigationSuiteType.NavigationRail
            else -> NavigationSuiteType.NavigationBar
        }

        NavigationSuiteScaffold(
            layoutType = navLayoutType,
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
            NavHost(
                navController = navController,
                startDestination = HomeDestination.route
            ) {
                composable(route = HomeDestination.route) {
                    val selectedNewsItem = mainUiState.selectedNewsItem
                    if (isLargeScreen && selectedNewsItem != null) {
                        Row(Modifier.fillMaxSize()) {
                            Box(Modifier.weight(0.45f)) {
                                HomeScreen(
                                    uiState = mainUiState,
                                    paginationValues = mainPaginationValues,
                                    columnsCount = 1,
                                    onPageChange = { mainViewModel.switchPage(it) },
                                    onQueryChange = { mainViewModel.updateQuery(it) },
                                    onSearch = { mainViewModel.searchNews(resetPage = true) },
                                    onResetQuery = { mainViewModel.resetQuery() },
                                    onNewsClick = { newsItem ->
                                        mainViewModel.selectNewsItem(newsItem)
                                    },
                                    onItemsPerPageSelected = { mainViewModel.changeItemsPerPage(it) }
                                )
                            }
                            VerticalDivider()
                            Box(Modifier.weight(0.55f)) {
                                NewsDetailsScreen(
                                    newsItem = selectedNewsItem,
                                    onNavigateUp = {
                                        mainViewModel.selectNewsItem(null)
                                    }
                                )
                            }
                        }
                    } else {
                        HomeScreen(
                            uiState = mainUiState,
                            paginationValues = mainPaginationValues,
                            columnsCount = if (isLargeScreen || isLandscape) 2 else null,
                            onPageChange = { mainViewModel.switchPage(it) },
                            onQueryChange = { mainViewModel.updateQuery(it) },
                            onSearch = { mainViewModel.searchNews(resetPage = true) },
                            onResetQuery = { mainViewModel.resetQuery() },
                            onNewsClick = { newsItem ->
                                mainViewModel.selectNewsItem(newsItem)
                                if (!isLargeScreen) {
                                    navController.navigate(NewsDetailsDestination.route)
                                }
                            },
                            onItemsPerPageSelected = { mainViewModel.changeItemsPerPage(it) }
                        )
                    }
                }
                composable(route = CategoryDestination.route) {
                    val selectedNewsItem = categoryUiState.selectedNewsItem
                    if (isLargeScreen && selectedNewsItem != null) {
                        Row(Modifier.fillMaxSize()) {
                            Box(Modifier.weight(0.45f)) {
                                CategoryScreen(
                                    uiState = categoryUiState,
                                    paginationValues = categoryPaginationValues,
                                    columnsCount = 1,
                                    onNewsClick = { newsItem ->
                                        categoryViewModel.selectNewsItem(newsItem)
                                    },
                                    onCategoryClick = { category ->
                                        categoryViewModel.selectCategory(category)
                                        categoryViewModel.getNewsByCategory(resetPage = true)
                                    },
                                    onPageChange = { categoryViewModel.switchPage(it) },
                                    onItemsPerPageSelected = { categoryViewModel.changeItemsPerPage(it) }
                                )
                            }
                            VerticalDivider()
                            Box(Modifier.weight(0.55f)) {
                                NewsDetailsScreen(
                                    newsItem = selectedNewsItem,
                                    onNavigateUp = {
                                        categoryViewModel.selectNewsItem(null)
                                    }
                                )
                            }
                        }
                    } else {
                        CategoryScreen(
                            uiState = categoryUiState,
                            paginationValues = categoryPaginationValues,
                            columnsCount = if (isLargeScreen || isLandscape) 2 else null,
                            onNewsClick = { newsItem ->
                                categoryViewModel.selectNewsItem(newsItem)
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
                }
                composable(route = NewsDetailsDestination.route) {
                    val selectedNewsItem = mainUiState.selectedNewsItem ?: categoryUiState.selectedNewsItem
                    NewsDetailsScreen(
                        newsItem = selectedNewsItem,
                        onNavigateUp = {
                            mainViewModel.selectNewsItem(null)
                            categoryViewModel.selectNewsItem(null)
                            navController.navigateUp()
                        }
                    )
                }
            }
        }
    }
}
