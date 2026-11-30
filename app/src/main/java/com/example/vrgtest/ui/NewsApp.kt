package com.example.vrgtest.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.vrgtest.R
import com.example.vrgtest.ui.navigation.NewsNavHost
import com.example.vrgtest.ui.theme.VrgTestTheme

@Composable
fun NewsApp(navController: NavHostController = rememberNavController()) {
    NewsNavHost(navController = navController)
}

@Composable
fun NewsTopAppBar(
    title: String,
    modifier: Modifier = Modifier,
    canNavigateBack: Boolean = false,
    scrollBehavior: TopAppBarScrollBehavior? = null,
    navigateUp: () -> Unit = {},
    canLaunch: Boolean = false,
    launch: () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = { Text(title) },
        modifier = modifier,
        scrollBehavior = scrollBehavior,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back_button)
                    )
                }
            }
        },
        actions = {
            if (canLaunch) {
                IconButton(onClick = launch) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.Launch, contentDescription = null)
                }
            }
        }
    )
}

@Preview
@Composable
fun NewsAppPreview(){
    VrgTestTheme() {
       NewsApp()
    }
}