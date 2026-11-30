package com.example.vrgtest.data.db

import com.example.vrgtest.data.models.PaginationValues
import kotlinx.coroutines.flow.Flow

class OfflinePaginationValuesRepository(private val paginationValuesDao: PaginationValuesDao) : PaginationValuesRepository {
    override fun getAllPaginationValuesStream(): Flow<List<PaginationValues>> = paginationValuesDao.getAllPaginationValues()

    override fun getPaginationValuesStream(screenId: String): Flow<PaginationValues?> = paginationValuesDao.getPaginationValues(screenId)

    override suspend fun insertPaginationValues(paginationValues: PaginationValues) = paginationValuesDao.insert(paginationValues)

    override suspend fun deletePaginationValues(paginationValues: PaginationValues) = paginationValuesDao.delete(paginationValues)

    override suspend fun updatePaginationValues(paginationValues: PaginationValues) = paginationValuesDao.update(paginationValues)
}