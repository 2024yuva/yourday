package com.example.yourday.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.yourday.data.SARVAM_SPEAKERS
import com.example.yourday.data.SUPPORTED_LANGUAGES
import com.example.yourday.data.stringsForLanguage
import com.example.yourday.ui.chat.ChatViewModel
import com.example.yourday.ui.theme.MatterMonoFont
import com.example.yourday.ui.theme.SarvamColors
import com.example.yourday.ui.theme.SarvamOutlinePillButton
import com.example.yourday.ui.theme.SarvamPillButton
import com.example.yourday.ui.theme.SeasonMixFont
import com.example.yourday.ui.theme.sarvamPressScale

@Composable
fun OnboardingScreen(chatViewModel: ChatViewModel) {
    val uiState by chatViewModel.uiState.collectAsState()
    var step by remember { mutableStateOf(1) }
    var nameInput by remember { mutableStateOf(uiState.userName) }
    var selectedLang by remember { mutableStateOf(uiState.languageCode) }
    val strings = stringsForLanguage(selectedLang)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SarvamColors.SaffronSoft.copy(alpha = 0.7f),
                        SarvamColors.PeriwinkleSoft.copy(alpha = 0.55f),
                        SarvamColors.PureWhite,
                        SarvamColors.PureWhite
                    )
                )
            )
            .padding(24.dp)
    ) {
        if (step == 1) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "yourday",
                        fontFamily = SeasonMixFont,
                        fontSize = 24.sp,
                        color = SarvamColors.SarvamInk
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SarvamColors.PureWhite,
                        border = BorderStroke(1.dp, SarvamColors.BorderHairline)
                    ) {
                        Text(
                            text = "STEP 1 / 2",
                            fontFamily = MatterMonoFont,
                            fontSize = 11.sp,
                            color = SarvamColors.MutedText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SarvamColors.PureWhite,
                        border = BorderStroke(1.dp, SarvamColors.BorderHairline)
                    ) {
                        Text(
                            text = "POWERED BY SARVAM AI",
                            fontFamily = MatterMonoFont,
                            fontSize = 11.sp,
                            color = SarvamColors.CobaltBlue,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    Text(
                        text = strings.helloGoodMorning,
                        style = MaterialTheme.typography.headlineLarge,
                        fontSize = 34.sp,
                        lineHeight = 40.sp,
                        color = SarvamColors.SarvamInk
                    )

                    Text(
                        text = strings.askNameTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = SarvamColors.MutedText
                    )

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        placeholder = {
                            Text(strings.namePlaceholder, color = SarvamColors.SubtleText)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SarvamColors.PureWhite,
                            unfocusedContainerColor = SarvamColors.PureWhite,
                            focusedBorderColor = SarvamColors.SarvamInk,
                            unfocusedBorderColor = SarvamColors.BorderHairline,
                            focusedTextColor = SarvamColors.SarvamInk,
                            unfocusedTextColor = SarvamColors.SarvamInk
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(onDone = {
                            if (nameInput.isNotBlank()) step = 2
                        }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                SarvamPillButton(
                    onClick = { step = 2 },
                    enabled = nameInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = strings.continueLabel,
                        fontFamily = SeasonMixFont,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { step = 1 }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = SarvamColors.SarvamInk
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SarvamColors.PureWhite,
                        border = BorderStroke(1.dp, SarvamColors.BorderHairline)
                    ) {
                        Text(
                            text = "STEP 2 / 2",
                            fontFamily = MatterMonoFont,
                            fontSize = 11.sp,
                            color = SarvamColors.MutedText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.chooseLanguageTitle,
                        style = MaterialTheme.typography.headlineLarge,
                        color = SarvamColors.SarvamInk
                    )
                    Text(
                        text = strings.chooseLanguageSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SarvamColors.MutedText
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(SUPPORTED_LANGUAGES) { lang ->
                            val isSelected = selectedLang == lang.code
                            val interaction = remember { MutableInteractionSource() }
                            Surface(
                                modifier = Modifier
                                    .sarvamPressScale(interaction)
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(
                                        interactionSource = interaction,
                                        indication = null,
                                        onClick = { selectedLang = lang.code }
                                    ),
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) SarvamColors.PeriwinkleSoft else SarvamColors.PureWhite,
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) SarvamColors.CobaltBlue else SarvamColors.BorderHairline
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = lang.nativeName,
                                            fontFamily = SeasonMixFont,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = SarvamColors.SarvamInk
                                        )
                                        if (isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape)
                                                    .background(SarvamColors.CobaltBlue),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = null,
                                                    tint = SarvamColors.PureWhite,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = lang.englishName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SarvamColors.MutedText
                                    )
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Voice Speaker",
                        style = MaterialTheme.typography.labelLarge,
                        color = SarvamColors.SarvamInk
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SARVAM_SPEAKERS) { speaker ->
                            SarvamOutlinePillButton(
                                onClick = { chatViewModel.updateSpeaker(speaker.id) },
                                selected = uiState.speakerId == speaker.id,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(speaker.displayName, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    val chosen = SUPPORTED_LANGUAGES.firstOrNull { it.code == selectedLang }
                        ?: SUPPORTED_LANGUAGES.first()
                    SarvamOutlinePillButton(
                        onClick = {
                            chatViewModel.speakText(
                                text = chosen.sampleVoiceGreeting,
                                languageCode = chosen.code,
                                speakingId = "onboarding_preview"
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (uiState.isSpeaking && uiState.speakingId == "onboarding_preview") {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = SarvamColors.CobaltBlue
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Playing Sarvam Voice…")
                        } else {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = SarvamColors.CobaltBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("${strings.previewVoice} (${chosen.nativeName})")
                        }
                    }

                    SarvamPillButton(
                        onClick = {
                            chatViewModel.stopSpeaking()
                            chatViewModel.completeOnboarding(nameInput, selectedLang)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.getStarted,
                            fontFamily = SeasonMixFont,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}
