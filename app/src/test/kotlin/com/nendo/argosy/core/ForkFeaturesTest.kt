package com.nendo.argosy.core

import com.nendo.argosy.ui.components.QuickSettingsPage
import com.nendo.argosy.ui.components.QuickSettingsState
import com.nendo.argosy.ui.components.quickSettingsVisiblePages
import com.nendo.argosy.ui.navigation.NavRing
import com.nendo.argosy.ui.navigation.Screen
import com.nendo.argosy.ui.screens.settings.AmbientAudioState
import com.nendo.argosy.ui.screens.settings.SettingsRailEntry
import com.nendo.argosy.ui.screens.settings.SettingsUiState
import com.nendo.argosy.ui.screens.settings.sections.StorageItem
import com.nendo.argosy.ui.screens.settings.sections.audioSettings
import com.nendo.argosy.ui.screens.settings.sections.createStorageLayoutInfo
import com.nendo.argosy.ui.screens.settings.settingsRailEntries
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ForkFeaturesTest {

    private val withoutMusic = SettingsUiState(ambientAudio = AmbientAudioState(offered = false))

    @Test
    fun `this fork ships with music hidden`() {
        assertFalse(ForkFeatures.MUSIC)
    }

    @Test
    fun `the quick panel has no music page`() {
        assertFalse(QuickSettingsPage.MUSIC in quickSettingsVisiblePages(QuickSettingsState()))
    }

    @Test
    fun `the drawer page editor lists every page but music`() {
        assertEquals(NavRing.PAGES.filterNot { it.route == Screen.Music.route }, NavRing.EDITABLE_PAGES)
    }

    @Test
    fun `audio settings keep only the interface sounds`() {
        val layout = audioSettings.layout
        val sections = layout.buildSections(withoutMusic)

        assertTrue(layout.focusableItems(withoutMusic).isNotEmpty())
        assertEquals(1, sections.size)
        assertFalse(layout.visibleItems(withoutMusic).any { it.key.startsWith("music") || it.key.startsWith("bgm") })
    }

    @Test
    fun `the settings rail leaves out navidrome`() {
        assertEquals(
            settingsRailEntries(SettingsUiState()) - SettingsRailEntry.NAVIDROME,
            settingsRailEntries(withoutMusic)
        )
    }

    @Test
    fun `storage leaves out the music rows`() {
        val info = createStorageLayoutInfo(withoutMusic)
        val visible = info.layout.visibleItems(info.state)

        assertFalse(StorageItem.MusicTile in visible)
        assertFalse(StorageItem.MusicLocation in visible)
    }
}
