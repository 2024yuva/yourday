package com.example.yourday.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yourday.ui.chat.ChatViewModel
import com.example.yourday.ui.theme.MatterMonoFont
import com.example.yourday.ui.theme.SarvamCard
import com.example.yourday.ui.theme.SarvamColors
import com.example.yourday.ui.theme.SarvamOutlinePillButton
import com.example.yourday.ui.theme.SarvamPillButton
import com.example.yourday.ui.theme.SeasonMixFont
import com.example.yourday.ui.theme.sarvamPressScale
import kotlinx.coroutines.delay

@Composable
fun TasksScreen(chatViewModel: ChatViewModel) {
    val uiState by chatViewModel.uiState.collectAsState()
    var newTaskTitle by remember { mutableStateOf("") }
    val totalCount = uiState.savedTasks.size
    val doneCount = uiState.savedTasks.count { it.completed }
    val remainingMins = uiState.savedTasks.filterNot { it.completed }.sumOf { it.estimated_minutes }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SarvamColors.PureWhite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Your Tasks",
            style = MaterialTheme.typography.headlineMedium,
            fontFamily = SeasonMixFont,
            color = SarvamColors.SarvamInk
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatMiniCard("TOTAL", "$totalCount", SarvamColors.SarvamInk, Modifier.weight(1f))
            StatMiniCard("DONE", "$doneCount", SarvamColors.EmeraldMint, Modifier.weight(1f))
            StatMiniCard("EST. LEFT", "${remainingMins}m", SarvamColors.CobaltBlue, Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newTaskTitle,
                onValueChange = { newTaskTitle = it },
                placeholder = { Text("Add a concrete step…", color = SarvamColors.SubtleText) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SarvamColors.SoftSurface,
                    unfocusedContainerColor = SarvamColors.SoftSurface,
                    focusedBorderColor = SarvamColors.SarvamInk,
                    unfocusedBorderColor = SarvamColors.BorderHairline,
                    focusedTextColor = SarvamColors.Charcoal,
                    unfocusedTextColor = SarvamColors.Charcoal
                ),
                modifier = Modifier.weight(1f)
            )
            SarvamPillButton(
                onClick = {
                    if (newTaskTitle.isNotBlank()) {
                        chatViewModel.addManualTask(newTaskTitle)
                        newTaskTitle = ""
                    }
                },
                enabled = newTaskTitle.isNotBlank(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add", fontFamily = SeasonMixFont, style = MaterialTheme.typography.labelLarge)
            }
        }

        if (uiState.savedTasks.isEmpty()) {
            SarvamCard(modifier = Modifier.fillMaxWidth(), containerColor = SarvamColors.SoftSurface) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Nothing queued yet",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = SeasonMixFont,
                        color = SarvamColors.SarvamInk
                    )
                    Text(
                        text = "Ask Yourday on Home to break down a goal, or add a small step above.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SarvamColors.MutedText
                    )
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(uiState.savedTasks) { task ->
                    val checkInteraction = remember { MutableInteractionSource() }
                    SarvamCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .sarvamPressScale(checkInteraction)
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .clickable(
                                        interactionSource = checkInteraction,
                                        indication = null,
                                        onClick = { chatViewModel.toggleTaskCompleted(task) }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = if (task.completed) SarvamColors.EmeraldMint else SarvamColors.PureWhite,
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (task.completed) SarvamColors.EmeraldMint else SarvamColors.BorderStrong
                                    ),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    if (task.completed) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.Check,
                                                contentDescription = "Done",
                                                tint = SarvamColors.PureWhite,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (task.completed) SarvamColors.MutedText else SarvamColors.Charcoal,
                                    textDecoration = if (task.completed) TextDecoration.LineThrough else TextDecoration.None
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${task.estimated_minutes} MIN",
                                    fontFamily = MatterMonoFont,
                                    fontSize = 11.sp,
                                    color = SarvamColors.CobaltBlue
                                )
                            }

                            IconButton(onClick = { chatViewModel.deleteTask(task) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = SarvamColors.SubtleText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatMiniCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    SarvamCard(modifier = modifier, containerColor = SarvamColors.SoftSurface) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SarvamColors.MutedText
            )
            Text(
                text = value,
                fontFamily = MatterMonoFont,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = accent
            )
        }
    }
}

