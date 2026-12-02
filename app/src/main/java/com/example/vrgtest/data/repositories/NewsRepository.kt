package com.example.vrgtest.data.repositories

import com.example.vrgtest.data.models.apiResponses.GetNewsResponse
import com.example.vrgtest.data.network.NewsApiService
import com.example.vrgtest.BuildConfig
import com.example.vrgtest.data.models.CategoryType

interface NewsRepository {
    suspend fun getNews(page: Int = 1, pageSize: Short = 100): GetNewsResponse
    suspend fun searchNews(query: String, page: Int = 1, pageSize: Short = 100): GetNewsResponse
    suspend fun getNewsByCategory(category: CategoryType, page: Int = 1, pageSize: Short = 100): GetNewsResponse
}

class NetworkNewsRepository(
    private val newsApiService: NewsApiService
) : NewsRepository {
    override suspend fun getNews(
        page: Int,
        pageSize: Short
    ): GetNewsResponse =
        newsApiService.getNews(
            apiKey = BuildConfig.NEWS_API_KEY,
            page = page,
            pageSize = pageSize
        )

    override suspend fun searchNews(
        query: String,
        page: Int,
        pageSize: Short
    ): GetNewsResponse =
        newsApiService.searchNews(
            apiKey = BuildConfig.NEWS_API_KEY,
            query = query,
            page = page,
            pageSize = pageSize
        )

    override suspend fun getNewsByCategory(
        category: CategoryType,
        page: Int,
        pageSize: Short
    ): GetNewsResponse =
        newsApiService.getNewsByCategory(
            apiKey = BuildConfig.NEWS_API_KEY,
            category = category.name.lowercase(),
            page = page,
            pageSize = pageSize
        )
}
