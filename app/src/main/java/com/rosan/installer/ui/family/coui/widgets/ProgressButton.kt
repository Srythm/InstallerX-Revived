// Copyright 2025-2026, compose-coui-ui contributors
// SPDX-License-Identifier: Apache-2.0

package com.rosan.installer.ui.family.coui.widgets

import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Surface
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner
import io.github.suqi8.coui.kmp.theme.COUITheme

/**
 * A [ProgressButton] component with Coui style that can show progress.
 * The button's background acts as a track, and a progress layer fills it
 * from left to right based on the `progress` value.
 *
 * @param progress The current progress value between 0.0f and 1.0f.
 * @param onClick The callback when the [ProgressButton] is clicked.
 * @param modifier The modifier to be applied to the [ProgressButton].
 * @param enabled Whether the [ProgressButton] is enabled.
 * @param cornerRadius The corner radius of the [ProgressButton].
 * @param minWidth The minimum width of the [ProgressButton].
 * @param minHeight The minimum height of the [ProgressButton].
 * @param colors The [ProgressButtonColors] of the [ProgressButton].
 * @param insideMargin The margin inside the [ProgressButton].
 * @param interactionSource The [MutableInteractionSource] to be used for the [ProgressButton].
 * @param indication The [Indication] to be used for the [ProgressButton].
 * @param content The [Composable] content of the [ProgressButton].
 */
@Composable
@NonRestartableComposable
fun ProgressButton(
    progress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    cornerRadius: Dp = ButtonDefaults.CornerRadius,
    minWidth: Dp = ButtonDefaults.MinWidth,
    minHeight: Dp = ButtonDefaults.MinHeight,
    colors: ProgressButtonColors = ProgressButtonDefaults.progressButtonColors(),
    insideMargin: PaddingValues = ButtonDefaults.InsideMargin,
    interactionSource: MutableInteractionSource? = null,
    indication: Indication? = LocalIndication.current,
    content: @Composable RowScope.() -> Unit,
) {
    // Coerce progress value to be between 0.0 and 1.0
    val progressCoerced = progress.coerceIn(0f, 1f)

    // COUI's ButtonDefaults.CornerRadius is Dp.Unspecified, which means "derive the radius from the
    // height". RoundedCornerShape turns that into NaN corners and the render thread throws
    // "Corner size in Px can't be negative(topStart = NaN, ...)", so the unspecified value falls
    // back to the library's full-round token: Compose clamps it to half the shorter side, which is
    // the capsule COUI's own button draws.
    val resolvedCornerRadius = if (cornerRadius == Dp.Unspecified) COUIRoundCorner.Full else cornerRadius
    val shape = remember(resolvedCornerRadius) { RoundedCornerShape(resolvedCornerRadius) }

    val trackColor = if (enabled) colors.trackColor else colors.disabledTrackColor
    val progressColor = if (enabled) colors.progressColor else colors.disabledProgressColor
    val contentColor = if (enabled) colors.contentColor else colors.disabledContentColor

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.semantics { role = Role.Button },
        shape = shape,
        color = trackColor,
        contentColor = contentColor, // Let Surface handle the ContentColor delegation
        interactionSource = interactionSource,
        indication = indication,
    ) {
        Row(
            modifier = Modifier
                .defaultMinSize(minWidth = minWidth, minHeight = minHeight)
                .drawWithContent {
                    // Only draw the progress indicator if progress is greater than 0.
                    if (progressCoerced > 0f) {
                        drawRect(
                            color = progressColor,
                            size = Size(width = size.width * progressCoerced, height = size.height),
                        )
                    }
                    drawContent()
                }
                .padding(insideMargin),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

object ProgressButtonDefaults {
    /**
     * The default [ProgressButtonColors] for progress buttons.
     */
    @Composable
    fun progressButtonColors(
        trackColor: Color = COUITheme.colorScheme.secondaryVariant,
        progressColor: Color = COUITheme.colorScheme.primary,
        contentColor: Color = COUITheme.colorScheme.onPrimary,
        disabledTrackColor: Color = COUITheme.colorScheme.disabledSecondaryVariant,
        disabledProgressColor: Color = COUITheme.colorScheme.disable,
        disabledContentColor: Color = COUITheme.colorScheme.disabledOnPrimaryButton,
    ): ProgressButtonColors = remember(
        trackColor,
        progressColor,
        contentColor,
        disabledTrackColor,
        disabledProgressColor,
        disabledContentColor,
    ) {
        // Sync with the standard Button: Use remember for caching instances
        ProgressButtonColors(
            trackColor = trackColor,
            progressColor = progressColor,
            contentColor = contentColor,
            disabledTrackColor = disabledTrackColor,
            disabledProgressColor = disabledProgressColor,
            disabledContentColor = disabledContentColor,
        )
    }
}

// Sync with the standard Button: Must be a data class to ensure correct recomposition skipping
@Immutable
data class ProgressButtonColors(
    val trackColor: Color,
    val progressColor: Color,
    val contentColor: Color,
    val disabledTrackColor: Color,
    val disabledProgressColor: Color,
    val disabledContentColor: Color,
)
