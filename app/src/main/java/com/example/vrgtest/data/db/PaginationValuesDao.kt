package com.example.vrgtest.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.vrgtest.data.models.PaginationValues
import kotlinx.coroutines.flow.Flow

@Dao
interface PaginationValuesDao {
    @Query("SELECT * from paginationValues ORDER BY screenId ASC")
    suspend fun get(): List<PaginationValues>

    @Query("SELECT * from paginationValues WHERE screenId = :screenId")
    suspend fun getById(screenId: String): PaginationValues?

    @Query("SELECT * from paginationValues WHERE screenId = :screenId")
    fun getByIdStream(screenId: String): Flow<PaginationValues?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(paginationValues: PaginationValues)

    @Update
    suspend fun update(paginationValues: PaginationValues)

    @Delete
    suspend fun delete(paginationValues: PaginationValues)
}
