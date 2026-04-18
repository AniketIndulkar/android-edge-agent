package dev.novanest.edgeagent.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import dev.novanest.edgeagent.data.local.dao.ConversationDao
import dev.novanest.edgeagent.data.local.entity.ConversationTurnEntity

@Database(
    entities = [ConversationTurnEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AgentDatabase : RoomDatabase() {
    abstract fun conversationDao(): ConversationDao

    companion object {
        const val DATABASE_NAME = "agent_db"
    }
}
