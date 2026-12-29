// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui.family.coui.settings.preferred.installer.analyzer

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rosan.installer.R
import com.rosan.installer.ui.family.coui.theme.CouiProgressiveTopBarGlow
import com.rosan.installer.ui.family.coui.theme.getCouiAppBarColor
import com.rosan.installer.ui.family.coui.theme.rememberCouiBlurBackdrop
import com.rosan.installer.ui.family.coui.widgets.CouiBackButton
import com.rosan.installer.ui.family.coui.widgets.CouiSettingsCard
import com.rosan.installer.ui.family.coui.widgets.CouiSwitchWidget
import com.rosan.installer.ui.feature.settings.preferred.installer.analyzer.AnalyzerSettingsAction
import com.rosan.installer.ui.feature.settings.preferred.installer.analyzer.AnalyzerSettingsViewModel
import com.rosan.installer.ui.navigation.LocalNavigator
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SmallTitle
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import org.koin.androidx.compose.koinViewModel
import top.yukonga.miuix.kmp.blur.layerBackdrop

@Composable
fun CouiAnalyzerSettingsPage(useBlur: Boolean, viewModel: AnalyzerSettingsViewModel = koinViewModel()) {
    val navigator = LocalNavigator.current
    val uiState by viewModel.state.collectAsStateWithLifecycle()
    val scrollBehavior = COUIScrollBehavior()

    val layoutDirection = LocalLayoutDirection.current
    val horizontalSafeInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal).asPaddingValues()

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
                title = stringResource(R.string.analyzer_settings),
                navigationIcon = {
                    CouiBackButton(onClick = { navigator.pop() })
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { paddingValues ->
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
            item { SmallTitle(stringResource(R.string.installer_settings_signature_check)) }
            item {
                CouiSettingsCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                ) {
                    CouiSwitchWidget(
                        title = stringResource(R.string.config_check_app_signature),
                        description = stringResource(R.string.config_check_app_signature_desc),
                        checked = uiState.checkAppSignature,
                        onCheckedChange = { viewModel.dispatch(AnalyzerSettingsAction.ChangeCheckAppSignature(it)) },
                    )

                    AnimatedVisibility(
                        visible = uiState.checkAppSignature,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        CouiSwitchWidget(
                            title = stringResource(R.string.config_check_source_stamp),
                            description = stringResource(R.string.config_check_source_stamp_desc),
                            checked = uiState.checkSourceStamp,
                            onCheckedChange = {
                                viewModel.dispatch(AnalyzerSettingsAction.ChangeCheckSourceStamp(it))
                            },
                        )
                    }

                    AnimatedVisibility(
                        visible = uiState.checkAppSignature,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        CouiSwitchWidget(
                            title = stringResource(R.string.config_show_signature_info_on_match),
                            description = stringResource(R.string.config_show_signature_info_on_match_desc),
                            checked = uiState.showSignatureInfoOnMatch,
                            onCheckedChange = {
                                viewModel.dispatch(AnalyzerSettingsAction.ChangeShowSignatureInfoOnMatch(it))
                            },
                        )
                    }

                    AnimatedVisibility(
                        visible = uiState.checkAppSignature,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        CouiSwitchWidget(
                            title = stringResource(R.string.config_show_signature_details),
                            description = stringResource(R.string.config_show_signature_details_desc),
                            checked = uiState.showSignatureDetails,
                            onCheckedChange = {
                                viewModel.dispatch(AnalyzerSettingsAction.ChangeShowSignatureDetails(it))
                            },
                        )
                    }
                }
            }

            item { SmallTitle(stringResource(R.string.installer_settings_architecture_detection)) }
            item {
                CouiSettingsCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                ) {
                    CouiSwitchWidget(
                        title = stringResource(R.string.config_show_architecture_info),
                        description = stringResource(R.string.config_show_architecture_info_desc),
                        checked = uiState.showArchitectureInfo,
                        onCheckedChange = { viewModel.dispatch(AnalyzerSettingsAction.ChangeShowArchitectureInfo(it)) },
                    )

                    AnimatedVisibility(
                        visible = uiState.showArchitectureInfo,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        CouiSwitchWidget(
                            title = stringResource(R.string.config_scan_bundle_architectures),
                            description = stringResource(R.string.config_scan_bundle_architectures_desc),
                            checked = uiState.scanBundleArchitectures,
                            onCheckedChange = { viewModel.dispatch(AnalyzerSettingsAction.ChangeScanBundleArchitectures(it)) },
                        )
                    }
                }
            }

            item { SmallTitle(stringResource(R.string.installer_settings_xposed_detection)) }
            item {
                CouiSettingsCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp),
                ) {
                    CouiSwitchWidget(
                        title = stringResource(R.string.config_detect_xposed_module),
                        description = stringResource(R.string.config_detect_xposed_module_desc),
                        checked = uiState.detectXposedModule,
                        onCheckedChange = { viewModel.dispatch(AnalyzerSettingsAction.ChangeDetectXposedModule(it)) },
                    )

                    AnimatedVisibility(
                        visible = uiState.detectXposedModule,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically(),
                    ) {
                        CouiSwitchWidget(
                            title = stringResource(R.string.config_quick_open_lsposed),
                            description = stringResource(R.string.config_quick_open_lsposed_desc),
                            checked = uiState.quickOpenLSPosed,
                            onCheckedChange = { viewModel.dispatch(AnalyzerSettingsAction.ChangeQuickOpenLSPosed(it)) },
                        )
                    }
                }
            }
            item { Spacer(Modifier.navigationBarsPadding()) }
        }
    }
}
