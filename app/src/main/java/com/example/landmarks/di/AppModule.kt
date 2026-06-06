package com.example.landmarks.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.Room
import com.example.landmarks.data.local.assets.LandmarkMetadataProvider
import com.example.landmarks.data.local.db.AppDatabase
import com.example.landmarks.data.local.db.dao.HistoryAlternativesDao
import com.example.landmarks.data.local.db.dao.HistoryDao
import com.example.landmarks.data.repository.HistoryRepositoryImpl
import com.example.landmarks.domain.repository.HistoryRepository
import com.example.landmarks.ml.LandmarkClassifier
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "landmarks_db"
        )
        .addCallback(AppDatabase.CALLBACK)
        .fallbackToDestructiveMigration()
        .build()
    }

    @Provides
    fun provideHistoryDao(db: AppDatabase): HistoryDao = db.historyDao()

    @Provides
    fun provideHistoryAlternativesDao(db: AppDatabase): HistoryAlternativesDao = db.historyAlternativesDao()

    @Provides
    @Singleton
    fun provideHistoryRepository(
        historyDao: HistoryDao,
        historyAlternativesDao: HistoryAlternativesDao,
        metadataProvider: LandmarkMetadataProvider,
        @ApplicationContext context: Context
    ): HistoryRepository {
        return HistoryRepositoryImpl(historyDao, historyAlternativesDao, metadataProvider, context)
    }

    @Provides
    @Singleton
    fun provideLandmarkClassifier(
        @ApplicationContext context: Context,
        metadataProvider: LandmarkMetadataProvider
    ): LandmarkClassifier {
        return LandmarkClassifier(context, metadataProvider)
    }

    @Provides
    @Singleton
    fun provideDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return context.dataStore
    }
}
