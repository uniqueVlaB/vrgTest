package com.example.vrgtest.data

import android.content.Context
import com.example.vrgtest.data.db.OfflinePaginationValuesRepository
import com.example.vrgtest.data.db.PaginationValuesRepository
import com.example.vrgtest.data.db.VrgTestDb
import com.example.vrgtest.data.network.NewsApiService
import com.example.vrgtest.data.repositories.NetworkNewsRepository
import com.example.vrgtest.data.repositories.NewsRepository
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import kotlin.getValue
import kotlin.jvm.java

interface AppContainer {
    val newsRepository: NewsRepository
    val paginationValuesRepository: PaginationValuesRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {
    private val baseUrl = "https://newsapi.org/v2/"

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    private val retrofit: Retrofit = Retrofit.Builder()
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .baseUrl(baseUrl)
        .build()

    private val retrofitService: NewsApiService by lazy {
        retrofit.create(NewsApiService::class.java)
    }

    override val newsRepository: NewsRepository by lazy {
        NetworkNewsRepository(retrofitService)
    }

    override val paginationValuesRepository: PaginationValuesRepository by lazy {
        OfflinePaginationValuesRepository(VrgTestDb.getDatabase(context).paginationValuesDao())
    }
}