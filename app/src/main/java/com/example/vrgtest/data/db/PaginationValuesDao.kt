package com.example.vrgtest.data.db

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import com.example.vrgtest.data.models.PaginationValues
import kotlinx.coroutines.flow.Flow

@Dao
interface PaginationValuesDao {
    @Query("SELECT * from paginationValues ORDER BY screenId ASC")
    fun getAllPaginationValues(): Flow<List<PaginationValues>>

    @Query("SELECT * from paginationValues WHERE screenId = :screenId")
    fun getPaginationValues(screenId: String): Flow<PaginationValues>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(paginationValues: PaginationValues)

    @Update
    suspend fun update(paginationValues: PaginationValues)

    @Delete
    suspend fun delete(paginationValues: PaginationValues)
}