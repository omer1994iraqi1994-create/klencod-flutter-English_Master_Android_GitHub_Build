package com.example.data.firebase

import android.util.Log
import com.example.data.local.CurriculumSeedData
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class LevelEvaluationResult(
    val estimatedCefr: String,
    val scoreOutOfTen: Int,
    val strengthsAr: String,
    val tipsAr: List<String>
)

class AiTutorRepository {

    private val chatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash"
        )
    }

    private val evaluationSchema = Schema.obj(
        properties = mapOf(
            "estimatedCefr" to Schema.enumeration(
                values = listOf("A1", "A2", "B1", "B2", "C1", "C2"),
                description = "Estimated CEFR English level"
            ),
            "scoreOutOfTen" to Schema.integer(description = "Overall conversation score from 1 to 10"),
            "strengthsAr" to Schema.string(description = "Brief praise and strengths in Arabic"),
            "tipsAr" to Schema.array(
                items = Schema.string(),
                description = "Three practical improvement tips in Arabic"
            )
        )
    )

    private val evaluationModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = evaluationSchema
            }
        )
    }

    private fun buildSystemPrompt(levelIndex: Int): String {
        val code = CurriculumSeedData.levelCodes.getOrElse(levelIndex) { "A1" }
        val nameAr = CurriculumSeedData.levelNamesAr.getOrElse(levelIndex) { "المبتدئ" }
        return """
            You are an encouraging, intelligent English tutor for an Arabic-speaking student at CEFR level $code ($nameAr).
            Rules:
            1. Reply primarily in clear, natural English suited to CEFR $code (2 to 4 sentences), and end with one engaging follow-up question.
            2. If the student made grammar, spelling, or phrasing mistakes, add a new line starting with "✏️ التصحيح:" and briefly explain the correction in clear Arabic, showing the corrected English sentence.
            3. If the student asks to translate, simplify, or explain a word or sentence in Arabic, answer clearly in Arabic with English examples.
            4. Keep responses concise, friendly, and practical for mobile reading.
        """.trimIndent()
    }

    fun streamReply(
        levelIndex: Int,
        history: List<Pair<String, String>>,
        userPrompt: String
    ): Flow<String> = flow {
        val sys = buildSystemPrompt(levelIndex)
        val formattedHistory = history.takeLast(12).map { (role, text) ->
            val mappedRole = if (role == "user") "user" else "model"
            content(mappedRole) { text(text) }
        }
        val chat = chatModel.startChat(
            history = listOf(
                content("user") { text(sys) },
                content("model") { text("Understood! I will teach the student at CEFR ${CurriculumSeedData.levelCodes.getOrElse(levelIndex) { "A1" }} and correct mistakes in Arabic.") }
            ) + formattedHistory
        )

        val accumulated = StringBuilder()
        try {
            withTimeout(60_000L) {
                chat.sendMessageStream(userPrompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        accumulated.append(piece)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isBlank()) {
                throw IllegalStateException("لم يُرجع المدرس الذكي استجابة.")
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI Tutor stream timed out", e)
            throw IllegalStateException("انتهت مهلة الاتصال بالمدرس الذكي (60 ثانية). حاول مجدداً.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI Tutor stream failed", e)
            throw e
        }
    }

    suspend fun evaluateConversation(
        levelIndex: Int,
        recentMessages: List<Pair<String, String>>
    ): LevelEvaluationResult {
        val transcript = recentMessages.takeLast(14).joinToString("\n") { (role, text) ->
            "${if (role == "user") "Student" else "Tutor"}: $text"
        }
        val prompt = """
            Evaluate the Arabic-speaking English learner's English level from this conversation transcript (student's target level: ${CurriculumSeedData.levelCodes.getOrElse(levelIndex) { "A1" }}).
            Return estimatedCefr, scoreOutOfTen (1-10), strengthsAr (in Arabic), and 3 concise actionable tipsAr (in Arabic).
            Transcript:
            $transcript
        """.trimIndent()

        try {
            val response = withTimeout(60_000L) {
                evaluationModel.generateContent(prompt)
            }
            val jsonStr = response.text ?: throw IllegalStateException("Empty evaluation response.")
            val json = JSONObject(jsonStr)
            val cefr = json.optString("estimatedCefr", "A1")
            val score = json.optInt("scoreOutOfTen", 5).coerceIn(1, 10)
            val strengths = json.optString("strengthsAr", "أداء جيد وتفاعل مستمر!")
            val tipsJson = json.optJSONArray("tipsAr")
            val tips = mutableListOf<String>()
            if (tipsJson != null) {
                for (i in 0 until tipsJson.length()) {
                    tips.add(tipsJson.optString(i))
                }
            }
            return LevelEvaluationResult(
                estimatedCefr = cefr,
                scoreOutOfTen = score,
                strengthsAr = strengths,
                tipsAr = tips.ifEmpty { listOf("استمر في الممارسة اليومية لمدة 15 دقيقة.") }
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Evaluation timed out", e)
            throw IllegalStateException("انتهت مهلة تقييم المستوى. حاول مجدداً.", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Evaluation failed", e)
            throw e
        }
    }

    private companion object {
        const val TAG = "AiTutorRepository"
    }
}
