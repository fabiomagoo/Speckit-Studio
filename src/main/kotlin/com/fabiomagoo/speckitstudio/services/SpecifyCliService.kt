package com.fabiomagoo.speckitstudio.services

import com.fabiomagoo.speckitstudio.SpecKitBundle
import com.fabiomagoo.speckitstudio.settings.SpecKitStudioSettingsState
import com.fabiomagoo.speckitstudio.setup.SpecifySetupService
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
import com.intellij.openapi.options.ShowSettingsUtil
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.util.Key
import com.intellij.openapi.vfs.VfsUtil
import java.io.IOException

@Service(Service.Level.PROJECT)
class SpecifyCliService(private val project: Project) {

    fun buildCommandLine(args: List<String>): GeneralCommandLine {
        val settings = SpecKitStudioSettingsState.getInstance(project).state
        val executable = settings.specifyExecutablePath.ifBlank { "specify" }
        return GeneralCommandLine(executable)
            .withParameters(args)
            .withWorkDirectory(project.guessProjectDir()?.path)
    }

    fun runCommand(
        args: List<String>,
        onOutput: (String) -> Unit = {},
        onFinished: (exitCode: Int, output: String) -> Unit = { _, _ -> }
    ) {
        val commandLine = buildCommandLine(args)
        val outputBuffer = StringBuilder()

        try {
            val handler = OSProcessHandler(commandLine)
            handler.addProcessListener(object : ProcessListener {
                override fun onTextAvailable(event: ProcessEvent, outputType: Key<*>) {
                    if (outputType == ProcessOutputTypes.STDOUT || outputType == ProcessOutputTypes.STDERR) {
                        outputBuffer.append(event.text)
                        onOutput(event.text)
                    }
                }

                override fun processTerminated(event: ProcessEvent) {
                    val projectDir = project.guessProjectDir()
                    if (projectDir != null) {
                        VfsUtil.markDirtyAndRefresh(true, true, true, projectDir)
                    }
                    val output = outputBuffer.toString()
                    if (event.exitCode == 0) {
                        notify(
                            SpecKitBundle.message("cli.command.success", commandLine.commandLineString),
                            NotificationType.INFORMATION
                        )
                    } else {
                        notify(
                            SpecKitBundle.message(
                                "cli.command.failed",
                                commandLine.commandLineString,
                                event.exitCode,
                                output.take(300)
                            ),
                            NotificationType.ERROR
                        )
                    }
                    onFinished(event.exitCode, output)
                }
            })
            handler.startNotify()
        } catch (e: IOException) {
            val notFound = isExecutableNotFound(e)
            val message = if (notFound) {
                SpecKitBundle.message("cli.executable.notFound", commandLine.exePath)
            } else {
                SpecKitBundle.message("cli.command.error", commandLine.commandLineString, e.message.orEmpty())
            }
            notify(
                message,
                NotificationType.ERROR,
                offerOpenSettings = notFound,
                offerAutoInstall = notFound
            )
            onFinished(-1, e.message.orEmpty())
        } catch (e: Exception) {
            notify(
                SpecKitBundle.message("cli.command.error", commandLine.commandLineString, e.message.orEmpty()),
                NotificationType.ERROR
            )
            onFinished(-1, e.message.orEmpty())
        }
    }

    private fun isExecutableNotFound(e: IOException): Boolean {
        val msg = e.message.orEmpty()
        return msg.contains("error=2", ignoreCase = true) ||
                msg.contains("No such file or directory", ignoreCase = true) ||
                msg.contains("não pode encontrar o arquivo", ignoreCase = true)
    }

    private fun notify(
        message: String,
        type: NotificationType,
        offerOpenSettings: Boolean = false,
        offerAutoInstall: Boolean = false
    ) {
        val notification = NotificationGroupManager.getInstance()
            .getNotificationGroup("SpecKit Studio Notifications")
            .createNotification(SpecKitBundle.message("notification.title"), message, type)

        if (offerAutoInstall) {
            notification.addAction(
                NotificationAction.createSimpleExpiring(SpecKitBundle.message("notification.action.installCli")) {
                    SpecifySetupService.getInstance(project).runGuidedSetup()
                }
            )
        }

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
        fun getInstance(project: Project): SpecifyCliService = project.service()
    }
}
