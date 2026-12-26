package com.example.yourday.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yourday.data.stringsForLanguage
import com.example.yourday.data.timeOfDayGreeting
import com.example.yourday.ui.chat.ChatViewModel
import com.example.yourday.ui.theme.MatterMonoFont
import com.example.yourday.ui.theme.SarvamCard
import com.example.yourday.ui.theme.SarvamColors
import com.example.yourday.ui.theme.SarvamOutlinePillButton
import com.example.yourday.ui.theme.SarvamPillButton
import com.example.yourday.ui.theme.SeasonMixFont
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeDashboardScreen(
    chatViewModel: ChatViewModel,
    onOpenChat: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenFocus: () -> Unit
) {
    val uiState by chatViewModel.uiState.collectAsState()
    val strings = stringsForLanguage(uiState.languageCode)
    val greetingTitle = timeOfDayGreeting(uiState.languageCode)
    val displayName = uiState.userName.ifBlank { "Friend" }
    val pendingTasks = uiState.savedTasks.filterNot { it.completed }
    val totalTasks = uiState.savedTasks.size.coerceAtLeast(1)
    val doneTasks = uiState.savedTasks.count { it.completed }
    val progressPct = if (uiState.savedTasks.isEmpty()) 78 else ((doneTasks * 100f) / totalTasks).toInt()
    val todayLabel = SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SarvamColors.SaffronSoft.copy(alpha = 0.5f),
                        SarvamColors.PeriwinkleSoft.copy(alpha = 0.35f),
                        SarvamColors.PureWhite,
                        SarvamColors.PureWhite
                    )
                )
            ),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Hero Greeting + Tagline + Companion Bot (from user's sketch)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "$greetingTitle, $displayName!",
                        style = MaterialTheme.typography.titleMedium,
                        color = SarvamColors.MutedText
                    )
                    Text(
                        text = "${strings.taglineLine1}\n${strings.taglineLine2}\n${strings.taglineLine3}",
                        fontFamily = SeasonMixFont,
                        fontSize = 27.sp,
                        lineHeight = 32.sp,
                        color = SarvamColors.SarvamInk
                    )
                }

                SarvamCompanionMascot(
                    modifier = Modifier
                        .size(92.dp)
                        .padding(start = 8.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = strings.heroSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = SarvamColors.Saffron
            )
        }

        // 2. Yourday AI Briefing Card ("Let's go ->" + Sarvam Voice Listen)
        item {
            SarvamCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = SarvamColors.PureWhite,
                borderColor = SarvamColors.BorderHairline
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = SarvamColors.CobaltBlue,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Yourday AI",
                            fontFamily = SeasonMixFont,
                            fontSize = 17.sp,
                            color = SarvamColors.SarvamInk
                        )
                    }

                    val briefingText = "${strings.aiCoveredPrefix} ${pendingTasks.size} ${strings.aiCoveredSuffix}"
                    Text(
                        text = briefingText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SarvamColors.Charcoal
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SarvamPillButton(
                            onClick = onOpenChat,
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = strings.letsGo,
                                fontFamily = SeasonMixFont,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        SarvamOutlinePillButton(
                            onClick = {
                                chatViewModel.speakText(
                                    text = "$greetingTitle, $displayName! $briefingText",
                                    languageCode = uiState.languageCode,
                                    speakingId = "home_briefing"
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            if (uiState.isSpeaking && uiState.speakingId == "home_briefing") {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = SarvamColors.CobaltBlue
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Speaking…", style = MaterialTheme.typography.labelMedium)
                            } else {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = strings.listen,
                                    tint = SarvamColors.CobaltBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.listen, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        // 3. Today · Date + "View calendar ->"
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = SarvamColors.SarvamInk,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Today · $todayLabel",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = SeasonMixFont,
                        color = SarvamColors.SarvamInk
                    )
                }

                Text(
                    text = strings.viewCalendar,
                    style = MaterialTheme.typography.labelLarge,
                    color = SarvamColors.CobaltBlue,
                    modifier = Modifier.clickable(onClick = onOpenCalendar)
                )
            }
        }

        // 4. Today's Tasks Card (from user's sketch with "Let's do it" pill on first task)
        item {
            SarvamCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val previewTasks = uiState.savedTasks.take(3)
                    previewTasks.forEachIndexed { idx, task ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (task.completed) SarvamColors.EmeraldMint
                                        else SarvamColors.SoftSurface
                                    )
                                    .clickable { chatViewModel.toggleTaskCompleted(task) },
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
                                                contentDescription = null,
                                                tint = SarvamColors.PureWhite,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = SarvamColors.SarvamInk
                                )
                                Text(
                                    text = "${task.estimated_minutes} min",
                                    fontFamily = MatterMonoFont,
                                    fontSize = 11.sp,
                                    color = SarvamColors.MutedText
                                )
                            }

                            if (idx == 0) {
                                SarvamPillButton(
                                    onClick = onOpenFocus,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = strings.letsDoIt,
                                        fontFamily = SeasonMixFont,
                                        fontSize = 12.sp
                                    )
                                }
                            } else {
                                Icon(
                                    imageVector = if (task.title.contains("email", ignoreCase = true)) {
                                        Icons.Default.Email
                                    } else {
                                        Icons.Default.PlayArrow
                                    },
                                    contentDescription = null,
                                    tint = SarvamColors.SubtleText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (idx < previewTasks.lastIndex) {
                            Divider(color = SarvamColors.BorderHairline)
                        }
                    }
                }
            }
        }

        // 5. Your Progress Card (bottom of sketch: "Your Progress", "78%", horizontal bar, "This week")
        item {
            SarvamCard(
                modifier = Modifier.fillMaxWidth(),
                containerColor = SarvamColors.SoftSurface
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.yourProgress,
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = SeasonMixFont,
                            color = SarvamColors.SarvamInk
                        )
                        Text(
                            text = strings.thisWeek,
                            fontFamily = MatterMonoFont,
                            fontSize = 11.sp,
                            color = SarvamColors.MutedText
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "$progressPct%",
                            fontFamily = MatterMonoFont,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = SarvamColors.SarvamInk
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(SarvamColors.BorderHairline)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth((progressPct / 100f).coerceIn(0.08f, 1f))
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(SarvamColors.Saffron, SarvamColors.CobaltBlue)
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SarvamCompanionMascot(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Soft periwinkle halo
        drawCircle(
            color = Color(0xFFEEF2FF),
            radius = w * 0.46f,
            center = Offset(w * 0.5f, h * 0.5f)
        )

        // Head rounded rect
        drawRoundRect(
            color = Color(0xFF1E2033),
            topLeft = Offset(w * 0.22f, h * 0.22f),
            size = Size(w * 0.56f, h * 0.44f),
            cornerRadius = CornerRadius(w * 0.14f, w * 0.14f)
        )
        drawRoundRect(
            color = Color(0xFFFFFFFF),
            topLeft = Offset(w * 0.26f, h * 0.26f),
            size = Size(w * 0.48f, h * 0.36f),
            cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
        )

        // Smiling eyes
        drawArc(
            color = Color(0xFF4B6BF5),
            startAngle = 190f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(w * 0.34f, h * 0.37f),
            size = Size(w * 0.10f, h * 0.08f),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFF4B6BF5),
            startAngle = 190f,
            sweepAngle = 160f,
            useCenter = false,
            topLeft = Offset(w * 0.56f, h * 0.37f),
            size = Size(w * 0.10f, h * 0.08f),
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
        )

        // Warm saffron smile
        drawArc(
            color = Color(0xFFFF7A2F),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(w * 0.42f, h * 0.47f),
            size = Size(w * 0.16f, h * 0.08f),
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )

        // Body
        drawRoundRect(
            color = Color(0xFFC1CCF5),
            topLeft = Offset(w * 0.31f, h * 0.69f),
            size = Size(w * 0.38f, h * 0.20f),
            cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
        )
    }
}
