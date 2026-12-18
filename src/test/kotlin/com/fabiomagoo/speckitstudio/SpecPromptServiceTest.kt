package com.fabiomagoo.speckitstudio

import com.fabiomagoo.speckitstudio.services.SpecPromptService
import com.fabiomagoo.speckitstudio.settings.ExecutionMode
import com.fabiomagoo.speckitstudio.settings.SpecKitStudioSettingsState
import com.fabiomagoo.speckitstudio.settings.SupportedAgent
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.awt.datatransfer.DataFlavor

class SpecPromptServiceTest : BasePlatformTestCase() {

    fun testFormatAndCopyPromptToClipboard() {
        val service = SpecPromptService.getInstance(project)
        val prompt = service.formatPrompt("plan")

        assertEquals("/speckit.plan", prompt)

        service.copyToClipboard(prompt)
        val clipboardContent = CopyPasteManager.getInstance()
            .getContents<String>(DataFlavor.stringFlavor)

        assertEquals("/speckit.plan", clipboardContent)
    }

    fun testBuildAgentCommandLineForClaude() {
        val settings = SpecKitStudioSettingsState.getInstance(project).state
        settings.executionMode = ExecutionMode.CLI_AGENT
        settings.selectedAgent = SupportedAgent.CLAUDE

        val cmd = SpecPromptService.getInstance(project).buildAgentCommandLine("specify")

        assertEquals("claude", cmd.exePath)
        assertEquals(listOf("-p", "/speckit.specify"), cmd.parametersList.list)
    }

    fun testBuildAgentCommandLineForCustomAgent() {
        val settings = SpecKitStudioSettingsState.getInstance(project).state
        settings.executionMode = ExecutionMode.CLI_AGENT
        settings.selectedAgent = SupportedAgent.CUSTOM
        settings.customAgentCommand = "my-ai --prompt {prompt}"

        val cmd = SpecPromptService.getInstance(project).buildAgentCommandLine("tasks")

        assertEquals("my-ai", cmd.exePath)
        assertEquals(listOf("--prompt", "/speckit.tasks"), cmd.parametersList.list)
    }
}
