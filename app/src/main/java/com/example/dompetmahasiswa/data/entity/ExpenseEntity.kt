package com.example.dompetmahasiswa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey val monthKey: String, // "YYYY-MM"
    val allowance: Long,
    val savingTarget: Long
)
