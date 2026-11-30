package com.example.vrgtest.data.models

import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "paginationValues")
data class PaginationValues(
    @PrimaryKey
    val screenId: String,
    val currentPage: Int,
    val totalItems: Int,
    val itemsPerPage: Int
){
    val totalPages: Int
        get() = if (itemsPerPage > 0 && totalItems > 0) {
            (totalItems + itemsPerPage - 1) / itemsPerPage
        } else {
            0
        }
}
