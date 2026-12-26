package com.example.yourday.ui.chat

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.yourday.data.CalendarProposalItem
import com.example.yourday.data.TaskItem
import com.example.yourday.ui.theme.MatterMonoFont
import com.example.yourday.ui.theme.SarvamCard
import com.example.yourday.ui.theme.SarvamColors
import com.example.yourday.ui.theme.SarvamOutlinePillButton
import com.example.yourday.ui.theme.SarvamPillButton
import com.example.yourday.ui.theme.SeasonMixFont
import com.example.yourday.ui.theme.sarvamPressScale

@Composable
fun ChatScreen(viewModel: ChatViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()
    val context = LocalContext.current

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.startVoiceInput()
        }
    }

    val onMicClick: () -> Unit = {
        if (uiState.isRecording) {
            viewModel.stopVoiceInputAndTranscribe(autoSend = true)
        } else {
            val hasPerm = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPerm) {
                viewModel.startVoiceInput()
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val itemCount = uiState.messages.size + if (uiState.isLoading) 1 else 0
    LaunchedEffect(itemCount) {
        if (itemCount > 0) {
            listState.animateScrollToItem(itemCount - 1)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SarvamColors.SaffronSoft.copy(alpha = 0.55f),
                        SarvamColors.PeriwinkleSoft.copy(alpha = 0.45f),
                        SarvamColors.PureWhite,
                        SarvamColors.PureWhite
                    )
                )
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(uiState.messages, key = { it.id }) { message ->
                    when (message) {
                        is ChatMessage.User -> UserChatBubble(message.text)
                        is ChatMessage.Assistant -> AssistantChatBubble(
                            message = message,
                            savedTasks = uiState.savedTasks,
                            savingTitles = uiState.savingTaskTitles,
                            isSpeakingThis = uiState.isSpeaking && uiState.speakingId == message.id,
                            onListen = {
                                viewModel.speakText(
                                    text = message.reply,
                                    languageCode = uiState.languageCode,
                                    speakingId = message.id
                                )
                            },
                            onSaveTask = viewModel::saveTaskFromChat
                        )
                    }
                }

                if (uiState.isLoading) {
                    item(key = "loading_indicator") {
                        AssistantLoadingBubble()
                    }
                }
            }

            if (uiState.errorMessage != null) {
                ErrorRetryBanner(
                    message = uiState.errorMessage ?: "Something went wrong",
                    canRetry = uiState.lastFailedMessage != null,
                    onRetry = viewModel::retryLastMessage,
                    onDismiss = viewModel::dismissError
                )
            }

            if (uiState.isRecording || uiState.isTranscribing) {
                Surface(
                    color = SarvamColors.SaffronSoft,
                    border = BorderStroke(1.dp, SarvamColors.WarmSand),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = SarvamColors.Saffron
                        )
                        Text(
                            text = if (uiState.isRecording) {
                                "Listening (${uiState.languageCode})… Tap mic to send"
                            } else {
                                "Transcribing with Sarvam Saaras…"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = SarvamColors.SarvamInk
                        )
                    }
                }
            }

            SuggestedPromptsBar(
                prompts = uiState.suggestedPrompts,
                enabled = !uiState.isLoading,
                onSelectPrompt = { prompt -> viewModel.sendMessage(prompt) }
            )

            MessageComposer(
                value = uiState.draftInput,
                isLoading = uiState.isLoading,
                isRecording = uiState.isRecording,
                isTranscribing = uiState.isTranscribing,
                onValueChange = viewModel::onDraftChange,
                onMicClick = onMicClick,
                onSend = { viewModel.sendMessage() }
            )
        }
    }
}

