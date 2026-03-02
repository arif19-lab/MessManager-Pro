package com.example.myfirstapp.di

import android.content.Context
import androidx.room.Room
import com.example.myfirstapp.data.AppDatabase
import com.example.myfirstapp.data.dao.MessDao
import com.example.myfirstapp.firebase.Firebase
import com.example.myfirstapp.repository.MessRepository
import com.example.myfirstapp.utils.UserPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "mess_manager_database"
        )
        .fallbackToDestructiveMigration() // Handle schema changes gracefully during dev
        .build()
    }

    @Provides
    @Singleton
    fun provideMessDao(database: AppDatabase): MessDao {
        return database.messDao()
    }

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun provideUserPreferences(@ApplicationContext context: Context): UserPreferences {
        return UserPreferences(context)
    }

    @Provides
    @Singleton
    fun provideFirebase(@ApplicationContext context: Context): Firebase {
        return Firebase(context)
    }

    @Provides
    @Singleton
    fun provideMessRepository(
        messDao: MessDao,
        firebase: Firebase,
        userPreferences: UserPreferences
    ): MessRepository {
        return MessRepository(messDao, firebase, userPreferences)
    }
}