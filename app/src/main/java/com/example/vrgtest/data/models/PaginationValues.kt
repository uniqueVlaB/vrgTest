package com.example.vrgtest.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "paginationValues")
data class PaginationValues(
    @PrimaryKey
    val screenId: String = "",
    val currentPage: Int = 1,
    val totalItems: Int = 0,
    val itemsPerPage: Short = 10
){
    val totalPages: Int
        get() = if (itemsPerPage > 0 && totalItems > 0) {
            (totalItems + itemsPerPage - 1) / itemsPerPage
        } else {
            0
        }
}
