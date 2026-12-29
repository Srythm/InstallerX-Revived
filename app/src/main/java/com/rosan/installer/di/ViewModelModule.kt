// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2023-2026 iamr0s InstallerX Revived contributors
package com.rosan.installer.di

import com.rosan.installer.domain.session.repository.InstallerSessionRepository
import com.rosan.installer.ui.feature.installer.InstallerViewModel
import com.rosan.installer.ui.feature.settings.SettingsSharedViewModel
import com.rosan.installer.ui.feature.settings.config.all.AllViewModel
import com.rosan.installer.ui.feature.settings.config.apply.ApplyViewModel
import com.rosan.installer.ui.feature.settings.config.edit.EditViewModel
import com.rosan.installer.ui.feature.settings.history.HistoryViewModel
import com.rosan.installer.ui.feature.settings.home.HomePageViewModel
import com.rosan.installer.ui.feature.settings.preferred.PreferredViewModel
import com.rosan.installer.ui.feature.settings.preferred.about.AboutViewModel
import com.rosan.installer.ui.feature.settings.preferred.installer.InstallerSettingsViewModel
import com.rosan.installer.ui.feature.settings.preferred.installer.analyzer.AnalyzerSettingsViewModel
import com.rosan.installer.ui.feature.settings.preferred.installer.authorizer.AuthorizerCustViewModel
import com.rosan.installer.ui.feature.settings.preferred.installer.dialog.DialogSettingsViewModel
import com.rosan.installer.ui.feature.settings.preferred.installer.notification.NotificationSettingsViewModel
import com.rosan.installer.ui.feature.settings.preferred.lab.LabSettingsViewModel
import com.rosan.installer.ui.feature.settings.preferred.network.NetworkSettingsViewModel
import com.rosan.installer.ui.feature.settings.preferred.theme.ThemeSettingsViewModel
import com.rosan.installer.ui.feature.settings.preferred.uninstaller.UninstallerSettingsViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::SettingsSharedViewModel)
    viewModelOf(::HomePageViewModel)
    viewModelOf(::HistoryViewModel)
    viewModelOf(::ThemeSettingsViewModel)
    viewModelOf(::InstallerSettingsViewModel)
    viewModelOf(::AuthorizerCustViewModel)
    viewModelOf(::DialogSettingsViewModel)
    viewModelOf(::NotificationSettingsViewModel)
    viewModelOf(::AnalyzerSettingsViewModel)
    viewModelOf(::UninstallerSettingsViewModel)
    viewModelOf(::LabSettingsViewModel)
    viewModelOf(::NetworkSettingsViewModel)
    viewModelOf(::AboutViewModel)

    viewModel {
        AllViewModel(
            repo = get(),
            deleteConfigWithScopes = get(),
            restoreDeletedConfigSnapshot = get(),
            appSettingsRepo = get(),
            ioDispatcher = get(named("IoDispatcher")),
        )
    }

    viewModel {
        PreferredViewModel(
            appSettingsRepo = get(),
            updateRepo = get(),
            systemEnvProvider = get(),
            privilegedProvider = get(),
            setLauncherIcon = get(),
            updateSetting = get(),
            exportBackup = get(),
            prepareBackupRestore = get(),
            restoreBackup = get(),
            ioDispatcher = get(named("IoDispatcher")),
        )
    }

    viewModel { (session: InstallerSessionRepository) ->
        InstallerViewModel(
            session = session,
            get(),
            get(),
            get(),
            get(),
            get(),
        )
    }

    viewModel { (id: Long) ->
        ApplyViewModel(
            id = id,
            appSettingsRepo = get(),
            appRepo = get(),
            systemAppProvider = get(),
            toggleAppTargetConfig = get(),
            updateSetting = get(),
            getAppIcon = get(),
            clearAppIconCache = get(),
            defaultDispatcher = get(named("DefaultDispatcher")),
            ioDispatcher = get(named("IoDispatcher")),
        )
    }

    viewModel { (id: Long?) ->
        EditViewModel(
            id = id,
            appSettingsRepo = get(),
            getConfigDraft = get(),
            saveConfig = get(),
            getAvailableUsers = get(),
            getPackageUid = get(),
            ioDispatcher = get(named("IoDispatcher")),
        )
    }
}
