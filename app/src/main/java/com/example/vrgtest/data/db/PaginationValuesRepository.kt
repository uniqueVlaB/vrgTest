package com.example.vrgtest.data.db

import com.example.vrgtest.data.models.PaginationValues
import kotlinx.coroutines.flow.Flow

interface PaginationValuesRepository {
    suspend fun get(): List<PaginationValues>

    suspend fun getById(screenId: String): PaginationValues?
    fun getByIdStream(screenId: String): Flow<PaginationValues?>

    suspend fun insert(paginationValues: PaginationValues)

    suspend fun delete(paginationValues: PaginationValues)

    suspend fun update(paginationValues: PaginationValues)
}