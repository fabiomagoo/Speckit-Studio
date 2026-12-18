package com.fabiomagoo.speckitstudio.services

import com.fabiomagoo.speckitstudio.settings.SpecKitStudioSettingsState
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.OSProcessHandler
import com.intellij.execution.process.ProcessAdapter
import com.intellij.execution.process.ProcessEvent
import com.intellij.execution.process.ProcessOutputTypes
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.util.Key
import com.intellij.openapi.vfs.VfsUtil

@Service(Service.Level.PROJECT)
class SpecifyCliService(private val project: Project) {

    fun buildCommandLine(args: List<String>): GeneralCommandLine {
        val settings = SpecKitStudioSettingsState.getInstance(project).state
        val workDir = project.guessProjectDir()?.path
        return GeneralCommandLine(settings.specifyExecutablePath)
            .withParameters(args)
            .withWorkDirectory(workDir)
    }

    fun runCommand(
        args: List<String>,
        onOutput: (String) -> Unit = {},
        onFinished: (exitCode: Int) -> Unit = {}
    ) {
        val commandLine = buildCommandLine(args)
        try {
            val handler = OSProcessHandler(commandLine)
            handler.addProcessListener(object : ProcessAdapter() {
                override fun onTextAvailable(event: ProcessEvent, outputType: Key<*>) {
                    if (outputType == ProcessOutputTypes.STDOUT || outputType == ProcessOutputTypes.STDERR) {
                        onOutput(event.text)
                    }
                }

                override fun processTerminated(event: ProcessEvent) {
                    val projectDir = project.guessProjectDir()
                    if (projectDir != null) {
                        VfsUtil.markDirtyAndRefresh(true, true, true, projectDir)
                    }
                    onFinished(event.exitCode)
                }
            })
            handler.startNotify()
        } catch (e: Exception) {
            NotificationGroupManager.getInstance()
                .getNotificationGroup("SpecKit Studio Notifications")
                .createNotification(
                    "SpecKit Studio",
                    "Erro ao executar '${commandLine.commandLineString}': ${e.message}",
                    NotificationType.ERROR
                )
                .notify(project)
            onFinished(-1)
        }
    }

    companion object {
        fun getInstance(project: Project): SpecifyCliService = project.service()
    }
}
