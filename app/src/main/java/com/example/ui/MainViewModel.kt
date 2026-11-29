package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.AiTutorRepository
import com.example.data.firebase.LearnedWord
import com.example.data.firebase.LessonCompletion
import com.example.data.firebase.LevelEvaluationResult
import com.example.data.firebase.ProgressRepository
import com.example.data.firebase.TutorMessage
import com.example.data.firebase.UserProgress
import com.example.data.local.ConversationEntity
import com.example.data.local.CurriculumDao
import com.example.data.local.CurriculumSeedData
import com.example.data.local.GrammarEntity
import com.example.data.local.ReadingEntity
import com.example.data.local.StoryEntity
import com.example.data.local.VocabEntity
import com.example.data.local.WritingPromptEntity
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DashboardSnapshot(
    val progress: UserProgress,
    val completions: List<LessonCompletion>,
    val learnedWords: List<LearnedWord>
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val progressRepo: ProgressRepository,
    private val aiTutorRepo: AiTutorRepository,
    private val curriculumDao: CurriculumDao,
    private val currentUserId: String,
    private val userDisplayName: String
) : ViewModel() {

    private val _selectedLevel = MutableStateFlow(0)
    val selectedLevel: StateFlow<Int> = _selectedLevel.asStateFlow()

    private val _actionError = MutableStateFlow<String?>(null)
    val actionError: StateFlow<String?> = _actionError.asStateFlow()

    private val _aiStreamState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val aiStreamState: StateFlow<AiStreamState> = _aiStreamState.asStateFlow()

    private val _evaluationState = MutableStateFlow<UiState<LevelEvaluationResult>?>(null)
    val evaluationState: StateFlow<UiState<LevelEvaluationResult>?> = _evaluationState.asStateFlow()

    init {
        viewModelScope.launch {
            val res = progressRepo.ensureUserProfile(userDisplayName)
            if (res.isFailure) {
                _actionError.value = res.exceptionOrNull()?.localizedMessage ?: "تعذر تهيئة ملف الطالب."
            }
        }
    }

    val dashboardState: StateFlow<UiState<DashboardSnapshot>> = combine(
        progressRepo.observeUserProgress(currentUserId),
        progressRepo.observeLessonCompletions(currentUserId),
        progressRepo.observeLearnedWords(currentUserId)
    ) { progress, completions, words ->
        val safeProgress = progress ?: UserProgress(
            userId = currentUserId,
            displayName = userDisplayName.ifBlank { "طالب إنجليزي" }
        )
        DashboardSnapshot(
            progress = safeProgress,
            completions = completions,
            learnedWords = words
        )
    }
        .map<DashboardSnapshot, UiState<DashboardSnapshot>> { snapshot ->
            UiState.Success(snapshot)
        }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing dashboard state", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "تعذر تحميل بيانات التقدم."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UiState.Loading
        )

    val tutorMessagesState: StateFlow<UiState<List<TutorMessage>>> =
        progressRepo.observeTutorMessages(currentUserId)
            .map<List<TutorMessage>, UiState<List<TutorMessage>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing tutor messages", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: "تعذر تحميل المحادثات."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000L),
                initialValue = UiState.Loading
            )

    val currentVocab: StateFlow<List<VocabEntity>> = _selectedLevel
        .flatMapLatest { curriculumDao.observeVocabByLevel(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val allVocab: StateFlow<List<VocabEntity>> = curriculumDao.observeAllVocab()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val currentGrammar: StateFlow<List<GrammarEntity>> = _selectedLevel
        .flatMapLatest { curriculumDao.observeGrammarByLevel(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val currentConversations: StateFlow<List<ConversationEntity>> = _selectedLevel
        .flatMapLatest { curriculumDao.observeConversationByLevel(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val currentReadings: StateFlow<List<ReadingEntity>> = _selectedLevel
        .flatMapLatest { curriculumDao.observeReadingByLevel(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val allStories: StateFlow<List<StoryEntity>> = curriculumDao.observeAllStories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    val currentWritingPrompts: StateFlow<List<WritingPromptEntity>> = _selectedLevel
        .flatMapLatest { curriculumDao.observeWritingByLevel(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), emptyList())

    fun selectLevel(levelIndex: Int) {
        val bounded = levelIndex.coerceIn(0, 5)
        _selectedLevel.value = bounded
        viewModelScope.launch {
            progressRepo.updateCurrentLevel(bounded, markPlacement = false)
        }
    }

    fun applyPlacementLevel(levelIndex: Int, xpEarned: Int) {
        val bounded = levelIndex.coerceIn(0, 5)
        _selectedLevel.value = bounded
        viewModelScope.launch {
            progressRepo.updateCurrentLevel(bounded, markPlacement = true)
            progressRepo.recordLessonActivity(
                levelIndex = bounded,
                sectionId = "placement",
                scorePercent = 100,
                xpEarned = xpEarned
            )
        }
    }

    fun recordCompletion(
        sectionId: String,
        scorePercent: Int,
        xpEarned: Int,
        isDailyChallenge: Boolean = false,
        isWeeklyQuiz: Boolean = false
    ) {
        val level = _selectedLevel.value
        viewModelScope.launch {
            val res = progressRepo.recordLessonActivity(
                levelIndex = level,
                sectionId = sectionId,
                scorePercent = scorePercent,
                xpEarned = xpEarned,
                isDailyChallenge = isDailyChallenge,
                isWeeklyQuiz = isWeeklyQuiz
            )
            if (res.isFailure) {
                _actionError.value = res.exceptionOrNull()?.localizedMessage ?: "تعذر حفظ التقدم."
            }
        }
    }

    fun markWordLearned(vocab: VocabEntity, incrementReview: Boolean = false, mastered: Boolean = false) {
        viewModelScope.launch {
            val res = progressRepo.saveLearnedWord(
                word = vocab.word,
                translation = vocab.arabicTranslation,
                levelIndex = vocab.levelIndex,
                incrementReview = incrementReview,
                mastered = mastered
            )
            if (res.isFailure) {
                _actionError.value = res.exceptionOrNull()?.localizedMessage ?: "تعذر حفظ الكلمة."
            }
        }
    }

    fun markLearnedWordReviewed(word: LearnedWord, mastered: Boolean) {
        viewModelScope.launch {
            val res = progressRepo.saveLearnedWord(
                word = word.word,
                translation = word.translation,
                levelIndex = word.levelIndex.toInt(),
                incrementReview = true,
                mastered = mastered
            )
            if (res.isFailure) {
                _actionError.value = res.exceptionOrNull()?.localizedMessage ?: "تعذر تحديث المراجعة."
            }
        }
    }

    fun sendTutorPrompt(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty() || _aiStreamState.value is AiStreamState.Streaming) return
        val level = _selectedLevel.value
        val existingMessages = (tutorMessagesState.value as? UiState.Success)?.data.orEmpty()
        val historyPairs = existingMessages.map { it.role to it.content }

        viewModelScope.launch {
            val saveUser = progressRepo.saveTutorMessage("user", prompt, level)
            if (saveUser.isFailure) {
                _aiStreamState.value = AiStreamState.Error("تعذر حفظ رسالتك في قاعدة البيانات.")
                return@launch
            }
            _aiStreamState.value = AiStreamState.Streaming("")
            var latestReply = ""
            try {
                aiTutorRepo.streamReply(level, historyPairs, prompt).collect { partial ->
                    latestReply = partial
                    _aiStreamState.value = AiStreamState.Streaming(partial)
                }
                if (latestReply.isNotBlank()) {
                    progressRepo.saveTutorMessage("assistant", latestReply, level)
                    progressRepo.recordLessonActivity(
                        levelIndex = level,
                        sectionId = "tutor",
                        scorePercent = 100,
                        xpEarned = 5
                    )
                }
                _aiStreamState.value = AiStreamState.Idle
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "sendTutorPrompt failed", e)
                _aiStreamState.value = AiStreamState.Error(
                    e.localizedMessage ?: "حدث خطأ أثناء الاتصال بالمدرس الذكي."
                )
            }
        }
    }

    fun evaluateMyLevelWithAi() {
        val messages = (tutorMessagesState.value as? UiState.Success)?.data.orEmpty()
        if (messages.isEmpty()) {
            _evaluationState.value = UiState.Error("أرسل رسالة واحدة على الأقل للمدرس الذكي أولاً لتقييم مستواك.")
            return
        }
        val level = _selectedLevel.value
        viewModelScope.launch {
            _evaluationState.value = UiState.Loading
            try {
                val result = aiTutorRepo.evaluateConversation(
                    levelIndex = level,
                    recentMessages = messages.map { it.role to it.content }
                )
                _evaluationState.value = UiState.Success(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "evaluateMyLevelWithAi failed", e)
                _evaluationState.value = UiState.Error(
                    e.localizedMessage ?: "تعذر تقييم مستوى المحادثة حالياً."
                )
            }
        }
    }

    fun dismissEvaluation() {
        _evaluationState.value = null
    }

    fun clearError() {
        _actionError.value = null
        if (_aiStreamState.value is AiStreamState.Error) {
            _aiStreamState.value = AiStreamState.Idle
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            val res = progressRepo.resetUserProgress(userDisplayName)
            if (res.isFailure) {
                _actionError.value = res.exceptionOrNull()?.localizedMessage ?: "تعذر إعادة ضبط التقدم."
            } else {
                _selectedLevel.value = 0
            }
        }
    }

    fun todayIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun buildVocabQuiz(vocabList: List<VocabEntity>, listeningMode: Boolean, count: Int = 6): List<QuizQuestion> {
        if (vocabList.size < 4) return emptyList()
        return vocabList.shuffled().take(count).map { item ->
            val distractors = vocabList.filter { it.id != item.id }.shuffled().take(3).map { it.arabicTranslation }
            val options = (distractors + item.arabicTranslation).shuffled()
            QuizQuestion(
                prompt = if (listeningMode) "استمع للكلمة ثم اختر معناها الصحيح:" else "ما معنى كلمة (${item.word})؟",
                isEnglishPrompt = false,
                speakText = item.word,
                options = options,
                isEnglishOptions = false,
                correctIndex = options.indexOf(item.arabicTranslation),
                explanationAr = "${item.word} (${item.arabicPronunciation}) تعني: ${item.arabicTranslation}",
                levelIndex = item.levelIndex
            )
        }
    }

    fun buildPlacementQuiz(allWords: List<VocabEntity>): List<QuizQuestion> {
        val grouped = allWords.groupBy { it.levelIndex }
        val result = mutableListOf<QuizQuestion>()
        for (lvl in 0..5) {
            val levelWords = grouped[lvl].orEmpty()
            val pool = if (levelWords.size >= 4) levelWords else allWords
            levelWords.shuffled().take(2).forEach { item ->
                val distractors = pool.filter { it.word != item.word }.shuffled().take(3).map { it.arabicTranslation }
                val options = (distractors + item.arabicTranslation).shuffled()
                result.add(
                    QuizQuestion(
                        prompt = "اختر الترجمة الصحيحة: ${item.word}",
                        isEnglishPrompt = false,
                        speakText = item.word,
                        options = options,
                        isEnglishOptions = false,
                        correctIndex = options.indexOf(item.arabicTranslation),
                        explanationAr = "${item.word} = ${item.arabicTranslation} (مستوى ${CurriculumSeedData.levelCodes[lvl]})",
                        levelIndex = lvl
                    )
                )
            }
        }
        return result
    }

    fun parseGrammarQuestions(lesson: GrammarEntity): List<QuizQuestion> {
        if (lesson.questionsSerialized.isBlank()) return emptyList()
        return lesson.questionsSerialized.split(";;").mapNotNull { block ->
            val parts = block.split("|")
            if (parts.size < 4) null
            else {
                val opts = parts[1].split(",")
                val idx = parts[2].toIntOrNull() ?: 0
                QuizQuestion(
                    prompt = parts[0],
                    isEnglishPrompt = true,
                    options = opts,
                    isEnglishOptions = true,
                    correctIndex = idx.coerceIn(0, (opts.size - 1).coerceAtLeast(0)),
                    explanationAr = parts[3],
                    levelIndex = lesson.levelIndex
                )
            }
        }
    }

    private companion object {
        const val TAG = "MainViewModel"
    }
}
