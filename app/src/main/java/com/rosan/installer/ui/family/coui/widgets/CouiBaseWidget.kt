package com.rosan.installer.ui.family.coui.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.Checkbox
import io.github.suqi8.coui.kmp.basic.CheckboxDefaults
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.theme.COUITheme

@Composable
fun CouiSwitchWidget(
    icon: ImageVector? = null,
    title: String,
    description: String? = null,
    enabled: Boolean = true,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    SwitchPreference(
        title = title,
        summary = description,
        enabled = enabled,
        checked = checked,
        onCheckedChange = onCheckedChange,
        startAction = if (icon != null) {
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = if (enabled) COUITheme.colorScheme.labelPrimary else COUITheme.colorScheme.disabledNeutral,
                )
            }
        } else {
            null
        },
    )
}

/**
 * A BasicComponent variant that displays a Checkbox as its right action.
 * The entire row is clickable to toggle the checked state.
 *
 * @param icon Optional leading icon, using the same enabled tint as the title.
 * @param title The main text title.
 * @param description The supporting text (summary).
 * @param enabled Controls the enabled state of the component and the Checkbox.
 * @param checked The current checked state of the Checkbox.
 * @param onCheckedChange A lambda called when the checked state changes.
 */
@Composable
fun CouiCheckboxWidget(
    icon: ImageVector? = null,
    title: String? = null,
    description: String? = null,
    enabled: Boolean = true,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val toggleAction = {
        if (enabled) {
            onCheckedChange(!checked)
        }
    }

    BasicComponent(
        title = title,
        summary = description,
        enabled = enabled,
        onClick = toggleAction,
        role = Role.Checkbox,
        startAction = if (icon != null) {
            {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = if (enabled) COUITheme.colorScheme.labelPrimary else COUITheme.colorScheme.disabledNeutral,
                )
            }
        } else {
            null
        },
        endActions = {
            Checkbox(
                state = ToggleableState(value = checked),
                onClick = run {
                    { onCheckedChange(!checked) }
                },
                modifier = Modifier,
                colors = CheckboxDefaults.checkboxColors(),
                enabled = enabled,
            )
        },
    )
}

@Composable
fun CouiMultiApkCheckboxWidget(
    title: String,
    summary: String? = null,
    enabled: Boolean = true,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val minHeight = 64.dp
    val horizontalPadding = 16.dp
    val verticalPadding = 16.dp
    val textToCheckboxPadding = 16.dp
    val textSpacing = 2.dp

    val toggleAction = {
        if (enabled) {
            onCheckedChange(!checked)
        }
    }

    val contentAlpha = if (enabled) 1f else 0.4f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .sizeIn(minHeight = minHeight)
            .clickable(
                enabled = enabled,
                onClick = toggleAction,
                role = Role.Checkbox,
            )
            .padding(
                start = horizontalPadding,
                end = horizontalPadding,
                top = verticalPadding,
                bottom = verticalPadding,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(textSpacing),
        ) {
            Text(
                text = title,
                style = COUITheme.textStyles.buttonM,
                color = COUITheme.colorScheme.labelPrimary.copy(alpha = contentAlpha),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            summary?.let {
                Text(
                    text = it,
                    style = COUITheme.textStyles.buttonM,
                    color = COUITheme.colorScheme.labelSecondaryVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Box(
            modifier = Modifier.padding(start = textToCheckboxPadding),
        ) {
            Checkbox(
                state = ToggleableState(value = checked),
                onClick = run { { onCheckedChange(!checked) } },
                modifier = Modifier,
                colors = CheckboxDefaults.checkboxColors(),
                enabled = enabled,
            )
        }
    }
}
