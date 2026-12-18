package com.fabiomagoo.speckitstudio

import com.fabiomagoo.speckitstudio.settings.SpecKitStudioSettingsState
import com.fabiomagoo.speckitstudio.vfs.SpecKitFileChangeListener
import com.intellij.openapi.vfs.newvfs.events.VFileContentChangeEvent
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class SpecKitFileChangeListenerTest : BasePlatformTestCase() {

    fun testTriggersCallbackOnlyForSpecsFolderWhenAutoRefreshEnabled() {
        val specFile = myFixture.addFileToProject(".specify/001-auth/spec.md", "# Spec").virtualFile
        val otherFile = myFixture.addFileToProject("src/Main.kt", "fun main() {}").virtualFile

        var callbackCount = 0
        val listener = SpecKitFileChangeListener(project) { callbackCount++ }

        val specEvent = VFileContentChangeEvent(this, specFile, 0, 1)
        val otherEvent = VFileContentChangeEvent(this, otherFile, 0, 1)

        listener.after(listOf(specEvent))
        assertEquals(1, callbackCount)

        listener.after(listOf(otherEvent))
        assertEquals(1, callbackCount)

        SpecKitStudioSettingsState.getInstance(project).state.autoRefresh = false
        listener.after(listOf(specEvent))
        assertEquals(1, callbackCount)
    }
}
