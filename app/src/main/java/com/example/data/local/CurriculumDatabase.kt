package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        VocabEntity::class,
        GrammarEntity::class,
        ConversationEntity::class,
        ReadingEntity::class,
        StoryEntity::class,
        WritingPromptEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CurriculumDatabase : RoomDatabase() {
    abstract fun curriculumDao(): CurriculumDao

    suspend fun ensureSeeded() {
        val dao = curriculumDao()
        if (dao.getVocabCount() == 0) {
            dao.insertVocab(CurriculumSeedData.vocabItems)
            dao.insertGrammar(CurriculumSeedData.grammarLessons)
            dao.insertConversations(CurriculumSeedData.conversationLines)
            dao.insertReadings(CurriculumSeedData.readingPassages)
            dao.insertStories(CurriculumSeedData.stories)
            dao.insertWritingPrompts(CurriculumSeedData.writingPrompts)
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: CurriculumDatabase? = null

        fun getInstance(context: Context): CurriculumDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CurriculumDatabase::class.java,
                    "english_master_curriculum.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