@Composable
fun FocusScreen() {
    var selectedMinutes by remember { mutableStateOf(5) }
    var remainingSeconds by remember { mutableStateOf(5 * 60) }
    var isRunning by remember { mutableStateOf(false) }

    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        } else if (remainingSeconds == 0) {
            isRunning = false
        }
    }

    val totalSeconds = selectedMinutes * 60
    val progress = if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val formatted = "%02d:%02d".format(minutes, seconds)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(SarvamColors.PeriwinkleSoft.copy(alpha = 0.45f), SarvamColors.PureWhite)
                )
            )
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Focus Mode",
                style = MaterialTheme.typography.headlineMedium,
                fontFamily = SeasonMixFont,
                color = SarvamColors.SarvamInk
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (selectedMinutes == 5) "5-Minute Starter to break inertia" else "Deep Focus Session",
                style = MaterialTheme.typography.bodyMedium,
                color = SarvamColors.MutedText
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(5 to "5m Starter", 15 to "15m Sprint", 25 to "25m Deep").forEach { (mins, label) ->
                SarvamOutlinePillButton(
                    onClick = {
                        isRunning = false
                        selectedMinutes = mins
                        remainingSeconds = mins * 60
                    },
                    selected = selectedMinutes == mins
                ) {
                    Text(label, fontFamily = MatterMonoFont, fontSize = 12.sp)
                }
            }
        }

        Box(
            modifier = Modifier.size(230.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 14.dp.toPx()
                val diameter = size.minDimension - strokeWidth
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                drawArc(
                    color = SarvamColors.BorderHairline,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            SarvamColors.CobaltBlue,
                            SarvamColors.Periwinkle,
                            SarvamColors.Saffron,
                            SarvamColors.CobaltBlue
                        )
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = formatted,
                    style = MaterialTheme.typography.displayLarge,
                    color = SarvamColors.SarvamInk
                )
                Text(
                    text = if (isRunning) "IN FLOW" else "READY",
                    style = MaterialTheme.typography.labelSmall,
                    color = SarvamColors.Saffron
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SarvamPillButton(onClick = { isRunning = !isRunning }) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isRunning) "Pause" else "Start Focus",
                    fontFamily = SeasonMixFont,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            SarvamOutlinePillButton(
                onClick = {
                    isRunning = false
                    remainingSeconds = selectedMinutes * 60
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Reset",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun CalendarScreen() {
    val days = listOf("Thu" to "25", "Fri" to "26", "Sat" to "27", "Sun" to "28", "Mon" to "29", "Tue" to "30")
    var selectedDay by remember { mutableStateOf("26") }

    val blocks = remember {
        mutableStateListOf(
            Triple("10:00 AM", "Review project requirements · 10m", "Approved"),
            Triple("11:30 AM", "Focused implementation sprint · 25m", "Approved"),
            Triple("03:00 PM", "Team sync proposal · 20m", "Pending Approval")
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SarvamColors.PureWhite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Daily Schedule",
            style = MaterialTheme.typography.headlineMedium,
            fontFamily = SeasonMixFont,
            color = SarvamColors.SarvamInk
        )

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(days) { (dayName, dateNum) ->
                val isSelected = selectedDay == dateNum
                val interaction = remember { MutableInteractionSource() }
                Surface(
                    modifier = Modifier
                        .sarvamPressScale(interaction)
                        .width(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                            onClick = { selectedDay = dateNum }
                        ),
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) SarvamColors.SarvamInk else SarvamColors.SoftSurface,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) SarvamColors.SarvamInk else SarvamColors.BorderHairline
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = dayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) SarvamColors.Periwinkle else SarvamColors.MutedText
                        )
                        Text(
                            text = dateNum,
                            fontFamily = MatterMonoFont,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (isSelected) SarvamColors.PureWhite else SarvamColors.SarvamInk
                        )
                    }
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(blocks.indices.toList()) { idx ->
                val (time, title, status) = blocks[idx]
                val isPending = status.contains("Pending")
                SarvamCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (isPending) SarvamColors.SaffronSoft else SarvamColors.PureWhite,
                    borderColor = if (isPending) SarvamColors.WarmSand else SarvamColors.BorderHairline
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height(42.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isPending) SarvamColors.Saffron else SarvamColors.CobaltBlue)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = time,
                                fontFamily = MatterMonoFont,
                                fontSize = 11.sp,
                                color = if (isPending) SarvamColors.Saffron else SarvamColors.CobaltBlue
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                color = SarvamColors.SarvamInk
                            )
                            Text(
                                text = status,
                                style = MaterialTheme.typography.bodySmall,
                                color = SarvamColors.MutedText
                            )
                        }
                        if (isPending) {
                            SarvamPillButton(
                                onClick = { blocks[idx] = Triple(time, title, "Approved (Local Preview)") },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("Approve", fontFamily = SeasonMixFont, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProgressScreen(chatViewModel: ChatViewModel) {
    val uiState by chatViewModel.uiState.collectAsState()
    val total = uiState.savedTasks.size.coerceAtLeast(1)
    val completed = uiState.savedTasks.count { it.completed }
    val completionPct = ((completed.toFloat() / total.toFloat()) * 100).toInt().coerceIn(0, 100)
    val weeklyBars = listOf(
        "M" to 0.45f,
        "T" to 0.70f,
        "W" to 0.55f,
        "T" to 0.85f,
        "F" to 0.65f,
        "S" to 0.92f,
        "S" to 0.40f
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SarvamColors.PureWhite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Weekly Momentum",
                style = MaterialTheme.typography.headlineMedium,
                fontFamily = SeasonMixFont,
                color = SarvamColors.SarvamInk
            )
        }

        item {
            SarvamCard(modifier = Modifier.fillMaxWidth(), containerColor = SarvamColors.SoftSurface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Box(modifier = Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 10.dp.toPx()
                            val diameter = size.minDimension - stroke
                            drawArc(
                                color = SarvamColors.BorderHairline,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(stroke / 2f, stroke / 2f),
                                size = Size(diameter, diameter),
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(SarvamColors.CobaltBlue, SarvamColors.Saffron, SarvamColors.CobaltBlue)
                                ),
                                startAngle = -90f,
                                sweepAngle = 360f * (completionPct / 100f).coerceAtLeast(0.08f),
                                useCenter = false,
                                topLeft = Offset(stroke / 2f, stroke / 2f),
                                size = Size(diameter, diameter),
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        Text(
                            text = "$completionPct%",
                            fontFamily = MatterMonoFont,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Medium,
                            color = SarvamColors.SarvamInk
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Completion Score",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = SeasonMixFont,
                            color = SarvamColors.SarvamInk
                        )
                        Text(
                            text = "$completed of ${uiState.savedTasks.size} saved tasks finished",
                            style = MaterialTheme.typography.bodySmall,
                            color = SarvamColors.MutedText
                        )
                        Text(
                            text = "+12% vs last week",
                            fontFamily = MatterMonoFont,
                            fontSize = 11.sp,
                            color = SarvamColors.EmeraldMint
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatMiniCard("STREAK", "4 Days", SarvamColors.Saffron, Modifier.weight(1f))
                StatMiniCard("FOCUS", "3.5 hrs", SarvamColors.CobaltBlue, Modifier.weight(1f))
                StatMiniCard("DONE", "$completed", SarvamColors.EmeraldMint, Modifier.weight(1f))
            }
        }

        item {
            SarvamCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Daily Focus Activity",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = SeasonMixFont,
                        color = SarvamColors.SarvamInk
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        weeklyBars.forEach { (day, ratio) ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .fillMaxHeight(ratio)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(SarvamColors.CobaltBlue, SarvamColors.Periwinkle)
                                            )
                                        )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = day,
                                    fontFamily = MatterMonoFont,
                                    fontSize = 11.sp,
                                    color = SarvamColors.MutedText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(chatViewModel: ChatViewModel) {
    val uiState by chatViewModel.uiState.collectAsState()
    val currentLang = com.example.yourday.data.SUPPORTED_LANGUAGES.firstOrNull {
        it.code == uiState.languageCode
    } ?: com.example.yourday.data.SUPPORTED_LANGUAGES.first()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(SarvamColors.PureWhite)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Settings & Language",
                style = MaterialTheme.typography.headlineMedium,
                fontFamily = SeasonMixFont,
                color = SarvamColors.SarvamInk
            )
        }

        item {
            SarvamCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SettingRow("Name", uiState.userName.ifBlank { "Friend" }, SarvamColors.SarvamInk)
                    Divider(color = SarvamColors.BorderHairline)
                    SettingRow("Language", "${currentLang.nativeName} (${currentLang.code})", SarvamColors.CobaltBlue)
                    Divider(color = SarvamColors.BorderHairline)
                    SettingRow("AI & Voice", "Sarvam-105B + Bulbul v3", SarvamColors.Saffron)
                    Divider(color = SarvamColors.BorderHairline)
                    SettingRow("Backend", "FastAPI · 10.0.2.2:8000", SarvamColors.EmeraldMint)
                }
            }
        }

        item {
            Text(
                text = "Switch Voice & App Language",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = SeasonMixFont,
                color = SarvamColors.SarvamInk
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(com.example.yourday.data.SUPPORTED_LANGUAGES) { lang ->
                    SarvamOutlinePillButton(
                        onClick = { chatViewModel.updateLanguage(lang.code) },
                        selected = uiState.languageCode == lang.code
                    ) {
                        Text(lang.nativeName, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        item {
            Text(
                text = "Sarvam Voice Speaker",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = SeasonMixFont,
                color = SarvamColors.SarvamInk
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(com.example.yourday.data.SARVAM_SPEAKERS) { speaker ->
                    SarvamOutlinePillButton(
                        onClick = {
                            chatViewModel.updateSpeaker(speaker.id)
                            chatViewModel.speakText(
                                text = currentLang.sampleVoiceGreeting,
                                languageCode = currentLang.code,
                                speakingId = "speaker_${speaker.id}"
                            )
                        },
                        selected = uiState.speakerId == speaker.id
                    ) {
                        Text("${speaker.displayName} · ${speaker.style}", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        item {
            SarvamOutlinePillButton(
                onClick = { chatViewModel.toggleVoiceMute() },
                selected = uiState.isVoiceMuted,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (uiState.isVoiceMuted) "Guiding Voice: Muted (Tap to Unmute)" else "Guiding Voice: Active (Tap to Mute)",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        item {
            SarvamOutlinePillButton(
                onClick = { chatViewModel.reopenOnboarding() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Change Name or Run Welcome Setup", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun SettingRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = SarvamColors.MutedText)
        Text(value, fontFamily = MatterMonoFont, fontSize = 12.sp, color = valueColor)
    }
}
