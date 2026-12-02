package com.nospoilz.di

import android.content.Context
import androidx.room.Room
import com.nospoilz.data.db.AppDatabase
import com.nospoilz.data.repository.WatchlistRepository
import com.nospoilz.detection.AiClassifier
import com.nospoilz.detection.DetectionEngine
import com.nospoilz.detection.MediaAnalyzer
import com.nospoilz.detection.SpoilerScorer
import com.nospoilz.detection.TrieMatcher
import com.nospoilz.model.AiRequest
import com.nospoilz.model.AiResult
import com.nospoilz.model.Decision
import com.nospoilz.model.MediaEvidence
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideTrieMatcher(): TrieMatcher = TrieMatcher()

    @Provides
    @Singleton
    fun provideSpoilerScorer(): SpoilerScorer = SpoilerScorer

    @Provides
    @Singleton
    fun provideMediaAnalyzer(): MediaAnalyzer = object : MediaAnalyzer {
        override suspend fun analyze(post: com.nospoilz.model.PostSnapshot): MediaEvidence {
            // Placeholder - will be implemented in Phase 3/4
            return MediaEvidence()
        }
    }

    @Provides
    @Singleton
    fun provideAiClassifier(): AiClassifier = object : AiClassifier {
        override suspend fun classify(request: AiRequest): AiResult {
            // Placeholder - will be implemented in Phase 6
            return AiResult(
                watchItemId = null,
                score = 0f,
                decision = Decision.Safe,
                category = null,
                reasoning = "AI classifier not yet implemented",
                confidence = 0f
            )
        }
    }

    @Provides
    @Singleton
    fun provideDetectionEngine(
        mediaAnalyzer: MediaAnalyzer,
        aiClassifier: AiClassifier
    ): DetectionEngine {
        return DetectionEngine(mediaAnalyzer, aiClassifier)
    }

    // Data layer dependencies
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
    fun provideWatchlistRepository(db: AppDatabase): WatchlistRepository {
        return WatchlistRepository(db)
    }
}