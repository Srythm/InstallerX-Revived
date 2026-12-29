// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.ui

import com.rosan.installer.domain.settings.model.config.InstallMode
import com.rosan.installer.ui.family.coui.installer.fullscreen.FullScreenPage
import com.rosan.installer.ui.family.coui.installer.fullscreen.FullScreenSubPage
import com.rosan.installer.ui.family.coui.installer.fullscreen.StageBucket
import com.rosan.installer.ui.family.coui.installer.fullscreen.fullScreenPreviousVersion
import com.rosan.installer.ui.family.coui.installer.fullscreen.fullScreenProgress
import com.rosan.installer.ui.family.coui.installer.fullscreen.fullScreenVersion
import com.rosan.installer.ui.family.coui.installer.fullscreen.stageBucketOf
import com.rosan.installer.ui.feature.installer.InstallerStage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CouiFullScreenStateTest {
    @Test
    fun versionComparisonAppearsOnlyWhenKnownVersionFieldsChange() {
        assertNull(fullScreenPreviousVersion("1.8", 15, null, null, hideIdenticalComparisons = true))
        assertNull(fullScreenPreviousVersion("1.8", 15, "1.8", 15, hideIdenticalComparisons = true))
        assertNull(fullScreenPreviousVersion("1.8", 15, null, 15, hideIdenticalComparisons = true))
        assertEquals("1.4.1 (8)", fullScreenPreviousVersion("1.8", 15, "1.4.1", 8, hideIdenticalComparisons = true))
        assertEquals("1.8 (15)", fullScreenPreviousVersion("1.4.1", 8, "1.8", 15, hideIdenticalComparisons = true))
        assertEquals("1.8 (14)", fullScreenPreviousVersion("1.8", 15, "1.8", 14, hideIdenticalComparisons = true))
        assertEquals("14", fullScreenPreviousVersion("1.8", 15, null, 14, hideIdenticalComparisons = true))
        assertEquals("15", fullScreenVersion("", 15))
    }

    @Test
    fun identicalComparisonShowsKnownPreviousVersionWhenEnabled() {
        assertEquals("1.8 (15)", fullScreenPreviousVersion("1.8", 15, "1.8", 15, hideIdenticalComparisons = false))
        assertEquals("15", fullScreenPreviousVersion("1.8", 15, null, 15, hideIdenticalComparisons = false))
        assertNull(fullScreenPreviousVersion("1.8", 15, " ", null, hideIdenticalComparisons = false))
    }

    @Test
    fun resolvingAndAnalysingShareTheEarlyLoadingBucket() {
        assertEquals(StageBucket.EarlyLoading, stageBucketOf(InstallerStage.Resolving))
        assertEquals(StageBucket.EarlyLoading, stageBucketOf(InstallerStage.Analysing))
        assertEquals(StageBucket.Prepare, stageBucketOf(InstallerStage.InstallPrepare))
        assertEquals(StageBucket.StatusRing, stageBucketOf(InstallerStage.Preparing(0f)))
    }

    @Test
    fun unknownProgressIsNotConfusedWithZero() {
        assertNull(fullScreenProgress(null))
        assertNull(fullScreenProgress(-1f))
        assertNull(fullScreenProgress(Float.NaN))
        assertNull(fullScreenProgress(Float.POSITIVE_INFINITY))
        assertEquals(0f, fullScreenProgress(0f)!!, 0f)
        assertEquals(0.5f, fullScreenProgress(0.5f)!!, 0f)
        assertEquals(1f, fullScreenProgress(1f)!!, 0f)
    }

    @Test
    fun progressAndModuleOutputDoNotRestartPageTransitions() {
        val preparing = FullScreenPage(InstallerStage.Preparing(0f), "Preparing", progress = 0f)
        val advanced = preparing.copy(stage = InstallerStage.Preparing(0.6f), progress = 0.6f)
        assertEquals(preparing.key, advanced.key)

        val module = FullScreenPage(InstallerStage.InstallingModule(listOf("Starting")), "Installing")
        val finished = module.copy(
            stage = InstallerStage.InstallingModule(listOf("Starting", "ERROR: Failed"), isFinished = true, failed = true),
            title = "Failed",
        )
        assertEquals(module.key, finished.key)
    }

    @Test
    fun stageAndSubpageChangesHaveDistinctTransitionKeys() {
        val main = FullScreenPage(InstallerStage.InstallPrepare, "Prepare")
        val permissions = main.copy(subPage = FullScreenSubPage.Permissions)
        val extendedMenu = main.copy(stage = InstallerStage.InstallExtendedMenu, subPage = FullScreenSubPage.ExtendedMenu)
        val success = main.copy(stage = InstallerStage.InstallSuccess)
        assertNotEquals(main.key, permissions.key)
        assertNotEquals(main.key, extendedMenu.key)
        assertNotEquals(permissions.key, extendedMenu.key)
        assertNotEquals(main.key, success.key)
    }

    @Test
    fun fullScreenInstallModeRemainsSelectable() {
        assertEquals(InstallMode.FullScreen, InstallMode.FullScreen.selectable)
    }
}
