package com.nospoilz.data.di

import android.content.Context
import androidx.room.Room
import com.nospoilz.data.db.AppDatabase
import com.nospoilz.data.prefs.PreferencesRepository
import com.nospoilz.data.repository.LexiconRepository
import com.nospoilz.data.repository.RoomWatchlistRepository
import com.nospoilz.data.repository.WatchlistRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "nospoilz.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    @Singleton
    fun provideLexiconRepository(db: AppDatabase): LexiconRepository {
        return LexiconRepository(db)
    }

    @Provides
    @Singleton
    fun providePreferencesRepository(@ApplicationContext context: Context): PreferencesRepository {
        return PreferencesRepository(context)
    }
}

@Module
@InstallIn(SingletonComponent::class)
abstract class DataBindsModule {

    @Binds
    @Singleton
    abstract fun bindWatchlistRepository(impl: RoomWatchlistRepository): WatchlistRepository
}