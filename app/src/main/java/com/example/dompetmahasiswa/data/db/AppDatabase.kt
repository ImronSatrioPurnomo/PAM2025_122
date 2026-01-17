package com.example.dompetmahasiswa.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.dompetmahasiswa.data.dao.BudgetDao
import com.example.dompetmahasiswa.data.dao.ExpenseDao
import com.example.dompetmahasiswa.data.dao.WishlistDao
import com.example.dompetmahasiswa.data.entity.BudgetEntity
import com.example.dompetmahasiswa.data.entity.ExpenseEntity
import com.example.dompetmahasiswa.data.entity.WishlistEntity

@Database(
    entities = [BudgetEntity::class, ExpenseEntity::class, WishlistEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun budgetDao(): BudgetDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun wishlistDao(): WishlistDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun get(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dompet_mahasiswa.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
