package com.example.dompetmahasiswa.data.dao

import androidx.room.*
import com.example.dompetmahasiswa.data.entity.ExpenseEntity

data class CategoryTotal(
    val category: String,
    val total: Long
)

@Dao
interface ExpenseDao {
    @Insert
    suspend fun insert(entity: ExpenseEntity)

    @Delete
    suspend fun delete(entity: ExpenseEntity)

    @Query("SELECT * FROM expenses WHERE monthKey = :monthKey ORDER BY dateMillis DESC")
    suspend fun listByMonth(monthKey: String): List<ExpenseEntity>

    @Query("SELECT IFNULL(SUM(amount), 0) FROM expenses WHERE monthKey = :monthKey")
    suspend fun totalByMonth(monthKey: String): Long

    @Query("""
        SELECT category as category, IFNULL(SUM(amount), 0) as total
        FROM expenses
        WHERE monthKey = :monthKey
        GROUP BY category
        ORDER BY total DESC
    """)
    suspend fun totalsPerCategory(monthKey: String): List<CategoryTotal>
}
