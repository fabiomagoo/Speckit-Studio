package com.fabiomagoo.speckitstudio.services

import com.fabiomagoo.speckitstudio.settings.ExecutionMode
import com.fabiomagoo.speckitstudio.settings.SpecKitStudioSettingsState
import com.fabiomagoo.speckitstudio.settings.SupportedAgent
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.OSProcessHandler
import com.intellij.execution.process.ProcessAdapter
import com.intellij.execution.process.ProcessEvent
import com.intellij.execution.process.ProcessOutputTypes
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.util.Key
import com.intellij.openapi.vfs.VfsUtil
import org.jetbrains.plugins.terminal.TerminalToolWindowManager
import java.awt.datatransfer.StringSelection

@Service(Service.Level.PROJECT)
class SpecPromptService(private val project: Project) {

    fun formatPrompt(phase: String): String = "/speckit.$phase"

    fun buildAgentCommandLine(phase: String): GeneralCommandLine {
        val prompt = formatPrompt(phase)
        val settings = SpecKitStudioSettingsState.getInstance(project).state
        val workDir = project.guessProjectDir()?.path

        if (settings.selectedAgent == SupportedAgent.CUSTOM) {
            val tokens = settings.customAgentCommand
                .trim()
                .split(Regex("\\s+"))
                .filter { it.isNotEmpty() }
                .map { it.replace("{prompt}", prompt) }
            val exe = tokens.firstOrNull() ?: error("Comando customizado vazio")
            val args = tokens.drop(1)
            return GeneralCommandLine(exe).withParameters(args).withWorkDirectory(workDir)
        }

        return GeneralCommandLine(settings.selectedAgent.executable)
            .withParameters(settings.selectedAgent.argsPrefix + prompt)
            .withWorkDirectory(workDir)
    }

    fun copyToClipboard(text: String) {
        CopyPasteManager.getInstance().setContents(StringSelection(text))
    }

    fun sendToTerminal(command: String) {
        val manager = TerminalToolWindowManager.getInstance(project)
        val existingWidget = manager.terminalWidgets.firstOrNull()
        if (existingWidget != null) {
            existingWidget.sendCommandToExecute(command)
        } else {
            val workingDir = project.guessProjectDir()?.path
            val widget = manager.createShellWidget(workingDir, "SpecKit Studio", true, true)
            widget.sendCommandToExecute(command)
        }
    }

    fun runAgentInternally(
        phase: String,
        onOutput: (String) -> Unit = {},
        onFinished: (exitCode: Int) -> Unit = {}
    ) {
        val commandLine = buildAgentCommandLine(phase)
        val buffer = StringBuilder()

        try {
            val handler = OSProcessHandler(commandLine)
            handler.addProcessListener(object : ProcessAdapter() {
                override fun onTextAvailable(event: ProcessEvent, outputType: Key<*>) {
                    if (outputType == ProcessOutputTypes.STDOUT || outputType == ProcessOutputTypes.STDERR) {
                        buffer.append(event.text)
                        onOutput(event.text)
                    }
                }

                override fun processTerminated(event: ProcessEvent) {
                    val projectDir = project.guessProjectDir()
                    if (projectDir != null) {
                        VfsUtil.markDirtyAndRefresh(true, true, true, projectDir)
                    }
                    val type = if (event.exitCode == 0) NotificationType.INFORMATION else NotificationType.ERROR
                    val message = if (event.exitCode == 0) {
                        "Agente finalizado com sucesso (${formatPrompt(phase)})."
                    } else {
                        "Agente encerrou com código ${event.exitCode}: ${buffer.toString().take(200)}"
                    }
                    notify(message, type)
                    onFinished(event.exitCode)
                }
            })
            handler.startNotify()
        } catch (e: Exception) {
            notify("Erro ao executar '${commandLine.commandLineString}': ${e.message}", NotificationType.ERROR)
            onFinished(-1)
        }
    }

    fun dispatchPhase(phase: String) {
        val settings = SpecKitStudioSettingsState.getInstance(project).state
        val prompt = formatPrompt(phase)
        copyToClipboard(prompt)

        when (settings.executionMode) {
            ExecutionMode.CLIPBOARD_ONLY -> Unit
            ExecutionMode.ACTIVE_SHELL -> sendToTerminal(prompt)
            ExecutionMode.CLI_AGENT -> runAgentInternally(phase)
        }
    }

    private fun notify(message: String, type: NotificationType) {
        NotificationGroupManager.getInstance()
            .getNotificationGroup("SpecKit Studio Notifications")
            .createNotification("SpecKit Studio", message, type)
            .notify(project)
    }

    companion object {
        fun getInstance(project: Project): SpecPromptService = project.service()
    }
}
