package com.example.dompetmahasiswa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val monthKey: String,
    val dateMillis: Long,
    val category: String,
    val amount: Long,
    val note: String? = null,

    // sesuai SRS warning
    val spentFromSaving: Boolean = false,
    val reasonType: String? = null,  // "URGENT" / "WANT"
    val reasonNote: String? = null
)
