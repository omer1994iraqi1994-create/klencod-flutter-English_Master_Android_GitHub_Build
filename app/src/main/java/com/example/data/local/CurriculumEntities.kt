package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vocab_items")
data class VocabEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val levelIndex: Int,
    val word: String,
    val arabicTranslation: String,
    val arabicPronunciation: String,
    val emoji: String,
    val exampleEn: String,
    val exampleAr: String,
    val category: String
)

@Entity(tableName = "grammar_lessons")
data class GrammarEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val levelIndex: Int,
    val titleAr: String,
    val ruleFormula: String,
    val explanationAr: String,
    val examplesSerialized: String, // "en1|ar1;;en2|ar2"
    val questionsSerialized: String // "prompt|opt0,opt1,opt2|correctIdx|explanationAr;;..."
)

@Entity(tableName = "conversation_lines")
data class ConversationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val levelIndex: Int,
    val topicAr: String,
    val lineOrder: Int,
    val speaker: String,
    val textEn: String,
    val textAr: String
)

@Entity(tableName = "reading_passages")
data class ReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val levelIndex: Int,
    val titleAr: String,
    val textEn: String,
    val textAr: String,
    val questionAr: String,
    val optionsCsv: String,
    val correctIndex: Int,
    val explanationAr: String
)

@Entity(tableName = "short_stories")
data class StoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val levelIndex: Int,
    val titleAr: String,
    val titleEn: String,
    val textEn: String,
    val textAr: String,
    val moralAr: String
)

@Entity(tableName = "writing_prompts")
data class WritingPromptEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val levelIndex: Int,
    val promptAr: String,
    val expectedEn: String,
    val hintAr: String
)
