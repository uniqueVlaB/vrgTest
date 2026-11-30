package com.example.vrgtest.data.db

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.example.vrgtest.data.models.PaginationValues
import kotlin.jvm.java

@Database(entities = [PaginationValues::class], version = 1, exportSchema = false)
abstract class VrgTestDb : RoomDatabase() {

    abstract fun paginationValuesDao(): PaginationValuesDao

    companion object {
        @Volatile
        private var Instance: VrgTestDb? = null

        fun getDatabase(context: Context):VrgTestDb {
            // if the Instance is not null, return it, otherwise create a new database instance.
            return Instance ?: synchronized(this) {
                Room.inMemoryDatabaseBuilder(context, VrgTestDb::class.java)
                    .build()
                    .also { Instance = it }
            }
        }
    }
}