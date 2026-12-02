package com.example.vrgtest.data.models.apiResponses

import com.example.vrgtest.data.models.NewsItem
import kotlinx.serialization.Serializable

@Serializable
data class GetNewsResponse(
    val status: String,
    val totalResults: Int,
    val articles: List<NewsItem>
)