@Composable
private fun UserChatBubble(text: String) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd
    ) {
        Surface(
            color = SarvamColors.SarvamInk,
            contentColor = SarvamColors.PureWhite,
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = 20.dp,
                bottomEnd = 6.dp
            ),
            modifier = Modifier.widthIn(max = 300.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun AssistantChatBubble(
    message: ChatMessage.Assistant,
    savedTasks: List<TaskItem>,
    savingTitles: Set<String>,
    isSpeakingThis: Boolean,
    onListen: () -> Unit,
    onSaveTask: (TaskItem) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterStart
    ) {
        SarvamCard(
            modifier = Modifier.fillMaxWidth(0.95f),
            containerColor = SarvamColors.PureWhite,
            borderColor = SarvamColors.BorderHairline
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(SarvamColors.Saffron, SarvamColors.CobaltBlue)
                                    )
                                )
                        )
                        Text(
                            text = "Yourday · Sarvam-105B",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = SeasonMixFont,
                            color = SarvamColors.SarvamInk
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isSpeakingThis) SarvamColors.PeriwinkleSoft else SarvamColors.PillGray,
                            border = BorderStroke(
                                1.dp,
                                if (isSpeakingThis) SarvamColors.CobaltBlue else SarvamColors.BorderHairline
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable(onClick = onListen)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Listen",
                                    tint = SarvamColors.CobaltBlue,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = if (isSpeakingThis) "STOP" else "VOICE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SarvamColors.CobaltBlue
                                )
                            }
                        }

                        if (message.persisted) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SarvamColors.EmeraldSoft,
                                border = BorderStroke(1.dp, SarvamColors.EmeraldMint.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = "SYNCED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SarvamColors.EmeraldMint,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = message.reply,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SarvamColors.Charcoal
                )

                if (message.firstAction.isNotBlank()) {
                    Surface(
                        color = SarvamColors.PeriwinkleSoft,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SarvamColors.Periwinkle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(SarvamColors.CobaltBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = SarvamColors.PureWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "FIRST 5-MINUTE STEP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SarvamColors.CobaltBlue,
                                    fontWeight = FontWeight.Medium
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = message.firstAction,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SarvamColors.SarvamInk
                                )
                            }
                        }
                    }
                }

                if (message.tasks.isNotEmpty()) {
                    Text(
                        text = "Action Breakdown",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = SeasonMixFont,
                        color = SarvamColors.SarvamInk
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        message.tasks.forEach { task ->
                            val isSaved = message.persisted ||
                                savedTasks.any { it.title.equals(task.title, ignoreCase = true) }
                            val isSaving = savingTitles.contains(task.title)
                            InteractiveTaskCard(
                                task = task,
                                isSaved = isSaved,
                                isSaving = isSaving,
                                onSaveClick = { onSaveTask(task) }
                            )
                        }
                    }
                }

                if (message.calendarProposals.isNotEmpty()) {
                    Text(
                        text = "Proposed Schedule Blocks",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = SeasonMixFont,
                        color = SarvamColors.SarvamInk
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        message.calendarProposals.forEach { proposal ->
                            ProposalCard(proposal)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InteractiveTaskCard(
    task: TaskItem,
    isSaved: Boolean,
    isSaving: Boolean,
    onSaveClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SarvamColors.SoftSurface,
        border = BorderStroke(1.dp, SarvamColors.BorderHairline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = SarvamColors.Charcoal
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = SarvamColors.PureWhite,
                    border = BorderStroke(1.dp, SarvamColors.BorderHairline)
                ) {
                    Text(
                        text = "${task.estimated_minutes} MIN",
                        fontFamily = MatterMonoFont,
                        fontSize = 10.sp,
                        color = SarvamColors.CobaltBlue,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            if (isSaved) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SarvamColors.EmeraldSoft,
                    border = BorderStroke(1.dp, SarvamColors.EmeraldMint.copy(alpha = 0.3f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Saved",
                            tint = SarvamColors.EmeraldMint,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Saved",
                            style = MaterialTheme.typography.labelMedium,
                            color = SarvamColors.EmeraldMint
                        )
                    }
                }
            } else {
                SarvamPillButton(
                    onClick = onSaveClick,
                    enabled = !isSaving,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = SarvamColors.PureWhite
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Save task",
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Save",
                            fontFamily = SeasonMixFont,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProposalCard(proposal: CalendarProposalItem) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SarvamColors.SaffronSoft,
        border = BorderStroke(1.dp, SarvamColors.WarmSand)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.DateRange,
                contentDescription = null,
                tint = SarvamColors.Saffron,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = proposal.event_title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = SarvamColors.SarvamInk
                )
                Text(
                    text = proposal.proposed_time ?: "Awaiting approval · ${proposal.status}",
                    style = MaterialTheme.typography.labelSmall,
                    color = SarvamColors.MutedText
                )
            }
        }
    }
}

@Composable
private fun AssistantLoadingBubble() {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterStart
    ) {
        Surface(
            color = SarvamColors.PureWhite,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, SarvamColors.BorderHairline)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = SarvamColors.CobaltBlue
                )
                Text(
                    text = "Sarvam-105B is breaking this down…",
                    style = MaterialTheme.typography.bodySmall,
                    color = SarvamColors.MutedText
                )
            }
        }
    }
}

