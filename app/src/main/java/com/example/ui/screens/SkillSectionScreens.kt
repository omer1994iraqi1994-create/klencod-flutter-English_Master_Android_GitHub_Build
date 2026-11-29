package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.audio.SpeechHelper
import com.example.data.firebase.LearnedWord
import com.example.data.local.ConversationEntity
import com.example.data.local.ReadingEntity
import com.example.data.local.StoryEntity
import com.example.data.local.WritingPromptEntity
import com.example.ui.QuizQuestion
import com.example.ui.components.EnglishTextBlock
import com.example.ui.components.InteractiveQuizView
import com.example.ui.components.SpeakButtonsRow
import com.example.ui.theme.SuccessGreen

@Composable
fun SpeakingSectionScreen(
    lines: List<ConversationEntity>,
    speechHelper: SpeechHelper,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val sentences = remember(lines) { lines.map { it.textEn }.ifEmpty { listOf("Hello, how are you today?") } }
    var idx by remember { mutableIntStateOf(0) }
    var isListening by remember { mutableStateOf(false) }
    var recognizedText by remember { mutableStateOf<String?>(null) }
    var accuracyPercent by remember { mutableStateOf<Int?>(null) }
    var statusError by remember { mutableStateOf<String?>(null) }
    var totalScoreSum by remember { mutableIntStateOf(0) }
    var attempts by remember { mutableIntStateOf(0) }

    val startVoiceCapture = {
        statusError = null
        speechHelper.startListening(
            onListeningChanged = { isListening = it },
            onResult = { spoken ->
                recognizedText = spoken
                val targetWords = sentences[idx].lowercase().replace(Regex("[^a-z ]"), "").split(" ").filter { it.isNotBlank() }
                val spokenWords = spoken.lowercase().replace(Regex("[^a-z ]"), "").split(" ").filter { it.isNotBlank() }
                val matched = targetWords.count { it in spokenWords }
                val pct = if (targetWords.isEmpty()) 100 else ((matched.toFloat() / targetWords.size) * 100).toInt()
                accuracyPercent = pct
                totalScoreSum += pct
                attempts++
            },
            onError = { msg -> statusError = msg }
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceCapture()
        } else {
            statusError = "تم رفض صلاحية الميكروفون. يمكنك الاستماع والترديد بصوت عالٍ ثم الانتقال للجملة التالية."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "جملة ${idx + 1} من ${sentences.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "استمع إلى الجملة ثم اضغط على زر التحدث وكررها بصوت واضح:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    EnglishTextBlock(
                        text = sentences[idx],
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    SpeakButtonsRow(
                        onSpeakNormal = { speechHelper.speak(sentences[idx], 0.9f) },
                        onSpeakSlow = { speechHelper.speak(sentences[idx], 0.65f) },
                        testTagPrefix = "speaking_listen"
                    )
                }
            }

            Button(
                onClick = {
                    val hasPermission = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasPermission) {
                        startVoiceCapture()
                    } else {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                enabled = !isListening,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("speaking_mic_button")
            ) {
                Icon(Icons.Filled.Mic, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isListening) "جاري الاستماع إليك..." else "🎤 اضغط وتحدث بالإنجليزية")
            }

            if (recognizedText != null && accuracyPercent != null) {
                val pct = accuracyPercent!!
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (pct >= 70) SuccessGreen.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (pct >= 70) "✅ نطق ممتاز! الدقة: $pct%" else "🔁 جيد، حاول مجدداً! الدقة: $pct%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        EnglishTextBlock(text = "ما سمعناه: ${recognizedText.orEmpty()}")
                    }
                }
            }

            if (statusError != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Text(
                        text = statusError.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    if (idx + 1 >= sentences.size) {
                        val avg = if (attempts > 0) (totalScoreSum / attempts).coerceIn(50, 100) else 85
                        onComplete(avg, 20)
                        onBack()
                    } else {
                        idx++
                        recognizedText = null
                        accuracyPercent = null
                        statusError = null
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("speaking_next_button")
            ) {
                Text(if (idx + 1 >= sentences.size) "إنهاء تدريب التحدث (+20 نقطة)" else "الجملة التالية")
            }
        }
    }
}

