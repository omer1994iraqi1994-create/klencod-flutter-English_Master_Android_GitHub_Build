package com.example.ui

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data class Streaming(val partialText: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

data class QuizQuestion(
    val prompt: String,
    val isEnglishPrompt: Boolean = false,
    val speakText: String? = null,
    val options: List<String>,
    val isEnglishOptions: Boolean = false,
    val correctIndex: Int,
    val explanationAr: String,
    val levelIndex: Int = 0
)

data class GrammarQuestionParsed(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanationAr: String
)
