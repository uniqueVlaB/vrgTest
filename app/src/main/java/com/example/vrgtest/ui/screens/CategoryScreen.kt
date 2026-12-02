package com.example.vrgtest.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyHorizontalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.vrgtest.ui.NewsTopAppBar
import com.example.vrgtest.R
import com.example.vrgtest.data.DataSource
import com.example.vrgtest.data.models.CategoryItem
import com.example.vrgtest.data.models.CategoryType
import com.example.vrgtest.data.models.NewsItem
import com.example.vrgtest.data.models.NewsSource
import com.example.vrgtest.data.models.PaginationValues
import com.example.vrgtest.ui.navigation.NavigationDestination
import com.example.vrgtest.ui.screens.shared.ErrorBody
import com.example.vrgtest.ui.screens.shared.LoadingBody
import com.example.vrgtest.ui.screens.shared.NewsList
import com.example.vrgtest.ui.screens.shared.PaginationBar
import com.example.vrgtest.ui.theme.VrgTestTheme
import kotlinx.datetime.Instant

object CategoryDestination : NavigationDestination {
    override val route = "category"
    override val titleRes = R.string.category_title
}

@Composable
fun CategoryScreen(
    uiState: CategoryUiState,
    paginationValues: PaginationValues,
    modifier: Modifier = Modifier,
    onNewsClick: (NewsItem) -> Unit,
    onCategoryClick: (CategoryType) -> Unit,
    onPageChange: (Int) -> Unit,
    onItemsPerPageSelected: (Short) -> Unit,
    bottomBar: @Composable () -> Unit = {}
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            NewsTopAppBar(
                title = stringResource(CategoryDestination.titleRes)
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        Column(Modifier.padding(innerPadding)) {
            CategorySelector(
                currentCategoryType = uiState.selectedCategory,
                onCategoryClick = onCategoryClick
            )
            Spacer(Modifier.height(8.dp))
            when (val status = uiState.feedStatus) {
                is NewsFeedStatus.Loading -> {
                    LoadingBody(modifier = Modifier.fillMaxSize())
                }
                is NewsFeedStatus.Error -> {
                    ErrorBody(
                        reason = status.message ?: "Network error",
                        modifier = Modifier.fillMaxSize()
                    )
                }
                is NewsFeedStatus.Success -> {
                    NewsList(
                        newsList = uiState.newsList,
                        onItemClick = onNewsClick,
                        lastElement = {
                            PaginationBar(
                                paginationValues = paginationValues,
                                onPageSelected = onPageChange,
                                onItemsPerPageSelected = onItemsPerPageSelected
                            )
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CategorySelector(
    currentCategoryType: CategoryType,
    onCategoryClick: (CategoryType) -> Unit
) {
    LazyHorizontalStaggeredGrid(
        rows = StaggeredGridCells.Fixed(2),
        horizontalItemSpacing = 8.dp,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        modifier = Modifier.height(88.dp)
    ) {
        items(DataSource.newsCategories) { categoryItem ->
            CategorySelectItem(
                categoryItem = categoryItem,
                isSelected = currentCategoryType == categoryItem.type,
                onClick = onCategoryClick
            )
        }
    }
}

@Composable
fun CategorySelectItem(
    categoryItem: CategoryItem,
    isSelected: Boolean,
    onClick: (CategoryType) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        onClick = {onClick(categoryItem.type)}
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .border(
                    border = BorderStroke(
                        width = 1.dp,
                        color =
                            if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                            }
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            Image(
                painter = painterResource(categoryItem.imageRes),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .aspectRatio(1.3f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        color =
                            if (isSelected) {
                                if (isSystemInDarkTheme()) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                                }
                            } else {
                                MaterialTheme.colorScheme.scrim.copy(alpha = 0.3f)
                            }
                    )
            )
            Text(
                text = categoryItem.type.name,
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Preview
@Composable
fun CategoryScreenPreview() {
    VrgTestTheme(
        darkTheme = false,
        dynamicColor = false
    ) {
        CategoryScreen(
            uiState = CategoryUiState(newsList = DataSource.mockNewsList.take(2)),
            paginationValues = PaginationValues(
                totalItems = 40,
                currentPage = 4,
                itemsPerPage = 7
            ),
            modifier = Modifier,
            onNewsClick = { } ,
            onCategoryClick = { },
            onPageChange = {},
            onItemsPerPageSelected = {},
            bottomBar = { }
        )
    }
}