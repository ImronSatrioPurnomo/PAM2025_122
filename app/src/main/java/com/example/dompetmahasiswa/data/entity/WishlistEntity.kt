package com.example.dompetmahasiswa.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wishlist")
data class WishlistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val estPrice: Long,
    val note: String? = null,
    val status: String = "PENDING" // "PENDING" / "BOUGHT"
)
