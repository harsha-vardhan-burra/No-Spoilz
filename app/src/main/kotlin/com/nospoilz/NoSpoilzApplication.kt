package com.nospoilz

import android.app.Application
import android.util.Log
import com.nospoilz.data.lexicon.LexiconLoader
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

@HiltAndroidApp
class NoSpoilzApplication : Application() {

    // Keeps coroutines alive even if the Application is destroyed during startup.
    private val startupScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Inject
    lateinit var lexiconLoader: LexiconLoader

    override fun onCreate() {
        super.onCreate()

        // Seed the default lexicon exactly once (no-op if already present).
        // Wrapped in runCatching so a startup parse/IO error cannot crash the app.
        startupScope.launch {
            runCatching { lexiconLoader.loadDefaultIfEmpty() }
                .onFailure { e ->
                    Log.e("NoSpoilz", "Lexicon bootstrap failed", e)
                }
                .onSuccess { lexicon ->
                    if (lexicon != null) {
                        Log.i("NoSpoilz", "Lexicon ready (version ${lexicon.version})")
                    } else {
                        Log.w("NoSpoilz", "Lexicon unavailable")
                    }
                }
        }
    }
}