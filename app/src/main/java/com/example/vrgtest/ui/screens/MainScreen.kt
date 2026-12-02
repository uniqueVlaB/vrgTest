package com.example.vrgtest.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.vrgtest.ui.NewsTopAppBar
import com.example.vrgtest.R
import com.example.vrgtest.data.DataSource
import com.example.vrgtest.data.models.NewsItem
import com.example.vrgtest.data.models.PaginationValues
import com.example.vrgtest.ui.navigation.NavigationDestination
import com.example.vrgtest.ui.screens.shared.ErrorBody
import com.example.vrgtest.ui.screens.shared.FormFactorPreviews
import com.example.vrgtest.ui.screens.shared.LoadingBody
import com.example.vrgtest.ui.screens.shared.NewsList
import com.example.vrgtest.ui.screens.shared.PaginationBar
import com.example.vrgtest.ui.theme.VrgTestTheme

object HomeDestination : NavigationDestination {
    override val route = "home"
    override val titleRes = R.string.app_name
}

@Composable
fun HomeScreen(
    uiState: MainUiState,
    paginationValues: PaginationValues,
    onNewsClick: (NewsItem) -> Unit,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onResetQuery: () -> Unit,
    onPageChange: (Int) -> Unit,
    onItemsPerPageSelected: (Short) -> Unit,
    modifier: Modifier = Modifier,
    columnsCount: Int? = null,
    bottomBar: @Composable () -> Unit = {}
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            NewsTopAppBar(
                title = stringResource(HomeDestination.titleRes),
                canNavigateBack = false
            )
        },
        bottomBar = bottomBar
    ) { innerPadding ->

        Column(Modifier.padding(innerPadding)) {
            SearchBar(
                searchQuery = uiState.searchQuery,
                onQueryChange = onQueryChange,
                onSearch = onSearch,
                onResetQuery = onResetQuery
            )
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
                        columnsCount = columnsCount,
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
fun SearchBar(
    searchQuery: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onResetQuery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier
            .padding(horizontal = 8.dp)
            .padding(bottom = 8.dp)
    ){
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    shape = RoundedCornerShape(50.dp),
                    border = BorderStroke(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                modifier = Modifier.size(28.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onQueryChange,
                singleLine = true,
                placeholder = { Text("Search news...") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = { onSearch() }
                ),
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = onResetQuery) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    disabledBorderColor = Color.Transparent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                modifier = Modifier
                    .weight(1f)
            )
        }
    }
}

@FormFactorPreviews
@Composable
fun HomeScreenPreview(){
    VrgTestTheme(dynamicColor = false) {
       HomeScreen(
           MainUiState(
               newsList = DataSource.mockNewsList.take(2)
           ),
           onNewsClick = {},
           onSearch = {},
           onResetQuery = {},
           onQueryChange = {},
           paginationValues = PaginationValues(
               totalItems = 40,
               itemsPerPage = 5,
               currentPage = 4
           ),
           onPageChange = {},
           onItemsPerPageSelected = {}
       )
    }
}
