package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CurriculumDao {
    @Query("SELECT COUNT(*) FROM vocab_items")
    suspend fun getVocabCount(): Int

    @Query("SELECT * FROM vocab_items WHERE levelIndex = :level ORDER BY id ASC")
    fun observeVocabByLevel(level: Int): Flow<List<VocabEntity>>

    @Query("SELECT * FROM vocab_items ORDER BY levelIndex ASC, id ASC")
    fun observeAllVocab(): Flow<List<VocabEntity>>

    @Query("SELECT * FROM grammar_lessons WHERE levelIndex = :level ORDER BY id ASC")
    fun observeGrammarByLevel(level: Int): Flow<List<GrammarEntity>>

    @Query("SELECT * FROM conversation_lines WHERE levelIndex = :level ORDER BY lineOrder ASC")
    fun observeConversationByLevel(level: Int): Flow<List<ConversationEntity>>

    @Query("SELECT * FROM reading_passages WHERE levelIndex = :level ORDER BY id ASC")
    fun observeReadingByLevel(level: Int): Flow<List<ReadingEntity>>

    @Query("SELECT * FROM short_stories ORDER BY levelIndex ASC, id ASC")
    fun observeAllStories(): Flow<List<StoryEntity>>

    @Query("SELECT * FROM writing_prompts WHERE levelIndex = :level ORDER BY id ASC")
    fun observeWritingByLevel(level: Int): Flow<List<WritingPromptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVocab(items: List<VocabEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrammar(items: List<GrammarEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConversations(items: List<ConversationEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReadings(items: List<ReadingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStories(items: List<StoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWritingPrompts(items: List<WritingPromptEntity>)
}
