package dev.novanest.android_edge_agent.di

import android.content.ContentResolver
import android.content.Context
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.novanest.edgeagent.llmengine.EmbeddingEngine
import dev.novanest.edgeagent.llmengine.GemmaInferenceEngine
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideContentResolver(@ApplicationContext context: Context): ContentResolver =
        context.contentResolver

    @Provides
    @Singleton
    fun provideGemmaInferenceEngine(@ApplicationContext context: Context): GemmaInferenceEngine =
        GemmaInferenceEngine(context)

    @Provides
    @Singleton
    fun provideEmbeddingEngine(): EmbeddingEngine = EmbeddingEngine()
}
