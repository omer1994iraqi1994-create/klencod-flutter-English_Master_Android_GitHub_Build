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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.firebase.LevelEvaluationResult
import com.example.data.firebase.TutorMessage
import com.example.data.local.CurriculumSeedData
import com.example.ui.AiStreamState
import com.example.ui.UiState
import com.example.ui.components.EnglishTextBlock

@Composable
fun TutorScreen(
    selectedLevel: Int,
    messagesState: UiState<List<TutorMessage>>,
    aiStreamState: AiStreamState,
    evaluationState: UiState<LevelEvaluationResult>?,
    onSendPrompt: (String) -> Unit,
    onEvaluateLevel: () -> Unit,
    onDismissEvaluation: () -> Unit,
    onClearError: () -> Unit,
    onSpeak: (String, Float) -> Unit
) {
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val levelCode = CurriculumSeedData.levelCodes.getOrElse(selectedLevel) { "A1" }
    val messages = (messagesState as? UiState.Success)?.data.orEmpty()
    val isStreaming = aiStreamState is AiStreamState.Streaming

    LaunchedEffect(messages.size, aiStreamState) {
        val total = messages.size + (if (isStreaming) 1 else 0)
        if (total > 0) {
            listState.animateScrollToItem(total - 1)
        }
    }

    if (evaluationState != null) {
        AlertDialog(
            onDismissRequest = onDismissEvaluation,
            title = { Text("تقييم مستوى المحادثة 📊", fontWeight = FontWeight.Bold) },
            text = {
                when (evaluationState) {
                    is UiState.Loading -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            Text("جاري تحليل محادثاتك وتقييم مستواك...")
                        }
                    }
                    is UiState.Error -> Text(evaluationState.message, color = MaterialTheme.colorScheme.error)
                    is UiState.Success -> {
                        val eval = evaluationState.data
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "المستوى التقديري: ${eval.estimatedCefr} (${eval.scoreOutOfTen}/10)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(eval.strengthsAr, style = MaterialTheme.typography.bodyMedium)
                            Text("نصائح للتحسن:", fontWeight = FontWeight.Bold)
                            eval.tipsAr.forEach { tip ->
                                Text("• $tip", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissEvaluation) { Text("حسناً") }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Column {
                        Text("المدرس الذكي", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "محادثات وتصحيح فوري لمستوى $levelCode",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Quick Action Chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    AssistChip(
                        onClick = { onSendPrompt("Start a friendly daily conversation with me about food and daily routine.") },
                        enabled = !isStreaming,
                        label = { Text("محادثة يومية") },
                        leadingIcon = { Icon(Icons.Filled.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("tutor_chip_daily")
                    )
                }
                item {
                    AssistChip(
                        onClick = { onSendPrompt("Please simplify your last message into easy English and translate it into Arabic.") },
                        enabled = !isStreaming,
                        label = { Text("بسّط وترجم") },
                        leadingIcon = { Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("tutor_chip_simplify")
                    )
                }
                item {
                    AssistChip(
                        onClick = { onSendPrompt("Please check my previous English messages, correct any mistakes, and explain in Arabic.") },
                        enabled = !isStreaming,
                        label = { Text("صحح أخطائي") },
                        leadingIcon = { Icon(Icons.Filled.EditNote, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("tutor_chip_correct")
                    )
                }
                item {
                    AssistChip(
                        onClick = onEvaluateLevel,
                        enabled = !isStreaming,
                        label = { Text("قيّم مستواي") },
                        leadingIcon = { Icon(Icons.Filled.Analytics, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        modifier = Modifier.testTag("tutor_chip_evaluate")
                    )
                }
            }

            if (aiStreamState is AiStreamState.Error) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = aiStreamState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onClearError) { Text("إغلاق") }
                    }
                }
            }

            // Messages List
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty() && !isStreaming) {
                    item {
                        TutorBubble(
                            isUser = false,
                            text = "Hello! I am your English Master tutor for level $levelCode. Write anything in English or tap one of the quick buttons above to start practicing!",
                            onSpeak = { onSpeak("Hello! I am your English Master tutor. Let us start practicing!", 0.9f) }
                        )
                    }
                }

                items(messages, key = { it.id.ifBlank { "${it.role}_${it.content.hashCode()}" } }) { msg ->
                    val isUser = msg.role == "user"
                    TutorBubble(
                        isUser = isUser,
                        text = msg.content,
                        onSpeak = if (!isUser) {
                            { onSpeak(msg.content.substringBefore("✏️"), 0.9f) }
                        } else null
                    )
                }

                if (aiStreamState is AiStreamState.Streaming) {
                    item {
                        TutorBubble(
                            isUser = false,
                            text = aiStreamState.partialText.ifBlank { "جاري كتابة الرد..." },
                            onSpeak = null,
                            isStreaming = true
                        )
                    }
                }
            }

            // Input Row
            Surface(
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = { inputText = it },
                            placeholder = { Text("Type in English or ask in Arabic...") },
                            maxLines = 3,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tutor_input")
                        )
                    }
                    Button(
                        onClick = {
                            val text = inputText.trim()
                            if (text.isNotEmpty()) {
                                inputText = ""
                                onSendPrompt(text)
                            }
                        },
                        enabled = inputText.isNotBlank() && !isStreaming,
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("tutor_send_button"),
                        contentPadding = PaddingValues(0.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isStreaming) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "إرسال")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TutorBubble(
    isUser: Boolean,
    text: String,
    onSpeak: (() -> Unit)?,
    isStreaming: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.Start else Arrangement.End
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 4.dp else 18.dp,
                bottomEnd = if (isUser) 18.dp else 4.dp
            ),
            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            tonalElevation = if (isUser) 0.dp else 2.dp,
            modifier = Modifier.widthIn(max = 460.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val parts = text.split("✏️")
                EnglishTextBlock(
                    text = parts.first().trim(),
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                )
                if (parts.size > 1) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "✏️ ${parts.drop(1).joinToString("✏️").trim()}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
                if (onSpeak != null && !isStreaming) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        IconButton(
                            onClick = onSpeak,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "استماع للنطق",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
