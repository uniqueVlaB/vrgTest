package com.example.vrgtest.data

import com.example.vrgtest.R
import com.example.vrgtest.data.models.CategoryItem
import com.example.vrgtest.data.models.CategoryType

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
}