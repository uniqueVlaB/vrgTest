package com.example.vrgtest.data.network

import com.example.vrgtest.data.models.CategoryType
import com.example.vrgtest.data.models.apiResponses.GetNewsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {
    @GET("top-headlines")
    suspend fun getNews(
        @Query("apiKey") apiKey: String,
        //api requires to add at least one of the params
        @Query("category") query: String = "general"
    ): GetNewsResponse

    @GET("top-headlines")
    suspend fun searchNews(
        @Query("apiKey") apiKey: String,
        @Query("q") query: String
    ): GetNewsResponse

    @GET("top-headlines")
    suspend fun getNewsByCategory(
        @Query("apiKey") apiKey: String,
        @Query("category") category: String
    ): GetNewsResponse
}