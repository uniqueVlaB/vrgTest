package com.example.vrgtest.data.models

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class NewsSource(
    val id: String? = null,
    val name: String? = null
)

@Serializable
data class NewsItem(
    val source: NewsSource? = null,
    val author: String? = null,
    val title: String? = null,
    val description: String? = null,
    val url: String? = null,
    val urlToImage: String? = null,
    val publishedAt: Instant? = null,
    val content: String? = null
) {
    @Transient
    val localPublishedAt: LocalDateTime? = publishedAt?.toLocalDateTime(TimeZone.currentSystemDefault())
}