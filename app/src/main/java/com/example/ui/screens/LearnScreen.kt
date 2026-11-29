package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.firebase.LessonCompletion
import com.example.data.local.CurriculumSeedData
import com.example.ui.components.CefrLevelSelectorRow
import com.example.ui.theme.SuccessGreen

private data class LearningSectionItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector
)

private val mainSections = listOf(
    LearningSectionItem("letters", "الحروف والنطق", "26 حرفاً مع الصوت", Icons.Filled.Abc),
    LearningSectionItem("words", "الكلمات والصور", "مفردات بالترجمة والنطق", Icons.Filled.Image),
    LearningSectionItem("conv", "المحادثات اليومية", "حوارات واقعية بالصوت", Icons.Filled.Forum),
    LearningSectionItem("gram", "قواعد اللغة", "شرح عربي وأمثلة عملية", Icons.Filled.School),
    LearningSectionItem("listen", "الاستماع", "اختبر فهمك السماعي", Icons.Filled.Headphones),
    LearningSectionItem("speak", "التحدث", "تدرّب على النطق الصحيح", Icons.Filled.Mic),
    LearningSectionItem("read", "القراءة", "نصوص متدرجة مع الترجمة", Icons.AutoMirrored.Filled.MenuBook),
    LearningSectionItem("write", "الكتابة", "اكتب جملاً وتدرّب", Icons.Filled.Create),
    LearningSectionItem("story", "قصص قصيرة", "قصص ممتعة ومترجمة", Icons.AutoMirrored.Filled.LibraryBooks),
    LearningSectionItem("test", "الاختبارات", "تحدي يومي وأسبوعي", Icons.Filled.Quiz)
)

@Composable
fun LearnScreen(
    selectedLevel: Int,
    completions: List<LessonCompletion>,
    onSelectLevel: (Int) -> Unit,
    onOpenSection: (String) -> Unit
) {
    val completedSet = completions
        .filter { it.levelIndex.toInt() == selectedLevel }
        .map { it.sectionId }
        .toSet()

    val levelCode = CurriculumSeedData.levelCodes.getOrElse(selectedLevel) { "A1" }
    val levelName = CurriculumSeedData.levelNamesAr.getOrElse(selectedLevel) { "المبتدئ" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "الأقسام التعليمية",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "المستوى المختار: $levelCode · $levelName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        item {
            CefrLevelSelectorRow(
                selectedLevel = selectedLevel,
                onSelectLevel = onSelectLevel
            )
            Spacer(Modifier.height(14.dp))
        }

        item {
            BoxWithConstraints(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                val columns = if (maxWidth > 540.dp) 3 else 2
                val rows = mainSections.chunked(columns)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { item ->
                                val isDone = item.id in completedSet
                                SectionCard(
                                    item = item,
                                    isDone = isDone,
                                    onClick = { onOpenSection(item.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("section_card_${item.id}")
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    item: LearningSectionItem,
    isDone: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                if (isDone) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "مكتمل",
                        tint = SuccessGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}
