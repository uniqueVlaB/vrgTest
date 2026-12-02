package com.example.vrgtest.data.network

import com.example.vrgtest.data.models.CategoryType
import com.example.vrgtest.data.models.apiResponses.GetNewsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {
    @GET("top-headlines")
    suspend fun getNews(
        @Query("apiKey") apiKey: String,
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Short,
        //api requires to add at least one of the filter params
        @Query("category") query: String = CategoryType.General.name.lowercase()
    ): GetNewsResponse

    @GET("top-headlines")
    suspend fun searchNews(
        @Query("apiKey") apiKey: String,
        @Query("q") query: String,
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Short,
    ): GetNewsResponse

    @GET("top-headlines")
    suspend fun getNewsByCategory(
        @Query("apiKey") apiKey: String,
        @Query("category") category: String,
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Short,
    ): GetNewsResponse
}