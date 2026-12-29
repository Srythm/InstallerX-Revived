// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.installer.fullscreen

import android.content.ClipData
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.toClipEntry
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rosan.installer.R
import com.rosan.installer.ui.family.coui.installer.components.AppInfoState
import com.rosan.installer.util.toast
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.theme.COUITheme
import kotlinx.coroutines.launch

private val AppIconSize = 76.dp
private val AppIconCorner = 20.dp
internal val FullScreenAppHeaderBottomPadding = 20.dp

internal fun fullScreenVersion(name: String?, code: Long?): String? {
    val versionName = name?.takeIf { it.isNotBlank() }
    return when {
        versionName != null && code != null -> "$versionName ($code)"
        versionName != null -> versionName
        else -> code?.toString()
    }
}

internal fun fullScreenPreviousVersion(
    currentName: String,
    currentCode: Long,
    previousName: String?,
    previousCode: Long?,
    hideIdenticalComparisons: Boolean,
): String? {
    val nameChanged = !previousName.isNullOrBlank() && currentName.isNotBlank() && currentName != previousName
    val codeChanged = previousCode != null && currentCode != previousCode
    return if (!hideIdenticalComparisons || nameChanged || codeChanged) fullScreenVersion(previousName, previousCode) else null
}

/**
 * Application identity block for the full-screen installer.
 *
 * Centred, like the system install confirmation: one large icon, the label under it, then separate
 * package and version lines. It sits outside the stage body, so the install moves *below* a fixed identity
 * instead of the whole page being rebuilt around it.
 */
@Composable
fun CouiFullScreenAppHeader(
    appInfo: AppInfoState,
    versionLine: String?,
    modifier: Modifier = Modifier,
    onIconClick: (() -> Unit)? = null,
    previousVersion: String? = null,
) {
    val context = LocalContext.current
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = FullScreenAppHeaderBottomPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        val iconShape = SquircleShape(AppIconCorner)
        val bitmap = appInfo.icon
        val iconModifier = Modifier
            .size(AppIconSize)
            .clip(iconShape)
            .then(if (onIconClick != null) Modifier.clickable { onIconClick() } else Modifier)

        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = iconModifier,
            )
        } else {
            Box(
                modifier = iconModifier.background(COUITheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = appInfo.label.take(1).uppercase(),
                    style = COUITheme.textStyles.headlineM,
                    color = COUITheme.colorScheme.labelOnColor,
                )
            }
        }

        Text(
            text = appInfo.label,
            style = COUITheme.textStyles.headlineM,
            color = COUITheme.colorScheme.labelPrimary,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(top = 14.dp, start = 32.dp, end = 32.dp)
                .pointerInput(appInfo.label) {
                    detectTapGestures(
                        onLongPress = {
                            scope.launch {
                                val clipData = ClipData.newPlainText("App Name", appInfo.label)
                                clipboard.setClipEntry(clipData.toClipEntry())
                                context.toast(R.string.copied_format, appInfo.label)
                            }
                        },
                    )
                },
        )
        AnimatedAppMetadataLine(
            text = appInfo.packageName.ifBlank { "—" },
            modifier = Modifier
                .padding(top = 4.dp, start = 32.dp, end = 32.dp)
                .pointerInput(appInfo.packageName) {
                    detectTapGestures(
                        onLongPress = {
                            scope.launch {
                                val clipData = ClipData.newPlainText("Package Name", appInfo.packageName)
                                clipboard.setClipEntry(clipData.toClipEntry())
                                context.toast(R.string.copied_format, appInfo.packageName)
                            }
                        },
                    )
                },
        )
        val versionText = when {
            versionLine.isNullOrBlank() -> "—"
            previousVersion != null -> "$previousVersion → $versionLine"
            else -> versionLine
        }
        AnimatedAppMetadataLine(
            text = versionText,
            modifier = Modifier.padding(top = 4.dp, start = 32.dp, end = 32.dp),
            textModifier = versionMarquee(),
        )
    }
}

@Composable
private fun versionMarquee(): Modifier {
    var viewportWidth by remember { mutableIntStateOf(0) }
    var textWidth by remember { mutableIntStateOf(0) }
    val overflows = viewportWidth > 0 && textWidth > viewportWidth
    val fadeWidth = 12.dp
    return Modifier
        .onSizeChanged { viewportWidth = it.width }
        .graphicsLayer {
            compositingStrategy = if (overflows) CompositingStrategy.Offscreen else CompositingStrategy.Auto
        }
        .drawWithCache {
            val fadeMask = if (overflows && size.width > 0f) {
                val edge = (fadeWidth.toPx() / size.width).coerceAtMost(0.5f)
                Brush.horizontalGradient(
                    0f to Color.Transparent,
                    edge to Color.Black,
                    1f - edge to Color.Black,
                    1f to Color.Transparent,
                )
            } else {
                null
            }
            onDrawWithContent {
                drawContent()
                fadeMask?.let { drawRect(brush = it, blendMode = BlendMode.DstIn) }
            }
        }
        .basicMarquee(
            iterations = Int.MAX_VALUE,
            repeatDelayMillis = 1_500,
            velocity = 18.dp,
        )
        // Keep the first glyph beyond the fade at the start of each loop.
        .padding(horizontal = if (overflows) fadeWidth else 0.dp)
        .onSizeChanged { textWidth = it.width }
}

@Composable
private fun AnimatedAppMetadataLine(text: String, modifier: Modifier = Modifier, textModifier: Modifier = Modifier) {
    AnimatedContent(
        targetState = text,
        modifier = modifier,
        contentAlignment = Alignment.Center,
        transitionSpec = { (fadeIn(tween(durationMillis = 180)) togetherWith ExitTransition.None).using(null) },
        label = "FullScreenAppMetadataLine",
    ) { line ->
        if (line == text) {
            Text(
                text = line,
                modifier = textModifier,
                style = COUITheme.textStyles.bodyS,
                color = COUITheme.colorScheme.labelSecondaryVariant,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
