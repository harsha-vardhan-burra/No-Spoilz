package com.nospoilz.di

import com.nospoilz.detection.AiClassifier
import com.nospoilz.detection.DetectionEngine
import com.nospoilz.detection.MediaAnalyzer
import com.nospoilz.detection.SpoilerScorer
import com.nospoilz.model.AiRequest
import com.nospoilz.model.AiResult
import com.nospoilz.model.Decision
import com.nospoilz.model.MediaEvidence
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    /**
     * Process-lifetime scope for long-lived collectors (e.g. DetectionCoordinator's
     * reactive context). SupervisorJob so one failed child never cancels siblings.
     */
    @Provides
    @Singleton
    fun provideApplicationScope(): CoroutineScope =
        CoroutineScope(SupervisorJob() + Dispatchers.Default)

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
}