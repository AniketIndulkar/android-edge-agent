package dev.novanest.android_edge_agent.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dev.novanest.edgeagent.data.tool.ContactsTool
import dev.novanest.edgeagent.data.tool.QueryDatabaseTool
import dev.novanest.edgeagent.data.tool.ReadFileTool
import dev.novanest.edgeagent.data.tool.SemanticSearchTool
import dev.novanest.edgeagent.data.tool.SummariseTool
import dev.novanest.edgeagent.domain.orchestrator.AgentOrchestrator
import dev.novanest.edgeagent.domain.repository.ConversationRepository
import dev.novanest.edgeagent.domain.repository.LlmRepository
import dev.novanest.edgeagent.domain.repository.RagRepository
import dev.novanest.edgeagent.domain.tool.ToolRegistry
import dev.novanest.edgeagent.domain.usecase.ClearConversationUseCase
import dev.novanest.edgeagent.domain.usecase.SearchMemoryUseCase
import dev.novanest.edgeagent.domain.usecase.SendMessageUseCase
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DomainModule {

    /**
     * Register all available tools here.
     * To add a new tool: create an implementation in :data/tool/, then add it below.
     * See CONTRIBUTING.md for the full guide.
     */
    @Provides
    @Singleton
    fun provideToolRegistry(
        readFileTool: ReadFileTool,
        queryDatabaseTool: QueryDatabaseTool,
        semanticSearchTool: SemanticSearchTool,
        contactsTool: ContactsTool,
        summariseTool: SummariseTool,
    ): ToolRegistry = ToolRegistry().apply {
        register(readFileTool)
        register(queryDatabaseTool)
        register(semanticSearchTool)
        register(contactsTool)
        register(summariseTool)
    }

    @Provides
    @Singleton
    fun provideAgentOrchestrator(
        llmRepository: LlmRepository,
        ragRepository: RagRepository,
        toolRegistry: ToolRegistry,
        conversationRepository: ConversationRepository,
    ): AgentOrchestrator = AgentOrchestrator(
        llmRepository = llmRepository,
        ragRepository = ragRepository,
        toolRegistry = toolRegistry,
        conversationRepository = conversationRepository,
    )

    @Provides
    fun provideSendMessageUseCase(orchestrator: AgentOrchestrator): SendMessageUseCase =
        SendMessageUseCase(orchestrator)

    @Provides
    fun provideSearchMemoryUseCase(ragRepository: RagRepository): SearchMemoryUseCase =
        SearchMemoryUseCase(ragRepository)

    @Provides
    fun provideClearConversationUseCase(conversationRepository: ConversationRepository): ClearConversationUseCase =
        ClearConversationUseCase(conversationRepository)
}