@Composable
fun ReadingSectionScreen(
    readings: List<ReadingEntity>,
    onSpeak: (String, Float) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    val passage = readings.firstOrNull()
    if (passage == null) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("لا توجد نصوص قراءة لهذا المستوى.")
            Button(onClick = onBack) { Text("رجوع") }
        }
        return
    }

    var showTranslation by remember { mutableStateOf(false) }
    var inQuiz by remember { mutableStateOf(false) }

    if (inQuiz) {
        val opts = passage.optionsCsv.split(",")
        val q = listOf(
            QuizQuestion(
                prompt = passage.questionAr,
                options = opts,
                correctIndex = passage.correctIndex.coerceIn(0, (opts.size - 1).coerceAtLeast(0)),
                explanationAr = passage.explanationAr
            )
        )
        InteractiveQuizView(
            title = "فهم المقروء",
            questions = q,
            onSpeak = onSpeak,
            onFinished = { ok, total, _ ->
                val pct = ((ok.toFloat() / total) * 100).toInt()
                onComplete(pct, 15 + ok * 5)
            },
            onBack = {
                inQuiz = false
                onBack()
            }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(passage.titleAr, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        SpeakButtonsRow(
                            onSpeakNormal = { onSpeak(passage.textEn, 0.88f) },
                            onSpeakSlow = { onSpeak(passage.textEn, 0.65f) },
                            testTagPrefix = "reading_audio"
                        )
                    }
                    EnglishTextBlock(text = passage.textEn, style = MaterialTheme.typography.bodyLarge)
                    TextButton(
                        onClick = { showTranslation = !showTranslation },
                        modifier = Modifier.testTag("reading_toggle_translation")
                    ) {
                        Icon(
                            imageVector = if (showTranslation) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(if (showTranslation) "إخفاء الترجمة العربية" else "عرض الترجمة العربية")
                    }
                    AnimatedVisibility(visible = showTranslation) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = passage.textAr,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { inQuiz = true },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("reading_start_quiz")
            ) {
                Text("أسئلة فهم المقروء")
            }
        }
    }
}

@Composable
fun WritingSectionScreen(
    prompts: List<WritingPromptEntity>,
    onSpeak: (String, Float) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    if (prompts.isEmpty()) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("لا توجد تمارين كتابة لهذا المستوى.")
            Button(onClick = onBack) { Text("رجوع") }
        }
        return
    }

    var idx by remember { mutableIntStateOf(0) }
    var answer by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(false) }
    var isCorrect by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    var correctCount by remember { mutableIntStateOf(0) }

    val item = prompts[idx]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "تمرين الكتابة ${idx + 1} من ${prompts.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("اكتب الجملة التالية باللغة الإنجليزية:", style = MaterialTheme.typography.bodyMedium)
                    Text(item.promptAr, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { showHint = !showHint }) {
                        Text(if (showHint) "إخفاء التلميح" else "عرض تلميح 💡")
                    }
                    AnimatedVisibility(visible = showHint) {
                        Text(item.hintAr, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
                    }
                }
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                OutlinedTextField(
                    value = answer,
                    onValueChange = { if (!checked) answer = it },
                    label = { Text("Write in English") },
                    singleLine = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("writing_input")
                )
            }

            if (!checked) {
                Button(
                    onClick = {
                        val normUser = answer.lowercase().replace(Regex("[^a-z ]"), " ").replace(Regex("\\s+"), " ").trim()
                        val normExpected = item.expectedEn.lowercase().replace(Regex("[^a-z ]"), " ").replace(Regex("\\s+"), " ").trim()
                        isCorrect = normUser == normExpected
                        if (isCorrect) correctCount++
                        checked = true
                        onSpeak(item.expectedEn, 0.9f)
                    },
                    enabled = answer.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("writing_check_button")
                ) {
                    Text("تحقق من الكتابة")
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isCorrect) SuccessGreen.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isCorrect) "✅ كتابة صحيحة وممتازة!" else "❌ الصياغة الصحيحة هي:",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            EnglishTextBlock(text = item.expectedEn, modifier = Modifier.weight(1f))
                            SpeakButtonsRow(onSpeakNormal = { onSpeak(item.expectedEn, 0.9f) }, testTagPrefix = "writing_ans")
                        }
                    }
                }
                Button(
                    onClick = {
                        if (idx + 1 >= prompts.size) {
                            val pct = ((correctCount.toFloat() / prompts.size) * 100).toInt()
                            onComplete(pct, 10 + correctCount * 8)
                            onBack()
                        } else {
                            idx++
                            answer = ""
                            checked = false
                            showHint = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("writing_next_button")
                ) {
                    Text(if (idx + 1 >= prompts.size) "إنهاء وحفظ النقاط" else "الجملة التالية")
                }
            }
        }
    }
}

