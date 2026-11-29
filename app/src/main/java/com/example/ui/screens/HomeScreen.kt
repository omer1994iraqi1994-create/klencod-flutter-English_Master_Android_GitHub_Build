package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CurriculumSeedData
import com.example.data.local.VocabEntity
import com.example.ui.DashboardSnapshot
import com.example.ui.components.CefrLevelSelectorRow
import com.example.ui.components.EnglishTextBlock
import com.example.ui.components.SpeakButtonsRow
import com.example.ui.components.sectionArabicTitle
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.ThemeMode
import java.util.Calendar

@Composable
fun HomeScreen(
    snapshot: DashboardSnapshot,
    selectedLevel: Int,
    levelVocab: List<VocabEntity>,
    themeMode: ThemeMode,
    todayIso: String,
    onToggleTheme: () -> Unit,
    onSelectLevel: (Int) -> Unit,
    onStartLearning: () -> Unit,
    onContinueLastLesson: (String) -> Unit,
    onOpenTutor: () -> Unit,
    onOpenPlacement: () -> Unit,
    onOpenDailyChallenge: () -> Unit,
    onOpenReview: () -> Unit,
    onSpeak: (String, Float) -> Unit
) {
    val progress = snapshot.progress
    val levelCode = CurriculumSeedData.levelCodes.getOrElse(selectedLevel) { "A1" }
    val levelName = CurriculumSeedData.levelNamesAr.getOrElse(selectedLevel) { "المبتدئ" }

    val completedInLevel = snapshot.completions.count { it.levelIndex.toInt() == selectedLevel }
    val levelPercent = ((completedInLevel.toFloat() / 10f) * 100f).toInt().coerceIn(0, 100)
    val userLevelNum = (progress.xp / 100L).toInt() + 1
    val dailyDoneToday = progress.dailyChallengeDone && progress.dailyChallengeDate == todayIso

    val daySeed = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    val wordsOfToday = if (levelVocab.isNotEmpty()) {
        List(minOf(3, levelVocab.size)) { offset ->
            levelVocab[(daySeed + offset) % levelVocab.size]
        }.distinctBy { it.id }
    } else {
        emptyList()
    }

    val lastSection = progress.lastSection.ifBlank { "letters" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header with Greeting & Theme Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مرحباً ${progress.displayName} 👋",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "مسارك الذكي لإتقان اللغة الإنجليزية",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .testTag("theme_toggle_button")
                    ) {
                        Icon(
                            imageVector = if (themeMode == ThemeMode.DARK) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "تبديل الوضع الليلي والنهاري",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // CEFR Level Selector
        item {
            CefrLevelSelectorRow(
                selectedLevel = selectedLevel,
                onSelectLevel = onSelectLevel
            )
            Spacer(Modifier.height(14.dp))
        }

        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Progress Hero Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f)
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "نسبة تقدمك في $levelCode ($levelName)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "$completedInLevel من 10 أقسام مكتملة",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "$levelPercent%",
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            LinearProgressIndicator(
                                progress = { levelPercent / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatBadge(
                                    icon = Icons.Filled.LocalFireDepartment,
                                    label = "${progress.streakDays} يوم متتالي",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.weight(1f)
                                )
                                StatBadge(
                                    icon = Icons.Filled.Star,
                                    label = "${progress.xp} نقطة · م$userLevelNum",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Primary Actions: Start Learning & Continue Last Lesson
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onStartLearning,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("start_learning_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("ابدأ التعلم", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { onContinueLastLesson(lastSection) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("continue_lesson_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (progress.lastSection.isBlank()) "الحروف" else "أكمل: ${sectionArabicTitle(lastSection)}",
                            maxLines = 1
                        )
                    }
                }

                // Quick Grid: Tutor, Placement, Daily Challenge, Review
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeQuickTile(
                        icon = Icons.Filled.AutoAwesome,
                        title = "محادثة اليوم",
                        subtitle = "تحدث مع المدرس الذكي",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = onOpenTutor,
                        modifier = Modifier.weight(1f).testTag("home_tutor_tile")
                    )
                    HomeQuickTile(
                        icon = Icons.Filled.Quiz,
                        title = "اختبر مستواك",
                        subtitle = if (progress.placementCompleted) "إعادة التقييم" else "تحديد A1–C2",
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        onClick = onOpenPlacement,
                        modifier = Modifier.weight(1f).testTag("home_placement_tile")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HomeQuickTile(
                        icon = if (dailyDoneToday) Icons.Filled.CheckCircle else Icons.Filled.Bolt,
                        title = "تحدي اليوم",
                        subtitle = if (dailyDoneToday) "مكتمل اليوم ✅" else "+25 نقطة سريعة",
                        containerColor = if (dailyDoneToday) SuccessGreen.copy(alpha = 0.14f)
                        else MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = if (dailyDoneToday) SuccessGreen
                        else MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = onOpenDailyChallenge,
                        modifier = Modifier.weight(1f).testTag("home_daily_tile")
                    )
                    HomeQuickTile(
                        icon = Icons.Filled.Replay,
                        title = "مراجعة كلماتي",
                        subtitle = "${snapshot.learnedWords.size} كلمة محفوظة",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        onClick = onOpenReview,
                        modifier = Modifier.weight(1f).testTag("home_review_tile")
                    )
                }

                // Words of Today
                Text(
                    text = "كلمات اليوم ($levelCode)",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                wordsOfToday.forEach { word ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(text = word.emoji, fontSize = 32.sp)
                            Column(modifier = Modifier.weight(1f)) {
                                EnglishTextBlock(
                                    text = word.word,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "${word.arabicTranslation} · (${word.arabicPronunciation})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            SpeakButtonsRow(
                                onSpeakNormal = { onSpeak(word.word, 0.9f) },
                                onSpeakSlow = { onSpeak(word.word, 0.65f) },
                                testTagPrefix = "daily_word_${word.id}"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBadge(
    icon: ImageVector,
    label: String,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1
        )
    }
}

@Composable
private fun HomeQuickTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(26.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(color = contentColor.copy(alpha = 0.85f)),
                maxLines = 1
            )
        }
    }
}
