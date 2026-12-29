// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 InstallerX Revived contributors
package com.rosan.installer.data.settings.mapper

import com.rosan.installer.domain.settings.model.preferences.theme.UiFamily
import kotlin.test.Test
import kotlin.test.assertEquals

class UiFamilyMapperTest {
    @Test
    fun storedFamilyTakesPrecedenceOverLegacyKey() {
        assertEquals(UiFamily.MATERIAL3, resolveUiFamily(storedFamily = "MATERIAL3", legacyUseCoui = true))
        assertEquals(UiFamily.COUI, resolveUiFamily(storedFamily = "COUI", legacyUseCoui = false))
        assertEquals(UiFamily.COUI, resolveUiFamily(storedFamily = "MIUIX", legacyUseCoui = false))
    }

    @Test
    fun legacyCouiKeySelectsCouiWhenFamilyIsMissing() {
        assertEquals(UiFamily.COUI, resolveUiFamily(storedFamily = null, legacyUseCoui = true))
    }

    @Test
    fun legacyMaterialKeySelectsMaterial3WhenFamilyIsMissing() {
        assertEquals(UiFamily.MATERIAL3, resolveUiFamily(storedFamily = null, legacyUseCoui = false))
    }

    @Test
    fun missingKeysSelectMaterial3() {
        assertEquals(UiFamily.MATERIAL3, resolveUiFamily(storedFamily = null, legacyUseCoui = null))
    }

    @Test
    fun unknownFamilyFallsBackToLegacyKey() {
        assertEquals(UiFamily.COUI, resolveUiFamily(storedFamily = "COLOROS", legacyUseCoui = true))
        assertEquals(UiFamily.MATERIAL3, resolveUiFamily(storedFamily = "COLOROS", legacyUseCoui = null))
    }

    @Test
    fun legacyKeyMirrorsCouiSelection() {
        assertEquals(true, UiFamily.COUI.toLegacyUseCoui())
        assertEquals(false, UiFamily.MATERIAL3.toLegacyUseCoui())
    }
}
