package com.example.yourday.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

// Exact easing from sarvam.ai: cubic-bezier(0.2, 0, 0, 1)
val SarvamEase = CubicBezierEasing(0.2f, 0f, 0f, 1f)

/**
 * Exact sarvam.ai tactile press scale: active:scale-[0.97], 150ms press / 350ms release.
 */
fun Modifier.sarvamPressScale(
    interactionSource: MutableInteractionSource,
    enabled: Boolean = true
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = tween(
            durationMillis = if (isPressed) 150 else 350,
            easing = SarvamEase
        ),
        label = "sarvamPressScale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Primary Sarvam.ai pill button: solid #1E2033 charcoal-ink pill, white text, min-height 44dp.
 */
@Composable
fun SarvamPillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 22.dp, vertical = 11.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(50)
    val bgColor = if (enabled) SarvamColors.SarvamInk else SarvamColors.SarvamInk.copy(alpha = 0.35f)

    Box(
        modifier = modifier
            .sarvamPressScale(interactionSource, enabled)
            .defaultMinSize(minHeight = 44.dp)
            .clip(shape)
            .background(bgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        CompositionLocalProvider(LocalContentColor provides SarvamColors.PureWhite) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                content = content
            )
        }
    }
}

/**
 * Secondary Sarvam.ai pill button ("Contact Us" / filter pill style): #F5F5F5 or #FFFFFF with 1dp border.
 */
@Composable
fun SarvamOutlinePillButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    selected: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 9.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val bgColor = if (selected) SarvamColors.SarvamInk else SarvamColors.PureWhite
    val borderColor = if (selected) SarvamColors.SarvamInk else SarvamColors.BorderHairline
    val contentColor = if (selected) SarvamColors.PureWhite else SarvamColors.SarvamInk

    Surface(
        modifier = modifier
            .sarvamPressScale(interactionSource, enabled)
            .defaultMinSize(minHeight = 40.dp)
            .clip(RoundedCornerShape(50))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            ),
        shape = RoundedCornerShape(50),
        color = bgColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(contentPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            content = content
        )
    }
}

/**
 * Crisp white card with 1dp #E5E7EB border, matching sarvam.ai's product cards.
 */
@Composable
fun SarvamCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SarvamColors.PureWhite,
    borderColor: Color = SarvamColors.BorderHairline,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        contentColor = SarvamColors.Charcoal,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(content = content)
    }
}
