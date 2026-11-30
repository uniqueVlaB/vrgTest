package com.example.vrgtest.data.repositories

import com.example.vrgtest.data.models.apiResponses.GetNewsResponse
import com.example.vrgtest.data.network.NewsApiService
import com.example.vrgtest.BuildConfig
import com.example.vrgtest.data.models.CategoryType

interface NewsRepository {
    suspend fun getNews(): GetNewsResponse
    suspend fun searchNews(query: String): GetNewsResponse
    suspend fun getNewsByCategory(category: CategoryType): GetNewsResponse
}

class NetworkNewsRepository(
    private val newsApiService: NewsApiService
) : NewsRepository {
    override suspend fun getNews(): GetNewsResponse =
        newsApiService.getNews(apiKey = BuildConfig.NEWS_API_KEY)

    override suspend fun searchNews(query: String): GetNewsResponse =
        newsApiService.searchNews(apiKey = BuildConfig.NEWS_API_KEY, query = query)

    override suspend fun getNewsByCategory(category: CategoryType): GetNewsResponse =
        newsApiService.getNewsByCategory(apiKey = BuildConfig.NEWS_API_KEY, category = category.name.lowercase())
}
