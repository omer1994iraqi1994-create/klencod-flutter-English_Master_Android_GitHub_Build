package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CurriculumSeedData
import com.example.data.local.GrammarEntity
import com.example.data.local.VocabEntity
import com.example.ui.QuizQuestion
import com.example.ui.components.InteractiveQuizView

@Composable
fun TestHubScreen(
    initialMode: String,
    selectedLevel: Int,
    levelVocab: List<VocabEntity>,
    allVocab: List<VocabEntity>,
    levelGrammar: List<GrammarEntity>,
    buildVocabQuiz: (List<VocabEntity>, Boolean, Int) -> List<QuizQuestion>,
    buildPlacementQuiz: (List<VocabEntity>) -> List<QuizQuestion>,
    parseGrammarQuestions: (GrammarEntity) -> List<QuizQuestion>,
    onSpeak: (String, Float) -> Unit,
    onQuizCompleted: (mode: String, scorePercent: Int, xpEarned: Int) -> Unit,
    onPlacementCompleted: (recommendedLevel: Int, xpEarned: Int) -> Unit,
    onBack: () -> Unit
) {
    var activeMode by remember(initialMode) {
        mutableStateOf(if (initialMode == "hub") null else initialMode)
    }

    if (activeMode == null) {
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
                    text = "اختر نوع الاختبار",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                TestModeCard(
                    title = "تحدي اليوم السريع ⚡",
                    subtitle = "6 أسئلة متنوعة (مفردات + استماع + قواعد) لرفع سلسلتك اليومية",
                    icon = Icons.Filled.Bolt,
                    onClick = { activeMode = "daily" },
                    testTag = "test_mode_daily"
                )
                TestModeCard(
                    title = "الاختبار الأسبوعي الشامل 📅",
                    subtitle = "10 أسئلة شاملة لقياس إتقانك لمستوى ${CurriculumSeedData.levelCodes[selectedLevel]}",
                    icon = Icons.Filled.CalendarMonth,
                    onClick = { activeMode = "weekly" },
                    testTag = "test_mode_weekly"
                )
                TestModeCard(
                    title = "اختبار تحديد المستوى (A1–C2) 🎯",
                    subtitle = "اختبر مستواك الحقيقي من المبتدئ حتى الإتقان وسيتم ضبط مسارك تلقائياً",
                    icon = Icons.Filled.Quiz,
                    onClick = { activeMode = "place" },
                    testTag = "test_mode_place"
                )
            }
        }
        return
    }

    val mode = activeMode!!
    val questions = remember(mode, levelVocab, allVocab, levelGrammar) {
        when (mode) {
            "place" -> buildPlacementQuiz(allVocab)
            "daily" -> {
                val vocabQs = buildVocabQuiz(levelVocab, false, 3)
                val listenQs = buildVocabQuiz(levelVocab, true, 2)
                val gramQs = levelGrammar.flatMap(parseGrammarQuestions).take(1)
                (vocabQs + listenQs + gramQs).shuffled()
            }
            else -> {
                val vocabQs = buildVocabQuiz(levelVocab, false, 4)
                val listenQs = buildVocabQuiz(levelVocab, true, 3)
                val gramQs = levelGrammar.flatMap(parseGrammarQuestions).take(3)
                (vocabQs + listenQs + gramQs).shuffled()
            }
        }
    }

    val title = when (mode) {
        "place" -> "اختبار تحديد المستوى"
        "daily" -> "تحدي اليوم"
        else -> "الاختبار الأسبوعي (${CurriculumSeedData.levelCodes[selectedLevel]})"
    }

    InteractiveQuizView(
        title = title,
        questions = questions,
        onSpeak = onSpeak,
        onFinished = { ok, total, statsByLevel ->
            val pct = if (total > 0) ((ok.toFloat() / total) * 100).toInt() else 0
            if (mode == "place") {
                var recommended = 0
                for (lvl in 0..5) {
                    val (right, asked) = statsByLevel[lvl] ?: (0 to 0)
                    if (asked > 0 && right >= 1) {
                        recommended = lvl
                    } else {
                        break
                    }
                }
                onPlacementCompleted(recommended, 25 + ok * 3)
            } else {
                onQuizCompleted(mode, pct, 15 + ok * 5)
            }
        },
        onBack = {
            if (initialMode == "hub") {
                activeMode = null
            } else {
                onBack()
            }
        }
    )
}

@Composable
private fun TestModeCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag(testTag)
            ) {
                Text("بدء الاختبار")
            }
        }
    }
}
