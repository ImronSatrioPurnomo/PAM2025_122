package com.example.dompetmahasiswa.data.dao

import androidx.room.*
import com.example.dompetmahasiswa.data.entity.WishlistEntity

@Dao
interface WishlistDao {
    @Query("SELECT * FROM wishlist ORDER BY id DESC")
    suspend fun list(): List<WishlistEntity>

    @Insert
    suspend fun insert(entity: WishlistEntity)

    @Update
    suspend fun update(entity: WishlistEntity)

    @Delete
    suspend fun delete(entity: WishlistEntity)
}
