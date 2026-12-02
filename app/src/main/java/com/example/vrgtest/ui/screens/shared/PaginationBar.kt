package com.example.vrgtest.ui.screens.shared

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.MenuOpen
import androidx.compose.material.icons.automirrored.filled.More
import androidx.compose.material.icons.automirrored.outlined.More
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.vrgtest.data.models.PaginationValues
import com.example.vrgtest.ui.theme.VrgTestTheme

@Composable
fun PaginationBar(
    paginationValues: PaginationValues,
    onPageSelected: (Int) -> Unit,
    onItemsPerPageSelected: (Short) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalPages = paginationValues.totalPages.coerceAtLeast(1)
    val currentPage = paginationValues.currentPage.coerceIn(1, totalPages)
    val pages = (1..totalPages).toList()
    val lazyListState = rememberLazyListState()

    // Auto-scroll to center/focus on the current page on change
    LaunchedEffect(currentPage, totalPages) {
        val targetIndex = (currentPage - 1).coerceIn(0, pages.lastIndex)
        lazyListState.animateScrollToItem(index = targetIndex)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        IconButton(
            onClick = { if (currentPage > 1) onPageSelected(currentPage - 1) },
            enabled = currentPage > 1
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Previous Page"
            )
        }

        LazyRow(
            state = lazyListState,
            modifier = Modifier.weight(1f, fill = false),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(pages, key = { it }) { page ->
                val isSelected = page == currentPage
                PaginationElement(
                    pageNumber = page,
                    isSelected = isSelected,
                    onClick = { onPageSelected(page) }
                )
            }
        }

        IconButton(
            onClick = { if (currentPage < totalPages) onPageSelected(currentPage + 1) },
            enabled = currentPage < totalPages
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Next Page"
            )
        }

        MinimalDropdownMenu(
            paginationValues.itemsPerPage,
            onItemsPerPageSelected
        )
    }
}

@Composable
fun MinimalDropdownMenu(
    itemsPerPage: Short,
    onItemsPerPageSelected: (Short) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .padding(16.dp)
    ) {
        IconButton (
            onClick = { expanded = !expanded },
            modifier = Modifier.width(48.dp)
            ) {
            Row{
                Text(
                    text = itemsPerPage.toString()
                )
                Icon(
                    imageVector = Icons.Outlined.MoreVert,
                    contentDescription = "More options"
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("5 items per page") },
                onClick = { onItemsPerPageSelected(5) }
            )
            DropdownMenuItem(
                text = { Text("10 items per page") },
                onClick = { onItemsPerPageSelected(10) }
            )
            DropdownMenuItem(
                text = { Text("25 items per page") },
                onClick = { onItemsPerPageSelected(25) }
            )
            DropdownMenuItem(
                text = { Text("50 items per page") },
                onClick = { onItemsPerPageSelected(50) }
            )
            DropdownMenuItem(
                text = { Text("100 items per page") },
                onClick = { onItemsPerPageSelected(100) }
            )
        }
    }
}

@Composable
fun PaginationElement(
    pageNumber: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
        label = "backgroundColor"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        label = "contentColor"
    )

    Card(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = pageNumber.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}

@Composable
@Preview(showBackground = true)
fun PaginationBarPreview() {
    VrgTestTheme {
        PaginationBar(
            paginationValues = PaginationValues(
                screenId = "home",
                currentPage = 5,
                totalItems = 100,
                itemsPerPage = 10
            ),
            onPageSelected = {},
            onItemsPerPageSelected = {}
        )
    }
}
