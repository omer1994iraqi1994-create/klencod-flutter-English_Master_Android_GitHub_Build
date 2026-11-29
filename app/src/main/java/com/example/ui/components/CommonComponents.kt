package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.local.CurriculumSeedData
import com.example.ui.QuizQuestion
import com.example.ui.theme.EnglishFontFamily
import com.example.ui.theme.SuccessGreen

fun sectionArabicTitle(sectionId: String): String = when (sectionId) {
    "letters" -> "الحروف الإنجليزية والنطق"
    "words" -> "الكلمات والترجمة"
    "conv" -> "المحادثات اليومية"
    "gram" -> "قواعد اللغة Grammar"
    "listen" -> "تدريب الاستماع"
    "speak" -> "تدريب التحدث"
    "read" -> "القراءة والفهم"
    "write" -> "الكتابة والترجمة"
    "story" -> "قصص قصيرة"
    "test" -> "اختبار المستوى"
    "daily" -> "تحدي اليوم"
    "weekly" -> "الاختبار الأسبوعي"
    "review" -> "مراجعة كلماتي"
    "tutor" -> "المدرس الذكي"
    "placement" -> "تحديد المستوى"
    else -> "الدرس"
}

@Composable
fun EnglishTextBlock(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.titleMedium,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    textAlign: TextAlign = TextAlign.Start
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = text,
            modifier = modifier,
            style = style.copy(fontFamily = EnglishFontFamily),
            color = color,
            textAlign = textAlign
        )
    }
}

@Composable
fun SpeakButtonsRow(
    onSpeakNormal: () -> Unit,
    onSpeakSlow: (() -> Unit)? = null,
    testTagPrefix: String = "speak"
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        IconButton(
            onClick = onSpeakNormal,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("${testTagPrefix}_normal")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = "استماع للنطق",
                tint = MaterialTheme.colorScheme.primary
            )
        }
        if (onSpeakSlow != null) {
            IconButton(
                onClick = onSpeakSlow,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("${testTagPrefix}_slow")
            ) {
                Icon(
                    imageVector = Icons.Filled.SlowMotionVideo,
                    contentDescription = "استماع بطيء",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
fun CefrLevelSelectorRow(
    selectedLevel: Int,
    onSelectLevel: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(CurriculumSeedData.levelCodes) { index, code ->
            val selected = index == selectedLevel
            FilterChip(
                selected = selected,
                onClick = { onSelectLevel(index) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("level_chip_$code"),
                label = {
                    Text(
                        text = "$code · ${CurriculumSeedData.levelNamesAr[index]}",
                        style = MaterialTheme.typography.labelLarge
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionTopBar(
    title: String,
    onBack: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        navigationIcon = {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "رجوع"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
fun InteractiveQuizView(
    title: String,
    questions: List<QuizQuestion>,
    onSpeak: (String, Float) -> Unit,
    onFinished: (correctCount: Int, totalCount: Int, answersByLevel: Map<Int, Pair<Int, Int>>) -> Unit,
    onBack: () -> Unit
) {
    if (questions.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("لا توجد أسئلة متاحة حالياً.", style = MaterialTheme.typography.titleMedium)
                Button(onClick = onBack) { Text("رجوع") }
            }
        }
        return
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    val levelStats = remember { mutableMapOf<Int, Pair<Int, Int>>() }

    if (finished) {
        val percent = ((correctCount.toFloat() / questions.size) * 100).toInt()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(60.dp)
                    )
                    Text(
                        text = "أحسنت! انتهى $title",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "نتيجتك: $correctCount من ${questions.size} ($percent%)",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LinearProgressIndicator(
                        progress = { percent / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    Button(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("quiz_done_button")
                    ) {
                        Text("العودة إلى الدروس")
                    }
                }
            }
        }
        return
    }

    val question = questions[currentIndex]
    LaunchedEffect(currentIndex) {
        if (question.speakText != null) {
            onSpeak(question.speakText, 0.85f)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$title · سؤال ${currentIndex + 1} من ${questions.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (question.speakText != null) {
                    SpeakButtonsRow(
                        onSpeakNormal = { onSpeak(question.speakText, 0.9f) },
                        onSpeakSlow = { onSpeak(question.speakText, 0.65f) },
                        testTagPrefix = "quiz_audio"
                    )
                }
            }

            LinearProgressIndicator(
                progress = { (currentIndex + 1).toFloat() / questions.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(8.dp))
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    if (question.isEnglishPrompt) {
                        EnglishTextBlock(
                            text = question.prompt,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    } else {
                        Text(
                            text = question.prompt,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            question.options.forEachIndexed { idx, optText ->
                val isAnswered = selectedOption != null
                val isSelected = selectedOption == idx
                val isCorrect = idx == question.correctIndex
                val containerColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.surface
                    isCorrect -> SuccessGreen.copy(alpha = 0.14f)
                    isSelected -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                    else -> MaterialTheme.colorScheme.surface
                }
                val borderColor = when {
                    !isAnswered -> MaterialTheme.colorScheme.outline
                    isCorrect -> SuccessGreen
                    isSelected -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                }

                Card(
                    onClick = {
                        if (selectedOption == null) {
                            selectedOption = idx
                            val prev = levelStats[question.levelIndex] ?: (0 to 0)
                            val right = if (idx == question.correctIndex) 1 else 0
                            levelStats[question.levelIndex] = (prev.first + right) to (prev.second + 1)
                            if (idx == question.correctIndex) {
                                correctCount++
                            }
                        }
                    },
                    enabled = !isAnswered,
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("quiz_option_$idx"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = containerColor),
                    border = BorderStroke(1.5.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (question.isEnglishOptions) {
                            EnglishTextBlock(
                                text = optText,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium
                            )
                        } else {
                            Text(
                                text = optText,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        if (isAnswered && isCorrect) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "إجابة صحيحة", tint = SuccessGreen)
                        } else if (isAnswered && isSelected) {
                            Icon(Icons.Filled.Close, contentDescription = "إجابة خاطئة", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            AnimatedVisibility(visible = selectedOption != null) {
                val wasRight = selectedOption == question.correctIndex
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (wasRight) SuccessGreen.copy(alpha = 0.12f)
                        else MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (wasRight) "✅ إجابة صحيحة!" else "❌ إجابة غير صحيحة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (wasRight) SuccessGreen else MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = question.explanationAr,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(
                            onClick = {
                                if (currentIndex + 1 >= questions.size) {
                                    finished = true
                                    onFinished(correctCount, questions.size, levelStats)
                                } else {
                                    currentIndex++
                                    selectedOption = null
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("quiz_next_button")
                        ) {
                            Text(if (currentIndex + 1 >= questions.size) "عرض النتيجة" else "السؤال التالي")
                        }
                    }
                }
            }
        }
    }
}
