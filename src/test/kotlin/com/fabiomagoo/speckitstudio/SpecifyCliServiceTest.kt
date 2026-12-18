package com.fabiomagoo.speckitstudio

import com.fabiomagoo.speckitstudio.services.SpecifyCliService
import com.fabiomagoo.speckitstudio.settings.SpecKitStudioSettingsState
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class SpecifyCliServiceTest : BasePlatformTestCase() {

    fun testBuildCommandLineUsesConfiguredExecutable() {
        val settings = SpecKitStudioSettingsState.getInstance(project).state
        settings.specifyExecutablePath = "/custom/bin/specify"

        val cmd = SpecifyCliService.getInstance(project).buildCommandLine(listOf("init", "--here"))

        assertEquals("/custom/bin/specify", cmd.exePath)
        assertEquals(listOf("init", "--here"), cmd.parametersList.list)
    }
}
