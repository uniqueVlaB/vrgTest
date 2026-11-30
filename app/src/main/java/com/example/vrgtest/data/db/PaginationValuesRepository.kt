package com.example.vrgtest.data.db

import com.example.vrgtest.data.models.PaginationValues
import kotlinx.coroutines.flow.Flow

interface PaginationValuesRepository {
    fun getAllPaginationValuesStream(): Flow<List<PaginationValues>>

    fun getPaginationValuesStream(screenId: String): Flow<PaginationValues?>

    suspend fun insertPaginationValues(paginationValues: PaginationValues)

    suspend fun deletePaginationValues(paginationValues: PaginationValues)

    suspend fun updatePaginationValues(paginationValues: PaginationValues)
}