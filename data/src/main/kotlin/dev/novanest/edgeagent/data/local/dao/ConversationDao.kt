package dev.novanest.edgeagent.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.novanest.edgeagent.data.local.entity.ConversationTurnEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ConversationDao {
    @Query("SELECT * FROM conversation_turns ORDER BY timestamp ASC")
    fun observeAll(): Flow<List<ConversationTurnEntity>>

    @Query("SELECT * FROM conversation_turns ORDER BY timestamp ASC")
    suspend fun getAll(): List<ConversationTurnEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(turn: ConversationTurnEntity)

    @Query("DELETE FROM conversation_turns")
    suspend fun deleteAll()
}
