package com.example.vrgtest.data.models

import androidx.annotation.DrawableRes

data class CategoryItem(
    val type: CategoryType,
    @field:DrawableRes val imageRes: Int
)

enum class CategoryType {
    General,
    Business,
    Sports,
    Entertainment,
    Health,
    Science,
    Technology
}