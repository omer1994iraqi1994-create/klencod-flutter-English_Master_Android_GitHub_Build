package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val currentLevel: Long = 0L,
    val xp: Long = 0L,
    val streakDays: Long = 0L,
    val lastActiveDate: String = "",
    val lastSection: String = "",
    val placementCompleted: Boolean = false,
    val dailyChallengeDate: String = "",
    val dailyChallengeDone: Boolean = false,
    val weeklyQuizScore: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LessonCompletion(
    @DocumentId val id: String = "",
    val userId: String = "",
    val levelIndex: Long = 0L,
    val sectionId: String = "",
    val bestScore: Long = 0L,
    val completedCount: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LearnedWord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val word: String = "",
    val translation: String = "",
    val levelIndex: Long = 0L,
    val reviewCount: Long = 0L,
    val mastered: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TutorMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "assistant",
    val content: String = "",
    val levelIndex: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)
