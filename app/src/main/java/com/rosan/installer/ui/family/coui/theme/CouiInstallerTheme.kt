// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2025-2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.rosan.installer.ui.core.color.ColorPaletteStyle
import com.rosan.installer.ui.core.color.ColorSpecVersion
import com.rosan.installer.ui.core.color.ColorThemeConfig
import com.rosan.installer.ui.core.color.dynamicColorScheme
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.Colors
import io.github.suqi8.coui.kmp.theme.LocalContentColor as LocalCouiContentColor
import io.github.suqi8.coui.kmp.theme.darkColorScheme as couiDarkColorScheme
import io.github.suqi8.coui.kmp.theme.lightColorScheme as couiLightColorScheme

@Composable
internal fun rememberCouiColors(
    config: ColorThemeConfig,
    baseColorScheme: ColorScheme,
    useCouiMonet: Boolean,
): Colors = if (useCouiMonet) {
    remember(config, baseColorScheme) {
        val couiBaseScheme = when {
            config.paletteStyle == ColorPaletteStyle.Cmf || config.effectiveSpec == ColorSpecVersion.Spec2026 ->
                dynamicColorScheme(
                    keyColor = config.seedColor,
                    isDark = config.isDark,
                    style = config.paletteStyle,
                    specVersion = ColorSpecVersion.Spec2025,
                )

            else -> baseColorScheme
        }
        couiBaseScheme.toCouiColors(isDark = config.isDark, useAmoled = config.useAmoled)
    }
} else {
    remember(config.isDark, config.useAmoled) {
        val base = if (config.isDark) couiDarkColorScheme() else couiLightColorScheme()
        if (config.isDark && config.useAmoled) {
            base.copy(background = Color.Black, backgroundWithCard = Color.Black)
        } else {
            base
        }
    }
}

@Composable
fun InstallerCOUITheme(
    colors: Colors,
    content: @Composable () -> Unit,
) {
    // COUI's explicit-colors overload omits LocalContentColor.
    CompositionLocalProvider(
        LocalCouiContentColor provides colors.labelPrimary,
    ) {
        COUITheme(
            colors = colors,
            content = content,
        )
    }
}

// Preserve COUI's semantic colors and neutral alpha steps while replacing the theme palette.
internal fun ColorScheme.toCouiColors(isDark: Boolean, useAmoled: Boolean): Colors {
    val base = if (isDark) couiDarkColorScheme() else couiLightColorScheme()
    val pageBackground = if (isDark && useAmoled) Color.Black else background
    val pageWithCard = if (isDark && useAmoled) Color.Black else surface
    val disabledSecondaryFill = surfaceContainerHigh.copy(alpha = 0.6f).compositeOver(surfaceContainerLow)

    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryText = primary,
        primaryTextOnPopup = primary,
        labelTheme = primary,
        link = primary,
        // COUI containers carry the accent itself, not M3's primaryContainer tone.
        containerTheme = primary,
        containerThemeHalftone = primary.copy(alpha = base.containerThemeHalftone.alpha),
        secondary = primary.copy(alpha = base.secondary.alpha),
        textColorHighlight = primary.copy(alpha = base.textColorHighlight.alpha),
        disable = primary.copy(alpha = base.disable.alpha),
        focus = primary.copy(alpha = base.focus.alpha),
        focusOutline = primary.copy(alpha = base.focusOutline.alpha),
        tips = primary,
        additional = tertiary,
        assist = secondary,
        error = error,
        onError = onError,
        errorDisabled = error.copy(alpha = base.errorDisabled.alpha),
        errorTextBg = error.copy(alpha = base.errorTextBg.alpha),
        // AMOLED affects pages only: panels, floating bars and cards stay elevated.
        background = pageBackground,
        backgroundWithCard = pageWithCard,
        backgroundElevated = surfaceContainerLow,
        backgroundElevatedWithCard = surfaceContainerLow,
        surface = surfaceContainerLow,
        surfaceWithCard = surfaceContainerLow,
        surfaceTop = surfaceContainerHighest,
        backgroundTop = surfaceContainerHighest,
        bar = surfaceContainer,
        bottomBar = surfaceContainer,
        card = surfaceContainer,
        cardBackground = surfaceContainer,
        cardPressed = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        labelPrimary = onSurface,
        labelPrimaryVariant = onSurface.copy(alpha = base.labelPrimaryVariant.alpha),
        labelSecondary = onSurface.copy(alpha = base.labelSecondary.alpha),
        labelSecondaryVariant = onSurface.copy(alpha = base.labelSecondaryVariant.alpha),
        labelTertiary = onSurface.copy(alpha = base.labelTertiary.alpha),
        labelQuaternary = onSurface.copy(alpha = base.labelQuaternary.alpha),
        labelOnColor = onPrimary,
        disabledNeutral = onSurface.copy(alpha = base.disabledNeutral.alpha),
        hintNeutral = onSurface.copy(alpha = base.hintNeutral.alpha),
        quarternaryNeutral = onSurface.copy(alpha = base.quarternaryNeutral.alpha),
        container4 = onSurface.copy(alpha = base.container4.alpha),
        container8 = onSurface.copy(alpha = base.container8.alpha),
        container12 = onSurface.copy(alpha = base.container12.alpha),
        container16 = onSurface.copy(alpha = base.container16.alpha),
        containerSolid = surfaceContainerHigh,
        fillSolid = surfaceContainerHigh,
        fillThin = onSurface.copy(alpha = base.fillThin.alpha),
        controls = onSurface.copy(alpha = base.controls.alpha),
        outline = outline,
        divider = outlineVariant,
        press = onSurface.copy(alpha = base.press.alpha),
        hover = onSurface.copy(alpha = base.hover.alpha),
        pressBackground = onSurface.copy(alpha = base.pressBackground.alpha),
        secondaryVariant = surfaceContainerHigh,
        disabledSecondaryVariant = disabledSecondaryFill,
        secondaryContainer = secondaryContainer,
        dialogButton = surfaceContainerHigh,
        dragHandle = onSurface.copy(alpha = base.dragHandle.alpha),
        secondaryButton = surfaceContainerHigh,
        disabledSecondaryButton = disabledSecondaryFill,
        disabledOnPrimaryButton = onPrimary.copy(alpha = base.disabledOnPrimaryButton.alpha),
        disabledOnSecondaryButton = onSurface.copy(alpha = base.disabledOnSecondaryButton.alpha),
        disabledProgress = surfaceContainerHigh,
        disabledProgressBackground = onSurface.copy(alpha = base.disabledProgressBackground.alpha),
        sliderBackground = primary.copy(alpha = 0.2f).compositeOver(surfaceContainer),
        disabledSliderThumb = onPrimary.copy(alpha = base.disabledSliderThumb.alpha),
        disabledSliderKeyPoint = onSurface.copy(alpha = base.disabledSliderKeyPoint.alpha),
        disabledTextFieldBorder = onSurface.copy(alpha = base.disabledTextFieldBorder.alpha),
        disabledChipText = onSurface.copy(alpha = base.disabledChipText.alpha),
    )
}
