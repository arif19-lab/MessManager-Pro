package com.example.myfirstapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.myfirstapp.data.dao.MessDao
import com.example.myfirstapp.data.entity.Cycle
import com.example.myfirstapp.data.entity.Expense
import com.example.myfirstapp.data.entity.FriedFine
import com.example.myfirstapp.data.entity.Meal
import com.example.myfirstapp.data.entity.Member
import com.example.myfirstapp.data.entity.Payment
import com.example.myfirstapp.data.entity.ShopDue

@Database(entities = [Member::class, Meal::class, Expense::class, Payment::class, ShopDue::class, FriedFine::class, Cycle::class], version = 11, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun messDao(): MessDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mess_manager_database"
                )
                .fallbackToDestructiveMigration() // Added for development to handle schema changes
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}