package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.firebase.LearnedWord
import com.example.data.local.AlphabetItem
import com.example.data.local.ConversationEntity
import com.example.data.local.CurriculumSeedData
import com.example.data.local.GrammarEntity
import com.example.data.local.VocabEntity
import com.example.ui.QuizQuestion
import com.example.ui.components.EnglishTextBlock
import com.example.ui.components.InteractiveQuizView
import com.example.ui.components.SpeakButtonsRow
import com.example.ui.theme.SuccessGreen

@Composable
fun LettersSectionScreen(
    onSpeak: (String, Float) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    var selectedLetter by remember { mutableStateOf<AlphabetItem?>(CurriculumSeedData.alphabet.first()) }
    var inQuiz by remember { mutableStateOf(false) }

    if (inQuiz) {
        val quiz = remember {
            CurriculumSeedData.alphabet.shuffled().take(6).map { item ->
                val distractors = CurriculumSeedData.alphabet.filter { it.upper != item.upper }.shuffled().take(3)
                val opts = (distractors + item).shuffled()
                QuizQuestion(
                    prompt = "استمع للحرف ثم اختر الحرف الصحيح:",
                    speakText = "${item.upper}. ${item.exampleWord}",
                    options = opts.map { "${it.upper}${it.lower} — ${it.exampleWord}" },
                    isEnglishOptions = true,
                    correctIndex = opts.indexOf(item),
                    explanationAr = "الحرف ${item.upper} (${item.namePronunciationAr}) مثل كلمة ${item.exampleWord} (${item.exampleAr})."
                )
            }
        }
        InteractiveQuizView(
            title = "اختبار الحروف",
            questions = quiz,
            onSpeak = onSpeak,
            onFinished = { ok, total, _ ->
                val pct = ((ok.toFloat() / total) * 100).toInt()
                onComplete(pct, 15 + ok * 3)
            },
            onBack = {
                inQuiz = false
                onBack()
            }
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        selectedLetter?.let { letter ->
            item {
                Card(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(text = letter.emoji, fontSize = 38.sp)
                                Column {
                                    EnglishTextBlock(
                                        text = "${letter.upper}${letter.lower} · ${letter.exampleWord}",
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "النطق: (${letter.namePronunciationAr}) · ${letter.exampleAr}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            SpeakButtonsRow(
                                onSpeakNormal = { onSpeak("${letter.upper}. ${letter.exampleWord}", 0.85f) },
                                onSpeakSlow = { onSpeak("${letter.upper}. ${letter.exampleWord}", 0.65f) },
                                testTagPrefix = "letter_detail"
                            )
                        }
                        Text(
                            text = letter.soundHintAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }

        item {
            BoxWithConstraints(modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
                val cols = if (maxWidth > 520.dp) 5 else 3
                val rows = CurriculumSeedData.alphabet.chunked(cols)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            row.forEach { item ->
                                val isSelected = selectedLetter?.upper == item.upper
                                Card(
                                    onClick = {
                                        selectedLetter = item
                                        onSpeak("${item.upper}. ${item.exampleWord}", 0.85f)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("letter_tile_${item.upper}"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surface
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp, horizontal = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        EnglishTextBlock(
                                            text = "${item.upper}${item.lower}",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                            else MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "${item.emoji} ${item.exampleWord}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                            else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            repeat(cols - row.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { inQuiz = true },
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("letters_start_quiz")
                ) {
                    Text("اختبر حفظك للحروف")
                }
                OutlinedButton(
                    onClick = {
                        onComplete(100, 15)
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("letters_mark_done")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Spacer(Modifier.widthIn(min = 6.dp))
                    Text("أتممت درس الحروف (+15 نقطة)")
                }
            }
        }
    }
}

@Composable
fun WordsSectionScreen(
    levelIndex: Int,
    vocabList: List<VocabEntity>,
    learnedWords: List<LearnedWord>,
    buildQuiz: (List<VocabEntity>) -> List<QuizQuestion>,
    onSpeak: (String, Float) -> Unit,
    onSaveWord: (VocabEntity) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    var inQuiz by remember { mutableStateOf(false) }

    if (inQuiz) {
        val quiz = remember(vocabList) { buildQuiz(vocabList) }
        InteractiveQuizView(
            title = "تمرين الكلمات",
            questions = quiz,
            onSpeak = onSpeak,
            onFinished = { ok, total, _ ->
                vocabList.forEach(onSaveWord)
                val pct = if (total > 0) ((ok.toFloat() / total) * 100).toInt() else 100
                onComplete(pct, 10 + ok * 5)
            },
            onBack = {
                inQuiz = false
                onBack()
            }
        )
        return
    }

    val savedKeys = learnedWords.map { "${it.levelIndex}_${it.word.lowercase()}" }.toSet()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(vocabList, key = { it.id }) { word ->
            val isSaved = "${word.levelIndex}_${word.word.lowercase()}" in savedKeys
            Card(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = word.emoji, fontSize = 36.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            EnglishTextBlock(
                                text = word.word,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "${word.arabicTranslation} · النطق: (${word.arabicPronunciation})",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        SpeakButtonsRow(
                            onSpeakNormal = { onSpeak(word.word, 0.9f) },
                            onSpeakSlow = { onSpeak(word.word, 0.65f) },
                            testTagPrefix = "word_${word.id}"
                        )
                        IconButton(
                            onClick = { onSaveWord(word) },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("save_word_${word.id}")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Filled.BookmarkAdded else Icons.Filled.BookmarkBorder,
                                contentDescription = if (isSaved) "تم حفظ الكلمة" else "حفظ للمراجعة",
                                tint = if (isSaved) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                EnglishTextBlock(
                                    text = word.exampleEn,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = word.exampleAr,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            SpeakButtonsRow(
                                onSpeakNormal = { onSpeak(word.exampleEn, 0.9f) },
                                testTagPrefix = "word_ex_${word.id}"
                            )
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    vocabList.forEach(onSaveWord)
                    inQuiz = true
                },
                enabled = vocabList.size >= 4,
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("words_start_quiz")
            ) {
                Text("حفظ الكلمات وبدء التمرين التفاعلي (${CurriculumSeedData.levelCodes[levelIndex]})")
            }
        }
    }
}

@Composable
fun ConversationsSectionScreen(
    lines: List<ConversationEntity>,
    onSpeak: (String, Float) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    var inQuiz by remember { mutableStateOf(false) }

    if (inQuiz) {
        val quiz = remember(lines) {
            lines.map { line ->
                val others = lines.filter { it.id != line.id }.shuffled().take(2).map { it.textAr }
                val opts = (others + line.textAr).shuffled()
                QuizQuestion(
                    prompt = line.textEn,
                    isEnglishPrompt = true,
                    speakText = line.textEn,
                    options = opts,
                    correctIndex = opts.indexOf(line.textAr),
                    explanationAr = "الترجمة الصحيحة: ${line.textAr}"
                )
            }
        }
        InteractiveQuizView(
            title = "تمرين المحادثة",
            questions = quiz,
            onSpeak = onSpeak,
            onFinished = { ok, total, _ ->
                val pct = if (total > 0) ((ok.toFloat() / total) * 100).toInt() else 100
                onComplete(pct, 10 + ok * 5)
            },
            onBack = {
                inQuiz = false
                onBack()
            }
        )
        return
    }

    val topic = lines.firstOrNull()?.topicAr ?: "محادثة يومية"
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Card(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("موضوع المحادثة", style = MaterialTheme.typography.labelLarge)
                        Text(topic, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { onSpeak(lines.joinToString(". ") { it.textEn }, 0.88f) },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("conv_play_all")
                    ) {
                        Text("استماع للكل 🔊")
                    }
                }
            }
        }

        items(lines, key = { it.id }) { line ->
            val isEven = line.lineOrder % 2 == 0
            Card(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isEven) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                    else MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = line.speaker,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        EnglishTextBlock(
                            text = line.textEn,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = line.textAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    SpeakButtonsRow(
                        onSpeakNormal = { onSpeak(line.textEn, 0.9f) },
                        onSpeakSlow = { onSpeak(line.textEn, 0.65f) },
                        testTagPrefix = "conv_line_${line.id}"
                    )
                }
            }
        }

        item {
            Button(
                onClick = { inQuiz = true },
                enabled = lines.size >= 3,
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().height(52.dp).testTag("conv_start_quiz")
            ) {
                Text("اختبر فهمك للمحادثة")
            }
        }
    }
}

@Composable
fun GrammarSectionScreen(
    lessons: List<GrammarEntity>,
    parseQuestions: (GrammarEntity) -> List<QuizQuestion>,
    onSpeak: (String, Float) -> Unit,
    onComplete: (Int, Int) -> Unit,
    onBack: () -> Unit
) {
    var activeLessonQuiz by remember { mutableStateOf<GrammarEntity?>(null) }

    activeLessonQuiz?.let { lesson ->
        val questions = remember(lesson) { parseQuestions(lesson) }
        InteractiveQuizView(
            title = lesson.titleAr,
            questions = questions,
            onSpeak = onSpeak,
            onFinished = { ok, total, _ ->
                val pct = if (total > 0) ((ok.toFloat() / total) * 100).toInt() else 100
                onComplete(pct, 10 + ok * 8)
            },
            onBack = {
                activeLessonQuiz = null
                onBack()
            }
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(lessons, key = { it.id }) { lesson ->
            Card(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = lesson.titleAr,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = lesson.ruleFormula,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(12.dp),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = lesson.explanationAr,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "أمثلة عملية:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    lesson.examplesSerialized.split(";;").forEachIndexed { idx, ex ->
                        val parts = ex.split("|")
                        val en = parts.getOrNull(0).orEmpty()
                        val ar = parts.getOrNull(1).orEmpty()
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    EnglishTextBlock(text = en, style = MaterialTheme.typography.titleMedium)
                                    Text(text = ar, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                SpeakButtonsRow(
                                    onSpeakNormal = { onSpeak(en, 0.9f) },
                                    testTagPrefix = "gram_ex_${lesson.id}_$idx"
                                )
                            }
                        }
                    }
                    Button(
                        onClick = { activeLessonQuiz = lesson },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("gram_quiz_${lesson.id}")
                    ) {
                        Text("ابدأ تمرين القاعدة")
                    }
                }
            }
        }
    }
}
