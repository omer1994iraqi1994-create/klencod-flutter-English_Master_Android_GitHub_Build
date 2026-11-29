package com.example.data.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ProgressRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun todayIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() - 86_400_000L))

    private fun sanitizeDocId(raw: String): String =
        raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "item" }

    fun observeUserProgress(userId: String): Flow<UserProgress?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeLessonCompletions(userId: String): Flow<List<LessonCompletion>> = flow {
        val path = "users/$userId/lesson_completions"
        emitAll(
            db.collection("users").document(userId).collection("lesson_completions")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LessonCompletion::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeLearnedWords(userId: String): Flow<List<LearnedWord>> = flow {
        val path = "users/$userId/learned_words"
        emitAll(
            db.collection("users").document(userId).collection("learned_words")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LearnedWord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTutorMessages(userId: String): Flow<List<TutorMessage>> = flow {
        val path = "users/$userId/tutor_messages"
        emitAll(
            db.collection("users").document(userId).collection("tutor_messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TutorMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val ex = firestoreError ?: (error as? Exception)
                    if (ex != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(ex, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(displayName: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}"
        return try {
            val activeUid = requireUserId()
            val docRef = db.collection("users").document(activeUid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = displayName.trim().ifBlank { "طالب إنجليزي" }.take(80)
                val payload = mapOf(
                    "userId" to activeUid,
                    "displayName" to safeName,
                    "currentLevel" to 0,
                    "xp" to 0,
                    "streakDays" to 0,
                    "lastActiveDate" to "",
                    "lastSection" to "",
                    "placementCompleted" to false,
                    "dailyChallengeDate" to "",
                    "dailyChallengeDone" to false,
                    "weeklyQuizScore" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateCurrentLevel(levelIndex: Int, markPlacement: Boolean = false): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}"
        return try {
            val activeUid = requireUserId()
            val boundedLevel = levelIndex.coerceIn(0, 5)
            val updates = mutableMapOf<String, Any>(
                "currentLevel" to boundedLevel,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (markPlacement) {
                updates["placementCompleted"] = true
            }
            db.collection("users").document(activeUid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordLessonActivity(
        levelIndex: Int,
        sectionId: String,
        scorePercent: Int,
        xpEarned: Int,
        isDailyChallenge: Boolean = false,
        isWeeklyQuiz: Boolean = false
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val userPath = "users/${uid ?: "unauthenticated"}"
        return try {
            val activeUid = requireUserId()
            val boundedLevel = levelIndex.coerceIn(0, 5)
            val safeSection = sectionId.trim().take(40).ifBlank { "general" }
            val boundedScore = scorePercent.coerceIn(0, 100)
            val safeXp = xpEarned.coerceIn(0, 500)

            val userRef = db.collection("users").document(activeUid)
            val userSnap = userRef.get().await()
            val currentProgress = userSnap.toObject(UserProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)

            val today = todayIso()
            val yesterday = yesterdayIso()
            val newStreak = when (currentProgress?.lastActiveDate) {
                today -> (currentProgress.streakDays).coerceAtLeast(1L)
                yesterday -> currentProgress.streakDays + 1L
                else -> 1L
            }
            val newXp = ((currentProgress?.xp ?: 0L) + safeXp).coerceAtMost(1_000_000L)

            val userUpdates = mutableMapOf<String, Any>(
                "xp" to newXp,
                "streakDays" to newStreak,
                "lastActiveDate" to today,
                "lastSection" to safeSection,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isDailyChallenge) {
                userUpdates["dailyChallengeDate"] = today
                userUpdates["dailyChallengeDone"] = true
            }
            if (isWeeklyQuiz) {
                val bestWeekly = maxOf((currentProgress?.weeklyQuizScore ?: 0L).toInt(), boundedScore)
                userUpdates["weeklyQuizScore"] = bestWeekly
            }
            userRef.update(userUpdates).await()

            val lessonDocId = sanitizeDocId("${boundedLevel}_$safeSection")
            val lessonRef = userRef.collection("lesson_completions").document(lessonDocId)
            val lessonSnap = lessonRef.get().await()
            if (!lessonSnap.exists()) {
                lessonRef.set(
                    mapOf(
                        "userId" to activeUid,
                        "levelIndex" to boundedLevel,
                        "sectionId" to safeSection,
                        "bestScore" to boundedScore,
                        "completedCount" to 1,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val existing = lessonSnap.toObject(LessonCompletion::class.java)
                val nextBest = maxOf((existing?.bestScore ?: 0L).toInt(), boundedScore)
                val nextCount = ((existing?.completedCount ?: 1L) + 1L).coerceAtMost(10_000L)
                lessonRef.update(
                    mapOf(
                        "bestScore" to nextBest,
                        "completedCount" to nextCount,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    suspend fun saveLearnedWord(
        word: String,
        translation: String,
        levelIndex: Int,
        incrementReview: Boolean = false,
        mastered: Boolean = false
    ): Result<Unit> {
        val uid = auth.currentUser?.uid
        val docId = sanitizeDocId("${levelIndex}_${word.lowercase(Locale.US)}")
        val docPath = "users/${uid ?: "unauthenticated"}/learned_words/$docId"
        return try {
            val activeUid = requireUserId()
            val safeWord = word.trim().take(60)
            val safeTranslation = translation.trim().take(100)
            require(safeWord.isNotBlank() && safeTranslation.isNotBlank())

            val wordRef = db.collection("users").document(activeUid)
                .collection("learned_words").document(docId)
            val snap = wordRef.get().await()
            if (!snap.exists()) {
                wordRef.set(
                    mapOf(
                        "userId" to activeUid,
                        "word" to safeWord,
                        "translation" to safeTranslation,
                        "levelIndex" to levelIndex.coerceIn(0, 5),
                        "reviewCount" to if (incrementReview) 1 else 0,
                        "mastered" to mastered,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val existing = snap.toObject(LearnedWord::class.java)
                val nextReview = if (incrementReview) ((existing?.reviewCount ?: 0L) + 1L).coerceAtMost(10_000L) else (existing?.reviewCount ?: 0L)
                wordRef.update(
                    mapOf(
                        "reviewCount" to nextReview,
                        "mastered" to (mastered || (existing?.mastered == true)),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveTutorMessage(role: String, content: String, levelIndex: Int): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}/tutor_messages"
        return try {
            val activeUid = requireUserId()
            val safeRole = if (role == "user") "user" else "assistant"
            val safeContent = content.trim().take(4000)
            require(safeContent.isNotBlank())

            val msgRef = db.collection("users").document(activeUid)
                .collection("tutor_messages").document()
            msgRef.set(
                mapOf(
                    "userId" to activeUid,
                    "role" to safeRole,
                    "content" to safeContent,
                    "levelIndex" to levelIndex.coerceIn(0, 5),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun resetUserProgress(displayName: String): Result<Unit> {
        val uid = auth.currentUser?.uid
        val path = "users/${uid ?: "unauthenticated"}"
        return try {
            val activeUid = requireUserId()
            val userRef = db.collection("users").document(activeUid)

            val completions = userRef.collection("lesson_completions").get().await()
            completions.documents.forEach { it.reference.delete().await() }

            val words = userRef.collection("learned_words").get().await()
            words.documents.forEach { it.reference.delete().await() }

            val messages = userRef.collection("tutor_messages").get().await()
            messages.documents.forEach { it.reference.delete().await() }

            userRef.update(
                mapOf(
                    "displayName" to displayName.trim().ifBlank { "طالب إنجليزي" }.take(80),
                    "currentLevel" to 0,
                    "xp" to 0,
                    "streakDays" to 0,
                    "lastActiveDate" to "",
                    "lastSection" to "",
                    "placementCompleted" to false,
                    "dailyChallengeDate" to "",
                    "dailyChallengeDone" to false,
                    "weeklyQuizScore" to 0,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
