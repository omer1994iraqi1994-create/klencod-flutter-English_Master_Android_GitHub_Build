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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CurriculumSeedData
import com.example.ui.DashboardSnapshot

private data class AchievementBadge(
    val emoji: String,
    val title: String,
    val conditionText: String,
    val unlocked: Boolean
)

@Composable
fun ProgressScreen(
    snapshot: DashboardSnapshot,
    onResetProgress: () -> Unit,
    onSignOut: () -> Unit
) {
    var showResetConfirm by remember { mutableStateOf(false) }

    val progress = snapshot.progress
    val totalCompleted = snapshot.completions.size
    val userLevelNum = (progress.xp / 100L).toInt() + 1

    val levelPercents = (0..5).map { lvl ->
        val doneCount = snapshot.completions.count { it.levelIndex.toInt() == lvl }
        ((doneCount.toFloat() / 10f) * 100f).toInt().coerceIn(0, 100)
    }

    val badges = listOf(
        AchievementBadge("🌱", "البداية القوية", "إكمال أول درس", totalCompleted >= 1),
        AchievementBadge("🔥", "انطلاقة متواصلة", "3 أيام متتالية", progress.streakDays >= 3),
        AchievementBadge("⭐", "نجم النقاط", "جمع 100 نقطة", progress.xp >= 100),
        AchievementBadge("💎", "متعلم متفوق", "جمع 500 نقطة", progress.xp >= 500),
        AchievementBadge("📚", "مثابر", "إكمال 10 دروس", totalCompleted >= 10),
        AchievementBadge("🗣️", "حصيلة لغوية", "حفظ 10 كلمات", snapshot.learnedWords.size >= 10),
        AchievementBadge("🎯", "تحديد المسار", "إتمام اختبار المستوى", progress.placementCompleted),
        AchievementBadge("🏅", "إتقان مستوى", "إتمام 100% من مستوى", levelPercents.any { it >= 100 })
    )

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("إعادة ضبط التقدم") },
            text = { Text("هل أنت متأكد من مسح جميع النقاط والدروس المكتملة والبدء من جديد؟") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("نعم، إعادة ضبط")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("إلغاء") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(
                modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("إنجازاتي وتقدمي", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)

                // Summary Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(18.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SummaryStat(icon = Icons.Filled.Star, value = "${progress.xp}", label = "نقطة")
                        SummaryStat(icon = Icons.Filled.EmojiEvents, value = "المستوى $userLevelNum", label = "رتبتك")
                        SummaryStat(icon = Icons.Filled.LocalFireDepartment, value = "${progress.streakDays} يوم", label = "السلسلة")
                    }
                }

                // CEFR Level Progress Breakdown
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("التقدم في مستويات CEFR", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        CurriculumSeedData.levelCodes.forEachIndexed { idx, code ->
                            val pct = levelPercents[idx]
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("$code · ${CurriculumSeedData.levelNamesAr[idx]}", style = MaterialTheme.typography.bodyMedium)
                                    Text("$pct%", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                LinearProgressIndicator(
                                    progress = { pct / 100f },
                                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(8.dp))
                                )
                            }
                        }
                    }
                }

                // Badges Grid
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("شارات الإنجاز", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        badges.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { badge ->
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .alpha(if (badge.unlocked) 1f else 0.45f),
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (badge.unlocked) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(badge.emoji, fontSize = 28.sp)
                                            Text(badge.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text(badge.conditionText, style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Account & Reset Actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.weight(1f).height(48.dp).testTag("reset_progress_button")
                    ) {
                        Icon(Icons.Filled.RestartAlt, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("إعادة ضبط")
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier.weight(1f).height(48.dp).testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("خروج")
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStat(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
