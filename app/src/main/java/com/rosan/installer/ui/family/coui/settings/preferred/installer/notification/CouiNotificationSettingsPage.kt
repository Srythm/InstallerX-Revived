// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.settings.preferred.installer.notification

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.domain.device.provider.DeviceCapabilityProvider
import com.rosan.installer.ui.family.coui.theme.CouiProgressiveTopBarGlow
import com.rosan.installer.ui.family.coui.theme.getCouiAppBarColor
import com.rosan.installer.ui.family.coui.theme.rememberCouiBlurBackdrop
import com.rosan.installer.ui.family.coui.widgets.CouiBackButton
import com.rosan.installer.ui.family.coui.widgets.CouiIntNumberPickerWidget
import com.rosan.installer.ui.family.coui.widgets.CouiPopupBlurScope
import com.rosan.installer.ui.family.coui.widgets.CouiSwitchWidget
import com.rosan.installer.ui.feature.settings.preferred.installer.notification.NotificationSettingsAction
import com.rosan.installer.ui.feature.settings.preferred.installer.notification.NotificationSettingsViewModel
import com.rosan.installer.ui.feature.settings.preferred.installer.notification.NotificationStyle
import com.rosan.installer.ui.navigation.LocalNavigator
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.DropdownItem
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.preference.OverlaySpinnerPreference
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import top.yukonga.miuix.kmp.blur.layerBackdrop

