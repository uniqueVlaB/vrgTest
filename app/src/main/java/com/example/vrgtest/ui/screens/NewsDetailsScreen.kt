package com.example.vrgtest.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.SubcomposeAsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.example.vrgtest.ui.NewsTopAppBar
import com.example.vrgtest.R
import com.example.vrgtest.data.DataSource
import com.example.vrgtest.data.models.NewsItem
import com.example.vrgtest.ui.navigation.NavigationDestination
import com.example.vrgtest.ui.screens.shared.FormFactorPreviews
import com.example.vrgtest.ui.theme.VrgTestTheme
import kotlinx.datetime.LocalDateTime

object NewsDetailsDestination : NavigationDestination {
    override val route = "news_details"
    override val titleRes = R.string.news_details_title
}

@Composable
fun NewsDetailsScreen(
    newsItem: NewsItem?,
    modifier: Modifier = Modifier,
    onNavigateUp: () -> Unit = {}
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current
    Scaffold(
        modifier = modifier,
        topBar = {
            NewsTopAppBar(
                title = stringResource(NewsDetailsDestination.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateUp,
                canLaunch = true,
                launch = {
                    newsItem?.let { nonNullNewsItem ->
                        openLink(nonNullNewsItem.url, uriHandler, context)
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp)
            ) {
                if (newsItem != null) {
                    NewsBody(newsItem)
                } else {
                    ErrorBody("News item param is null")
                }
            }
        }
    }
}

@Composable
fun NewsBody(newsItem: NewsItem, modifier: Modifier = Modifier) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(8.dp)
    ) {
        NewsTitle(title = newsItem.title)
        NewsHeaderInfo(
            sourceName = newsItem.source?.name,
            author = newsItem.author,
            publishedAt = newsItem.localPublishedAt
        )
        Spacer(Modifier.height(16.dp))
        NewsDescription(description = newsItem.description)
        NewsImage(imageUrl = newsItem.urlToImage)
        NewsContent(content = newsItem.content)
    }
}

@Composable
fun NewsTitle(
    title: String?,
    modifier: Modifier = Modifier
) {
    if (!title.isNullOrBlank()) {
        Text(
            text = title,
            textAlign = TextAlign.Justify,
            style = MaterialTheme.typography.titleMedium,
            modifier = modifier.padding(8.dp)
        )
    }
}

@Composable
fun NewsHeaderInfo(
    sourceName: String?,
    author: String?,
    publishedAt: LocalDateTime?,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.Start,
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = sourceName ?: "Unknown Source",
                style = MaterialTheme.typography.titleMedium
            )
            if (author != null) {
                Text(
                    text = "by $author",
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        if (publishedAt != null) {
            Row {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${publishedAt.date} ${publishedAt.time}",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

@Composable
fun NewsDescription(
    description: String?,
    modifier: Modifier = Modifier
) {
    if (!description.isNullOrBlank()) {
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Justify,
            modifier = modifier.padding(horizontal = 8.dp)
        )
    }
}

@Composable
fun NewsImage(
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    SubcomposeAsyncImage(
        model = ImageRequest.Builder(context = LocalContext.current)
            .data(imageUrl)
            .crossfade(true)
            .build(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .padding(vertical = 8.dp),
        loading = {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        },
        error = {
            Image(
                painter = painterResource(R.drawable.image_not_available),
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxSize()
            )
        }
    )
}

@Composable
fun NewsContent(
    content: String?,
    modifier: Modifier = Modifier
) {
    if (!content.isNullOrBlank()) {
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Justify,
            modifier = modifier.padding(horizontal = 8.dp)
        )
    }
}

@Composable
fun ErrorBody(reason: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Failed to load news details",
            color = Color.Red
        )
        Text(text = reason)
    }
}

@FormFactorPreviews
@Composable
fun NewsDetailsScreenPreview() {
    VrgTestTheme(dynamicColor = false) {
        NewsDetailsScreen(DataSource.mockNewsItem)
    }
}

private fun openLink(url: String?, uriHandler: UriHandler, context: Context) {
    if (!url.isNullOrEmpty()) {
        try {
            uriHandler.openUri(url)
        } catch (_: IllegalArgumentException) {
            Toast.makeText(context, "Invalid link", Toast.LENGTH_SHORT).show()
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No browser available", Toast.LENGTH_SHORT).show()
        }
    }
}
