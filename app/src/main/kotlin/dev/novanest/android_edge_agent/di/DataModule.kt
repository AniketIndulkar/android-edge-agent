package dev.novanest.android_edge_agent.di

import android.content.Context
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.novanest.edgeagent.data.local.dao.ConversationDao
import dev.novanest.edgeagent.data.local.db.AgentDatabase
import dev.novanest.edgeagent.data.repository.ConversationRepositoryImpl
import dev.novanest.edgeagent.data.repository.LlmRepositoryImpl
import dev.novanest.edgeagent.data.repository.RagRepositoryImpl
import dev.novanest.edgeagent.domain.repository.ConversationRepository
import dev.novanest.edgeagent.domain.repository.LlmRepository
import dev.novanest.edgeagent.domain.repository.RagRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindConversationRepository(
        impl: ConversationRepositoryImpl,
    ): ConversationRepository

    @Binds
    @Singleton
    abstract fun bindRagRepository(
        impl: RagRepositoryImpl,
    ): RagRepository

    @Binds
    @Singleton
    abstract fun bindLlmRepository(
        impl: LlmRepositoryImpl,
    ): LlmRepository

    companion object {

        @Provides
        @Singleton
        fun provideAgentDatabase(@ApplicationContext context: Context): AgentDatabase =
            Room.databaseBuilder(
                context,
                AgentDatabase::class.java,
                AgentDatabase.DATABASE_NAME,
            ).build()

        @Provides
        fun provideConversationDao(database: AgentDatabase): ConversationDao =
            database.conversationDao()
    }
}