@Composable
fun CouiNotificationSettingsPage(useBlur: Boolean, viewModel: NotificationSettingsViewModel = koinViewModel()) {
    val navigator = LocalNavigator.current
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val capabilityProvider = koinInject<DeviceCapabilityProvider>()

    val scrollBehavior = COUIScrollBehavior()

    val layoutDirection = LocalLayoutDirection.current
    val horizontalSafeInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()

    val isModernEligible = Build.VERSION.SDK_INT >= Build.VERSION_CODES.BAKLAVA
    val isMiIslandSupported = capabilityProvider.isSupportMiIsland

    // Dynamically build dropdown options based on device capabilities
    val styleOptions = remember(isModernEligible, isMiIslandSupported) {
        val list = mutableListOf(NotificationStyle.STANDARD)
        if (isModernEligible) list.add(NotificationStyle.LIVE_ACTIVITY)
        if (isMiIslandSupported) list.add(NotificationStyle.MI_ISLAND)
        list
    }

    val styleNames = styleOptions.map { style ->
        when (style) {
            NotificationStyle.STANDARD -> stringResource(R.string.notification_style_standard)
            NotificationStyle.LIVE_ACTIVITY -> stringResource(R.string.notification_style_live_activity)
            NotificationStyle.MI_ISLAND -> stringResource(R.string.notification_style_mi_island)
        }
    }

    // Convert the string list to DropdownItem list for OverlaySpinnerPreference
    val spinnerEntries = remember(styleNames) {
        styleNames.map { DropdownItem(text = it) }
    }

    val activeStyle = if (styleOptions.contains(uiState.currentStyle)) {
        uiState.currentStyle
    } else {
        NotificationStyle.STANDARD
    }
    val selectedIndex = styleOptions.indexOf(activeStyle).coerceAtLeast(0)

    val topBarBackdrop = rememberCouiBlurBackdrop(useBlur)

    Scaffold(
        topBar = {
            TopAppBar(
                color = topBarBackdrop.getCouiAppBarColor(),
                glow = if (topBarBackdrop != null) {
                    { CouiProgressiveTopBarGlow(backdrop = topBarBackdrop) }
                } else {
                    null
                },
                title = stringResource(R.string.notification_settings),
                navigationIcon = {
                    CouiBackButton(onClick = { navigator.pop() })
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { paddingValues ->
        CouiPopupBlurScope(topBarBackdrop) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .then(topBarBackdrop?.let { Modifier.layerBackdrop(it) } ?: Modifier)
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    start = horizontalSafeInsets.calculateStartPadding(layoutDirection),
                    top = paddingValues.calculateTopPadding(),
                    end = horizontalSafeInsets.calculateEndPadding(layoutDirection),
                ),
                overscrollEffect = null,
            ) {
                item { Spacer(modifier = Modifier.size(12.dp)) }
                item { SmallTitle(stringResource(R.string.notification_style)) }

                item {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 12.dp),
                    ) {
                        // 1. Notification style dropdown
                        val isStyleSelectionEnabled = isModernEligible || isMiIslandSupported

                        OverlaySpinnerPreference(
                            title = stringResource(R.string.notification_style),
                            // Show "unsupported" only if no advanced styles are available
                            summary = if (isStyleSelectionEnabled) {
                                styleNames.getOrNull(selectedIndex) ?: ""
                            } else {
                                stringResource(R.string.notification_style_unsupported_desc)
                            },
                            enabled = isStyleSelectionEnabled,
                            items = spinnerEntries,
                            selectedIndex = selectedIndex,
                            onSelectedIndexChange = { index ->
                                val selectedStyle = styleOptions[index]
                                viewModel.dispatch(NotificationSettingsAction.ChangeStyle(selectedStyle))
                            },
                        )
                        // 2. Mi Island bypass restriction (animated visibility)
                        AnimatedVisibility(
                            visible = activeStyle == NotificationStyle.MI_ISLAND,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically(),
                        ) {
                            CouiSwitchWidget(
                                title = stringResource(id = R.string.lab_mi_island_bypass_restriction),
                                description = stringResource(id = R.string.lab_mi_island_bypass_restriction_desc),
                                checked = uiState.miIslandBypassRestriction,
                                onCheckedChange = {
                                    viewModel.dispatch(NotificationSettingsAction.ChangeMiIslandBypassRestriction(it))
                                },
                            )
                        }
                        // 3. Mi Island network blocking duration (animated visibility)
                        AnimatedVisibility(
                            visible = activeStyle == NotificationStyle.MI_ISLAND && uiState.miIslandBypassRestriction,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically(),
                        ) {
                            CouiIntNumberPickerWidget(
                                title = stringResource(R.string.lab_mi_island_countdown),
                                description = stringResource(R.string.lab_mi_island_countdown_desc),
                                value = uiState.miIslandBlockingInterval,
                                startInt = 50,
                                endInt = 350,
                            ) {
                                viewModel.dispatch(NotificationSettingsAction.ChangeMiIslandBlockingInterval(it))
                            }
                        }
                        // 4. Mi Island outer glow (animated visibility)
                        AnimatedVisibility(
                            visible = activeStyle == NotificationStyle.MI_ISLAND,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically(),
                        ) {
                            CouiSwitchWidget(
                                title = stringResource(id = R.string.lab_mi_island_outer_glow),
                                description = stringResource(id = R.string.lab_mi_island_outer_glow_desc),
                                checked = uiState.miIslandOuterGlow,
                                onCheckedChange = {
                                    viewModel.dispatch(NotificationSettingsAction.ChangeMiIslandOuterGlow(it))
                                },
                            )
                        }
                    }
                }
                item { SmallTitle(stringResource(R.string.config_label_preferences)) }
                item {
                    Card(
                        modifier = Modifier
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 12.dp),
                    ) {
                        // 3. Show dialog when pressing notification
                        CouiSwitchWidget(
                            title = stringResource(id = R.string.show_dialog_when_pressing_notification),
                            description = stringResource(id = R.string.change_notification_touch_behavior),
                            checked = uiState.showDialogOnPress,
                            onCheckedChange = {
                                viewModel.dispatch(NotificationSettingsAction.ChangeShowDialogOnPress(it))
                            },
                        )

                        // 4. Auto-clear success notification time
                        CouiAutoClearNotificationTimeWidget(
                            currentValue = uiState.successAutoClearSeconds,
                            onValueChange = { seconds ->
                                viewModel.dispatch(NotificationSettingsAction.ChangeAutoClearSeconds(seconds))
                            },
                        )
                    }
                }

                item { Spacer(Modifier.navigationBarsPadding()) }
            }
        }
    }
}

/**
 * Widget for selecting notification auto-clear time.
 */
@Composable
private fun CouiAutoClearNotificationTimeWidget(modifier: Modifier = Modifier, currentValue: Int, onValueChange: (Int) -> Unit) {
    val context = LocalContext.current
    val options = remember { listOf(0, 3, 5, 10, 15, 20, 30) } // 0 means "Never"

    val entries = remember(options) {
        options.map { time ->
            val text = if (time == 0) {
                context.getString(R.string.installer_settings_auto_clear_time_never)
            } else {
                context.getString(R.string.installer_settings_auto_clear_time_seconds_format, time)
            }
            DropdownItem(text = text)
        }
    }

    val selectedIndex = remember(currentValue, options) {
        options.indexOf(currentValue).coerceAtLeast(0)
    }

    OverlaySpinnerPreference(
        modifier = modifier,
        title = stringResource(id = R.string.installer_settings_auto_clear_success_notification),
        summary = stringResource(id = R.string.installer_settings_auto_clear_success_notification_desc),
        items = entries,
        selectedIndex = selectedIndex,
        onSelectedIndexChange = { newIndex ->
            val newValue = options[newIndex]
            if (currentValue != newValue) {
                onValueChange(newValue)
            }
        },
    )
}
