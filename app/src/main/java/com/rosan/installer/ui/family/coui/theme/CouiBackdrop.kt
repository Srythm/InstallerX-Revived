// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.theme

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.effect.LocalMaterialBackdrop
import io.github.suqi8.coui.kmp.effect.MaterialBackdropProvider
import io.github.suqi8.coui.kmp.effect.MaterialBlurProvider
import io.github.suqi8.coui.kmp.theme.COUITheme
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurBlendMode
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.ProgressiveBlur
import top.yukonga.miuix.kmp.blur.blendColors
import top.yukonga.miuix.kmp.blur.blur
import top.yukonga.miuix.kmp.blur.drawBackdrop
import top.yukonga.miuix.kmp.blur.progressiveTextureBlur
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported

/**
 * Remember a LayerBackdrop with a solid background to prevent alpha-blending artifacts.
 * @param enableBlur Whether the blur effect is globally enabled.
 * @return A LayerBackdrop instance if supported and enabled, null otherwise.
 */
@Composable
fun rememberCouiBlurBackdrop(enableBlur: Boolean): LayerBackdrop? {
    if (!enableBlur || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
    if (!isRuntimeShaderSupported()) return null
    return rememberLayerBackdrop(backgroundColor = COUITheme.colorScheme.backgroundWithCard)
}

/**
 * A recording without the opaque fill [rememberCouiBlurBackdrop] paints.
 *
 * Use it for a surface that already paints its own background across the whole recorded node, such
 * as a bottom sheet: the fill would cover the node's padding as well and leave a coloured margin
 * around the panel.
 *
 * @param enableBlur Whether the blur effect is globally enabled.
 * @return A LayerBackdrop instance if supported and enabled, null otherwise.
 */
@Composable
fun rememberCouiSurfaceBackdrop(enableBlur: Boolean): LayerBackdrop? {
    if (!enableBlur || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return null
    if (!isRuntimeShaderSupported()) return null
    return rememberLayerBackdrop()
}

/**
 * The COUI 17 popup material (menus, dropdowns, context menus), backed by the miuix layer this
 * project already records for the bars.
 */
@Composable
fun rememberCouiPopupBlurProvider(backdrop: LayerBackdrop?): MaterialBlurProvider? {
    if (backdrop == null || !isRuntimeShaderSupported()) return null
    val density = LocalDensity.current.density
    return remember(backdrop, density) {
        MaterialBlurProvider { spec, shape ->
            Modifier.textureBlur(
                backdrop = backdrop,
                shape = shape,
                blurRadius = spec.blurRadiusPx / density,
                colors = BlurColors(
                    blendColors = listOf(
                        BlendColorEntry(color = spec.mixColor),
                        BlendColorEntry(color = spec.blendColor),
                    ),
                ),
            )
        }
    }
}

/**
 * Determine the app bar background color based on the Backdrop availability.
 * @return Transparent if Backdrop is active, otherwise the default surface color.
 */
@Composable
fun LayerBackdrop?.getCouiAppBarColor(): Color = this?.let { Color.Transparent } ?: COUITheme.colorScheme.bar

/**
 * Apply a standard glassmorphism blur effect using Coui Backdrop.
 */
@Composable
fun Modifier.installerCouiBlurEffect(
    backdrop: LayerBackdrop?,
    enabled: Boolean = true,
    blurRadius: Float = 25f,
    shape: Shape = RectangleShape,
): Modifier {
    if (!enabled || backdrop == null) return this
    val blendColor = COUITheme.colorScheme.bar.copy(alpha = 0.8f)

    return this.then(
        Modifier.textureBlur(
            backdrop = backdrop,
            shape = shape,
            blurRadius = blurRadius,
            colors = BlurColors(
                blendColors = listOf(
                    BlendColorEntry(color = blendColor),
                ),
            ),
        ),
    )
}

/**
 * The COUI 2 "condensed light" (凝光) band for a main tab's `TopAppBar(glow = ...)`.
 */
@Composable
fun BoxScope.CouiProgressiveTopBarGlow(
    backdrop: LayerBackdrop,
    scrollOffsetPx: Float? = null,
    baseColor: Color = COUITheme.colorScheme.backgroundWithCard,
    isDark: Boolean = COUITheme.isDark,
) {
    if (!isRuntimeShaderSupported()) {
        Box(Modifier.matchParentSize().padding(bottom = TopBarGlowExtraHeight).background(baseColor))
        return
    }

    val overlayAlpha = if (scrollOffsetPx == null) {
        1f
    } else {
        val thresholdPx = with(LocalDensity.current) { TopBarGlowAlphaScrollThreshold.toPx() }
        (scrollOffsetPx / thresholdPx).coerceIn(0f, 1f)
    }
    if (overlayAlpha <= 0f) return

    val blurRadiusDp = with(LocalDensity.current) { TopBarGlowBlurRadiusPx / density }

    val sheet = if (isDark) {
        Brush.verticalGradient(
            0f to baseColor.copy(alpha = 0.4f),
            1f to baseColor.copy(alpha = 0f),
        )
    } else {
        Brush.verticalGradient(
            0f to baseColor.copy(alpha = 1f),
            0.6f to baseColor.copy(alpha = 0.7f),
            1f to baseColor.copy(alpha = 0f),
        )
    }

    Box(
        modifier = Modifier
            .matchParentSize()
            .graphicsLayer { alpha = overlayAlpha }
            .progressiveTextureBlur(
                backdrop = backdrop,
                shape = RectangleShape,
                blurRadius = blurRadiusDp,
                gradient = ProgressiveBlur(angle = 90f, startFraction = 0f, endFraction = 1f, curve = 3f),
            )
            .background(sheet),
    )
}

/**
 * A progressive band for a fixed region that page content scrolls behind.
 */
@Composable
fun CouiProgressiveEdgeBand(
    backdrop: LayerBackdrop,
    fromTop: Boolean,
    modifier: Modifier = Modifier,
    baseColor: Color = COUITheme.colorScheme.backgroundWithCard,
    isDark: Boolean = COUITheme.isDark,
) {
    val blurRadiusDp = with(LocalDensity.current) { TopBarGlowBlurRadiusPx / density }

    val sheet = if (fromTop) {
        if (isDark) {
            Brush.verticalGradient(
                0f to baseColor.copy(alpha = 0.4f),
                1f to baseColor.copy(alpha = 0f),
            )
        } else {
            Brush.verticalGradient(
                0f to baseColor.copy(alpha = 1f),
                0.6f to baseColor.copy(alpha = 0.7f),
                1f to baseColor.copy(alpha = 0f),
            )
        }
    } else {
        if (isDark) {
            Brush.verticalGradient(
                0f to baseColor.copy(alpha = 0f),
                1f to baseColor.copy(alpha = 0.4f),
            )
        } else {
            Brush.verticalGradient(
                0f to baseColor.copy(alpha = 0f),
                0.4f to baseColor.copy(alpha = 0.7f),
                1f to baseColor.copy(alpha = 1f),
            )
        }
    }

    Box(
        modifier = modifier
            .progressiveTextureBlur(
                backdrop = backdrop,
                shape = RectangleShape,
                blurRadius = blurRadiusDp,
                gradient = ProgressiveBlur(
                    angle = if (fromTop) 90f else 270f,
                    startFraction = 0f,
                    endFraction = 1f,
                    curve = 3f,
                ),
            )
            .background(sheet),
    )
}

private val TopBarGlowExtraHeight = 24.dp
private val TopBarGlowAlphaScrollThreshold = 30.dp
private const val TopBarGlowBlurRadiusPx = 30f

@Composable
fun ProvideCouiMaterialBackdrop(
    backdrop: LayerBackdrop?,
    content: @Composable () -> Unit,
) {
    val provider = remember(backdrop) {
        backdrop?.let { source ->
            MaterialBackdropProvider { spec, shape ->
                val colors = BlurColors(
                    blendColors = listOf(
                        BlendColorEntry(spec.layer1, spec.mode1.toBlurBlendMode()),
                        BlendColorEntry(spec.layer2, spec.mode2.toBlurBlendMode()),
                    ),
                )
                Modifier.drawBackdrop(
                    backdrop = source,
                    shape = { shape },
                    effects = {
                        // COUI supplies raw HWUI pixels; miuix uses a 0.45 radius-to-sigma factor.
                        if (spec.blurRadiusPx > 0f) blur((0.57735f * spec.blurRadiusPx + 0.5f) / 0.45f)
                        blendColors(colors)
                    },
                )
            }
        }
    }
    CompositionLocalProvider(LocalMaterialBackdrop provides provider, content = content)
}

private fun BlendMode.toBlurBlendMode(): BlurBlendMode = when (this) {
    BlendMode.Clear -> BlurBlendMode.Clear
    BlendMode.Src -> BlurBlendMode.Src
    BlendMode.Dst -> BlurBlendMode.Dst
    BlendMode.SrcOver -> BlurBlendMode.SrcOver
    BlendMode.DstOver -> BlurBlendMode.DstOver
    BlendMode.SrcIn -> BlurBlendMode.SrcIn
    BlendMode.DstIn -> BlurBlendMode.DstIn
    BlendMode.SrcOut -> BlurBlendMode.SrcOut
    BlendMode.DstOut -> BlurBlendMode.DstOut
    BlendMode.SrcAtop -> BlurBlendMode.SrcAtop
    BlendMode.DstAtop -> BlurBlendMode.DstAtop
    BlendMode.Xor -> BlurBlendMode.Xor
    BlendMode.Plus -> BlurBlendMode.Plus
    BlendMode.Modulate -> BlurBlendMode.Modulate
    BlendMode.Screen -> BlurBlendMode.Screen
    BlendMode.Overlay -> BlurBlendMode.Overlay
    BlendMode.Darken -> BlurBlendMode.Darken
    BlendMode.Lighten -> BlurBlendMode.Lighten
    BlendMode.ColorDodge -> BlurBlendMode.ColorDodge
    BlendMode.ColorBurn -> BlurBlendMode.ColorBurn
    BlendMode.Hardlight -> BlurBlendMode.HardLight
    BlendMode.Softlight -> BlurBlendMode.SoftLight
    BlendMode.Difference -> BlurBlendMode.Difference
    BlendMode.Exclusion -> BlurBlendMode.Exclusion
    BlendMode.Multiply -> BlurBlendMode.Multiply
    BlendMode.Hue -> BlurBlendMode.Hue
    BlendMode.Saturation -> BlurBlendMode.Saturation
    BlendMode.Color -> BlurBlendMode.Color
    BlendMode.Luminosity -> BlurBlendMode.Luminosity
    else -> error("Unsupported blend mode: $this")
}