@Composable
fun StoriesSectionScreen(
    stories: List<StoryEntity>,
    onSpeak: (String, Float) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    var expandedIds by remember { mutableStateOf(setOf<Int>()) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(stories, key = { it.id }) { story ->
            val showTr = story.id in expandedIds
            Card(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(story.titleAr, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            EnglishTextBlock(
                                text = story.titleEn,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        SpeakButtonsRow(
                            onSpeakNormal = { onSpeak(story.textEn, 0.88f) },
                            onSpeakSlow = { onSpeak(story.textEn, 0.65f) },
                            testTagPrefix = "story_${story.id}"
                        )
                    }
                    EnglishTextBlock(text = story.textEn, style = MaterialTheme.typography.bodyLarge)
                    TextButton(
                        onClick = {
                            expandedIds = if (showTr) expandedIds - story.id else expandedIds + story.id
                        }
                    ) {
                        Text(if (showTr) "إخفاء الترجمة والحكمة" else "عرض الترجمة العربية")
                    }
                    AnimatedVisibility(visible = showTr) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(story.textAr, style = MaterialTheme.typography.bodyLarge)
                                Text(
                                    text = "💡 العبرة: ${story.moralAr}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    onComplete(100, 15)
                    onBack()
                },
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().height(50.dp).testTag("stories_complete_button")
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("أتممت قراءة القصص (+15 نقطة)")
            }
        }
    }
}

@Composable
fun ReviewWordsScreen(
    learnedWords: List<LearnedWord>,
    onSpeak: (String, Float) -> Unit,
    onReviewWord: (LearnedWord, Boolean) -> Unit,
    onBack: () -> Unit
) {
    if (learnedWords.isEmpty()) {
        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            Text(
                text = "لا توجد كلمات محفوظة للمراجعة بعد",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "افتح قسم الكلمات واحفظ المفردات الجديدة لتظهر لك هنا للمراجعة المستمرة.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))
            Button(onClick = onBack) { Text("رجوع") }
        }
        return
    }

    var idx by remember { mutableIntStateOf(0) }
    var revealed by remember { mutableStateOf(false) }
    val safeIdx = idx.coerceIn(0, learnedWords.lastIndex)
    val word = learnedWords[safeIdx]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "بطاقة مراجعة ${safeIdx + 1} من ${learnedWords.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Card(
                onClick = { revealed = !revealed },
                modifier = Modifier.fillMaxWidth().testTag("review_flashcard"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EnglishTextBlock(
                        text = word.word,
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                    SpeakButtonsRow(
                        onSpeakNormal = { onSpeak(word.word, 0.9f) },
                        onSpeakSlow = { onSpeak(word.word, 0.65f) },
                        testTagPrefix = "review_word"
                    )
                    if (revealed) {
                        Text(
                            text = word.translation,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "عدد المراجعات: ${word.reviewCount}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "اضغط على البطاقة لإظهار المعنى بالعربية",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onReviewWord(word, false)
                        revealed = false
                        idx = (safeIdx + 1) % learnedWords.size
                    },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("review_again_button")
                ) {
                    Text("أحتاج مراجعة")
                }
                Button(
                    onClick = {
                        onReviewWord(word, true)
                        revealed = false
                        idx = (safeIdx + 1) % learnedWords.size
                    },
                    modifier = Modifier.weight(1f).height(50.dp).testTag("review_mastered_button")
                ) {
                    Text("أتقنتها ✅")
                }
            }
        }
    }
}