@Composable
private fun ErrorRetryBanner(
    message: String,
    canRetry: Boolean,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        color = SarvamColors.ErrorSoft,
        contentColor = SarvamColors.CoralError,
        border = BorderStroke(1.dp, SarvamColors.CoralError.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = SarvamColors.CoralError,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            if (canRetry) {
                TextButton(onClick = onRetry) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Retry",
                        tint = SarvamColors.SarvamInk,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Retry", color = SarvamColors.SarvamInk)
                }
            }
            IconButton(onClick = onDismiss, modifier = Modifier.size(24.dp)) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss",
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun SuggestedPromptsBar(
    prompts: List<String>,
    enabled: Boolean,
    onSelectPrompt: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(prompts) { prompt ->
            SarvamOutlinePillButton(
                onClick = { onSelectPrompt(prompt) },
                enabled = enabled,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = prompt,
                    style = MaterialTheme.typography.labelMedium,
                    color = SarvamColors.SarvamInk,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun MessageComposer(
    value: String,
    isLoading: Boolean,
    isRecording: Boolean,
    isTranscribing: Boolean,
    onValueChange: (String) -> Unit,
    onMicClick: () -> Unit,
    onSend: () -> Unit
) {
    Surface(
        color = SarvamColors.PureWhite,
        border = BorderStroke(1.dp, SarvamColors.BorderHairline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = {
                    Text(
                        "Type or tap mic to speak…",
                        color = SarvamColors.SubtleText
                    )
                },
                maxLines = 4,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SarvamColors.SoftSurface,
                    unfocusedContainerColor = SarvamColors.SoftSurface,
                    focusedBorderColor = SarvamColors.SarvamInk,
                    unfocusedBorderColor = SarvamColors.BorderHairline,
                    focusedTextColor = SarvamColors.Charcoal,
                    unfocusedTextColor = SarvamColors.Charcoal
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = {
                    if (value.isNotBlank() && !isLoading) onSend()
                })
            )

            val micInteraction = remember { MutableInteractionSource() }
            val micEnabled = !isLoading && !isTranscribing
            Box(
                modifier = Modifier
                    .sarvamPressScale(micInteraction, micEnabled)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (isRecording) SarvamColors.Saffron else SarvamColors.PeriwinkleSoft
                    )
                    .clickable(
                        interactionSource = micInteraction,
                        indication = null,
                        enabled = micEnabled,
                        onClick = onMicClick
                    ),
                contentAlignment = Alignment.Center
            ) {
                MicIcon(
                    tint = if (isRecording) SarvamColors.PureWhite else SarvamColors.CobaltBlue,
                    modifier = Modifier.size(20.dp)
                )
            }

            val canSend = value.isNotBlank() && !isLoading && !isRecording
            val sendInteraction = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .sarvamPressScale(sendInteraction, canSend)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (canSend) SarvamColors.SarvamInk else SarvamColors.PillGray
                    )
                    .clickable(
                        interactionSource = sendInteraction,
                        indication = null,
                        enabled = canSend,
                        onClick = onSend
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = if (canSend) SarvamColors.PureWhite else SarvamColors.SubtleText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun MicIcon(tint: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 2.dp.toPx()

        // Capsule body
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.34f, h * 0.12f),
            size = Size(w * 0.32f, h * 0.46f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
        )
        // U-arc cradle
        drawArc(
            color = tint,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(w * 0.22f, h * 0.30f),
            size = Size(w * 0.56f, h * 0.42f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        // Stem + base
        drawLine(
            color = tint,
            start = Offset(w * 0.5f, h * 0.72f),
            end = Offset(w * 0.5f, h * 0.88f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        drawLine(
            color = tint,
            start = Offset(w * 0.33f, h * 0.88f),
            end = Offset(w * 0.67f, h * 0.88f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
    }
}
