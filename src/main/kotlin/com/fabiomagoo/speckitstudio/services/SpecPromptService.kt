package com.fabiomagoo.speckitstudio.services

import com.fabiomagoo.speckitstudio.SpecKitBundle
import com.fabiomagoo.speckitstudio.settings.ExecutionMode
import com.fabiomagoo.speckitstudio.settings.SpecKitStudioSettingsState
import com.fabiomagoo.speckitstudio.settings.SupportedAgent
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.OSProcessHandler
import com.intellij.execution.process.ProcessEvent
import com.intellij.execution.process.ProcessListener
import com.intellij.execution.process.ProcessOutputTypes
import com.intellij.notification.NotificationAction
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.openapi.options.ShowSettingsUtil
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.util.Key
import com.intellij.openapi.vfs.VfsUtil
import org.jetbrains.plugins.terminal.TerminalToolWindowManager
import java.awt.datatransfer.StringSelection
import java.io.IOException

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
                .split(Regex("""\s+"""))
                .filter { it.isNotEmpty() }
                .map { it.replace("{prompt}", prompt) }
            val exe = tokens.firstOrNull() ?: error(SpecKitBundle.message("agent.command.empty"))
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
            handler.addProcessListener(object : ProcessListener {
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
                        SpecKitBundle.message("agent.finished.success", formatPrompt(phase))
                    } else {
                        SpecKitBundle.message("agent.finished.failed", event.exitCode, buffer.toString().take(200))
                    }
                    notify(message, type)
                    onFinished(event.exitCode)
                }
            })
            handler.startNotify()
        } catch (e: IOException) {
            val notFound = isExecutableNotFound(e)
            val message = if (notFound) {
                SpecKitBundle.message("cli.executable.notFound", commandLine.exePath)
            } else {
                SpecKitBundle.message("agent.error", commandLine.commandLineString, e.message.orEmpty())
            }
            notify(message, NotificationType.ERROR, offerOpenSettings = notFound)
            onFinished(-1)
        } catch (e: Exception) {
            notify(
                SpecKitBundle.message("agent.error", commandLine.commandLineString, e.message.orEmpty()),
                NotificationType.ERROR
            )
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

    private fun isExecutableNotFound(e: IOException): Boolean {
        val msg = e.message.orEmpty()
        return msg.contains("error=2", ignoreCase = true) ||
                msg.contains("No such file or directory", ignoreCase = true) ||
                msg.contains("não pode encontrar o arquivo", ignoreCase = true)
    }

    private fun notify(message: String, type: NotificationType, offerOpenSettings: Boolean = false) {
        val notification = NotificationGroupManager.getInstance()
            .getNotificationGroup("SpecKit Studio Notifications")
            .createNotification(SpecKitBundle.message("notification.title"), message, type)

        if (offerOpenSettings) {
            notification.addAction(
                NotificationAction.createSimpleExpiring(SpecKitBundle.message("notification.action.openSettings")) {
                    ShowSettingsUtil.getInstance()
                        .showSettingsDialog(project, "com.fabiomagoo.speckitstudio.settings")
                }
            )
        }
        notification.notify(project)
    }

    companion object {
        fun getInstance(project: Project): SpecPromptService = project.service()
    }
}
