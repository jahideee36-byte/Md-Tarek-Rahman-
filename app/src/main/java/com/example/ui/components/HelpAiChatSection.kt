package com.example.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ai.AiChatConstants
import com.example.data.ai.AiChatMessage
import com.example.data.ai.AiRepository
import com.example.data.ai.ChatRole
import com.example.data.ai.PlaceholderAiRepository
import com.example.ui.theme.SchoolBorder
import com.example.ui.theme.SchoolGold
import com.example.ui.theme.SchoolGoldContainer
import com.example.ui.theme.SchoolGoldDark
import com.example.ui.theme.SchoolNavyDark
import com.example.ui.theme.SchoolNavyLight
import com.example.ui.theme.SchoolNavyPrimary
import com.example.ui.theme.StatusAbsentBg
import com.example.ui.theme.StatusAbsentRed
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun HelpAiChatSection(
    aiRepository: AiRepository = remember { PlaceholderAiRepository() },
    onStatusMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val welcomeText = stringResource(R.string.help_ai_welcome_sample)
    val messages = remember {
        mutableStateListOf(
            AiChatMessage(
                id = "welcome",
                role = ChatRole.ASSISTANT,
                text = welcomeText,
                isPlaceholder = aiRepository.isPlaceholderMode
            )
        )
    }

    var inputText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val quickPrompts = remember {
        listOf(
            "Class Routine 6–10?",
            "অর্ধ-বার্ষিক/বার্ষিক GPA?",
            "Online Admission?",
            "Emergency Hotlines?"
        )
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val sendPrompt: (String) -> Unit = { rawText ->
        val trimmed = rawText.trim()
        if (trimmed.isNotEmpty() && !isSending) {
            errorMessage = null
            inputText = ""
            messages.add(
                AiChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = ChatRole.USER,
                    text = trimmed
                )
            )
            isSending = true
            scope.launch {
                val result = aiRepository.sendMessage(trimmed, messages.toList())
                isSending = false
                result.onSuccess { reply ->
                    messages.add(
                        AiChatMessage(
                            id = UUID.randomUUID().toString(),
                            role = ChatRole.ASSISTANT,
                            text = reply,
                            isPlaceholder = aiRepository.isPlaceholderMode
                        )
                    )
                }.onFailure { err ->
                    errorMessage = err.localizedMessage ?: "Failed to get a response."
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("help_ai_chat_section"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Notice banner when running with placeholder AI responses (Firebase declined)
        if (aiRepository.isPlaceholderMode) {
            Surface(
                color = SchoolGoldContainer,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SchoolGold.copy(alpha = 0.65f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("help_ai_firebase_notice")
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "AI Notice",
                        tint = SchoolGoldDark,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 1.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.help_ai_firebase_notice),
                        style = MaterialTheme.typography.labelSmall,
                        color = SchoolNavyDark,
                        lineHeight = 15.sp
                    )
                }
            }
        }

        // Open official ChatGPT button + Clear chat button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    runCatching {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(AiChatConstants.OFFICIAL_CHATGPT_URL)
                        )
                        context.startActivity(intent)
                    }.onFailure {
                        onStatusMessage("Unable to open ChatGPT (${AiChatConstants.OFFICIAL_CHATGPT_URL})")
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SchoolNavyPrimary),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .testTag("open_chatgpt_web_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = "ChatGPT",
                    tint = SchoolGold,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.help_open_chatgpt_btn),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = "Open external",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(14.dp)
                )
            }

            OutlinedButton(
                onClick = {
                    messages.clear()
                    messages.add(
                        AiChatMessage(
                            id = UUID.randomUUID().toString(),
                            role = ChatRole.ASSISTANT,
                            text = welcomeText,
                            isPlaceholder = aiRepository.isPlaceholderMode
                        )
                    )
                    errorMessage = null
                },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("help_ai_clear_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteSweep,
                    contentDescription = "Clear Chat",
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Quick Prompt Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(quickPrompts) { prompt ->
                AssistChip(
                    onClick = { sendPrompt(prompt) },
                    label = { Text(prompt, fontSize = 11.sp, maxLines = 1) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = SchoolNavyLight,
                        labelColor = SchoolNavyDark
                    ),
                    border = BorderStroke(1.dp, SchoolNavyPrimary.copy(alpha = 0.2f)),
                    modifier = Modifier.minimumInteractiveComponentSize()
                )
            }
        }

        // Chat Message List
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 180.dp, max = 270.dp),
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, SchoolBorder)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp)
                    .testTag("help_ai_messages_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    ChatMessageBubble(message = msg)
                }

                if (isSending) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(4.dp)
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = SchoolNavyPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Thinking...",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        errorMessage?.let { err ->
            Surface(
                color = StatusAbsentBg,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = err,
                    color = StatusAbsentRed,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }

        // Input Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text(stringResource(R.string.help_ai_input_hint), fontSize = 12.sp) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("help_ai_input")
            )

            Surface(
                shape = CircleShape,
                color = if (inputText.isNotBlank() && !isSending) SchoolNavyPrimary else SchoolBorder,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
            ) {
                IconButton(
                    onClick = { sendPrompt(inputText) },
                    enabled = inputText.isNotBlank() && !isSending,
                    modifier = Modifier.testTag("help_ai_send_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send Message",
                        tint = if (inputText.isNotBlank() && !isSending) SchoolGold else Color.Gray,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(message: AiChatMessage) {
    val isUser = message.role == ChatRole.USER
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isUser) SchoolNavyPrimary else Color.White,
            shape = RoundedCornerShape(
                topStart = 12.dp,
                topEnd = 12.dp,
                bottomStart = if (isUser) 12.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 12.dp
            ),
            border = if (isUser) null else BorderStroke(1.dp, SchoolBorder),
            modifier = Modifier.widthIn(max = 260.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                if (!isUser && message.isPlaceholder) {
                    Text(
                        text = "Sample Mode",
                        style = MaterialTheme.typography.labelSmall,
                        color = SchoolGoldDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                }
                Text(
                    text = message.text,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isUser) Color.White else SchoolNavyDark,
                    lineHeight = 16.sp
                )
            }
        }
    }
}
