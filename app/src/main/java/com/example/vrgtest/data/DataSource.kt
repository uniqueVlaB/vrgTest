package com.example.vrgtest.data

import com.example.vrgtest.R
import com.example.vrgtest.data.models.CategoryItem
import com.example.vrgtest.data.models.CategoryType
import com.example.vrgtest.data.models.NewsItem
import com.example.vrgtest.data.models.NewsSource
import kotlinx.datetime.Instant

object DataSource {
    val newsCategories = listOf(
        CategoryItem(
            type = CategoryType.General,
            imageRes = R.drawable.general_category
        ),
        CategoryItem(
            type = CategoryType.Business,
            imageRes = R.drawable.business_category
        ),
        CategoryItem(
            type = CategoryType.Sports,
            imageRes = R.drawable.sports_category
        ),
        CategoryItem(
            type = CategoryType.Entertainment,
            imageRes = R.drawable.entertainment_category
        ),
        CategoryItem(
            type = CategoryType.Health,
            imageRes = R.drawable.health_category
        ),
        CategoryItem(
            type = CategoryType.Science,
            imageRes = R.drawable.science_category
        ),
        CategoryItem(
            type = CategoryType.Technology,
            imageRes = R.drawable.technology_category
        )
    )

    val mockNewsItem = NewsItem(
        source = NewsSource(
            id = "cnn",
            name = "CNN"
        ),
        author = "Christopher Lamb",
        title = "Pope Francis battled visions of the devil during a two-year spiritual crisis, diaries reveal - CNN",
        description = "Pope Francis suffered a spiritual crisis during his papacy in which he saw visions of the devil and hell while struggling with how to exercise power, newly published diaries of the late pontiff reveal.",
        url = "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum.",
        urlToImage =  "https://media.cnn.com/api/v1/images/stellar/prod/230607175730-07-pope-francis-lead-2013.jpg?c=16x9&q=w_800,c_fill",
        publishedAt = Instant.parse("2026-11-24T06:02:04Z"),
        content = "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua. Ut enim ad minim veniam, quis nostrud exercitation ullamco laboris nisi ut aliquip ex ea commodo consequat. Duis aute irure dolor in reprehenderit in voluptate velit esse cillum dolore eu fugiat nulla pariatur. Excepteur sint occaecat cupidatat non proident, sunt in culpa qui officia deserunt mollit anim id est laborum.",
    )

    val mockNewsList = listOf(mockNewsItem, mockNewsItem, mockNewsItem)
}