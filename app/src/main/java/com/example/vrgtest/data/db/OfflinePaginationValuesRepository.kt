package com.example.vrgtest.data.db

import com.example.vrgtest.data.models.PaginationValues
import kotlinx.coroutines.flow.Flow

class OfflinePaginationValuesRepository(private val paginationValuesDao: PaginationValuesDao) : PaginationValuesRepository {

    override suspend fun get(): List<PaginationValues> = paginationValuesDao.get()

    override suspend fun getById(screenId: String): PaginationValues? = paginationValuesDao.getById(screenId)

    override fun getByIdStream(screenId: String): Flow<PaginationValues?> = paginationValuesDao.getByIdStream(screenId)

    override suspend fun insert(paginationValues: PaginationValues) = paginationValuesDao.insert(paginationValues)

    override suspend fun delete(paginationValues: PaginationValues) = paginationValuesDao.delete(paginationValues)

    override suspend fun update(paginationValues: PaginationValues) = paginationValuesDao.update(paginationValues)
}