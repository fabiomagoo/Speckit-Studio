package com.fabiomagoo.speckitstudio.setup

import com.fabiomagoo.speckitstudio.SpecKitBundle
import com.fabiomagoo.speckitstudio.services.SpecifyCliService
import com.fabiomagoo.speckitstudio.settings.SpecKitStudioSettingsState
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.OSProcessHandler
import com.intellij.execution.process.ProcessEvent
import com.intellij.execution.process.ProcessListener
import com.intellij.execution.process.ProcessOutputTypes
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.util.Key
import java.io.File
import java.io.IOException

@Service(Service.Level.PROJECT)
class SpecifySetupService(private val project: Project) {

    /**
     * Fluxo guiado de instalação com confirmação do usuário em cada etapa
     * e callback de evolução para o painel central.
     */
    fun runGuidedSetup(
        onLog: (String) -> Unit = {},
        onStepChanged: (step: SetupStep, status: String) -> Unit = { _, _ -> },
        onFinished: (Boolean) -> Unit = {}
    ) {
        onStepChanged(SetupStep.CHECK_UV, "Verificando se 'uv' está instalado...")
        onLog("> uv --version\n")

        ApplicationManager.getApplication().executeOnPooledThread {
            val hasUv = isCommandAvailable("uv", listOf("--version"))

            ApplicationManager.getApplication().invokeLater {
                if (!hasUv) {
                    val confirmUv = askConfirmation(
                        SpecKitBundle.message("setup.step.uv.title"),
                        SpecKitBundle.message("setup.step.uv.confirm")
                    )
                    if (!confirmUv) {
                        onLog(SpecKitBundle.message("setup.cancelled") + "\n")
                        onFinished(false)
                        return@invokeLater
                    }

                    onStepChanged(SetupStep.INSTALL_UV, SpecKitBundle.message("setup.step.uv.running"))
                    onLog("> pip install uv\n")
                    runRawCommand(
                        GeneralCommandLine("pip", "install", "uv")
                            .withWorkDirectory(project.guessProjectDir()?.path),
                        onOutput = onLog
                    ) { uvExit, _ ->
                        if (uvExit != 0) {
                            onLog(SpecKitBundle.message("setup.step.uv.failed", uvExit) + "\n")
                            onFinished(false)
                            return@runRawCommand
                        }
                        onLog(SpecKitBundle.message("setup.step.uv.done") + "\n\n")
                        continueWithSpecifyInstall(onLog, onStepChanged, onFinished)
                    }
                } else {
                    onStepChanged(SetupStep.CHECK_UV, SpecKitBundle.message("setup.step.uv.found"))
                    onLog(SpecKitBundle.message("setup.step.uv.found") + "\n\n")
                    continueWithSpecifyInstall(onLog, onStepChanged, onFinished)
                }
            }
        }
    }

    private fun continueWithSpecifyInstall(
        onLog: (String) -> Unit,
        onStepChanged: (SetupStep, String) -> Unit,
        onFinished: (Boolean) -> Unit
    ) {
        ApplicationManager.getApplication().invokeLater {
            val confirmSpecify = askConfirmation(
                SpecKitBundle.message("setup.step.specify.title"),
                SpecKitBundle.message("setup.step.specify.confirm")
            )
            if (!confirmSpecify) {
                onLog(SpecKitBundle.message("setup.cancelled") + "\n")
                onFinished(false)
                return@invokeLater
            }

            onStepChanged(SetupStep.INSTALL_SPECIFY, SpecKitBundle.message("setup.step.specify.running"))
            onLog("> uv tool install specify-cli --from git+https://github.com/github/spec-kit.git\n")
            runRawCommand(
                GeneralCommandLine("uv")
                    .withParameters(
                        "tool", "install", "specify-cli",
                        "--from", "git+https://github.com/github/spec-kit.git"
                    )
                    .withWorkDirectory(project.guessProjectDir()?.path),
                onOutput = onLog
            ) { exitCode, _ ->
                if (exitCode != 0) {
                    onLog(SpecKitBundle.message("cli.install.failed", exitCode, "") + "\n")
                    onFinished(false)
                    return@runRawCommand
                }
                resolveInstalledExecutablePath()?.let { resolvedPath ->
                    SpecKitStudioSettingsState.getInstance(project).state.specifyExecutablePath = resolvedPath
                    onLog(SpecKitBundle.message("setup.step.specify.pathConfigured", resolvedPath) + "\n")
                }
                onLog(SpecKitBundle.message("cli.install.success") + "\n\n")
                continueWithInitProject(onLog, onStepChanged, onFinished)
            }
        }
    }

    private fun continueWithInitProject(
        onLog: (String) -> Unit,
        onStepChanged: (SetupStep, String) -> Unit,
        onFinished: (Boolean) -> Unit
    ) {
        ApplicationManager.getApplication().invokeLater {
            val confirmInit = askConfirmation(
                SpecKitBundle.message("setup.step.init.title"),
                SpecKitBundle.message("setup.step.init.confirm")
            )
            if (!confirmInit) {
                onLog(SpecKitBundle.message("setup.cancelled") + "\n")
                onFinished(false)
                return@invokeLater
            }

            onStepChanged(SetupStep.INIT_PROJECT, SpecKitBundle.message("setup.step.init.running"))
            onLog("> specify init\n")
            SpecifyCliService.getInstance(project).runCommand(listOf("init"), onOutput = onLog) { exitCode, _ ->
                if (exitCode == 0) {
                    onLog(SpecKitBundle.message("setup.step.init.done") + "\n")
                    onFinished(true)
                } else {
                    onLog(SpecKitBundle.message("setup.step.init.failed", exitCode) + "\n")
                    onFinished(false)
                }
            }
        }
    }

    private fun runRawCommand(
        commandLine: GeneralCommandLine,
        onOutput: (String) -> Unit,
        onFinished: (exitCode: Int, output: String) -> Unit
    ) {
        ProgressManager.getInstance().run(object : Task.Backgroundable(
            project,
            SpecKitBundle.message("cli.install.progress"),
            true
        ) {
            override fun run(indicator: ProgressIndicator) {
                indicator.isIndeterminate = true
                val output = StringBuilder()
                try {
                    val handler = OSProcessHandler(commandLine)
                    handler.addProcessListener(object : ProcessListener {
                        override fun onTextAvailable(event: ProcessEvent, outputType: Key<*>) {
                            if (outputType == ProcessOutputTypes.STDOUT || outputType == ProcessOutputTypes.STDERR) {
                                output.append(event.text)
                                onOutput(event.text)
                            }
                        }

                        override fun processTerminated(event: ProcessEvent) {
                            onFinished(event.exitCode, output.toString())
                        }
                    })
                    handler.startNotify()
                    handler.waitFor()
                } catch (e: Exception) {
                    onOutput(e.message.orEmpty() + "\n")
                    onFinished(-1, e.message.orEmpty())
                }
            }
        })
    }

    private fun isCommandAvailable(executable: String, args: List<String>): Boolean {
        return try {
            val process = GeneralCommandLine(executable).withParameters(args).createProcess()
            process.waitFor() == 0
        } catch (_: Exception) {
            false
        }
    }

    private fun askConfirmation(title: String, message: String): Boolean {
        return Messages.showYesNoDialog(
            project,
            message,
            title,
            SpecKitBundle.message("setup.dialog.yes"),
            SpecKitBundle.message("setup.dialog.no"),
            Messages.getQuestionIcon()
        ) == Messages.YES
    }

    private fun resolveInstalledExecutablePath(): String? {
        val home = System.getProperty("user.home") ?: return null
        val isWindows = System.getProperty("os.name")?.lowercase()?.contains("win") == true
        val fileName = if (isWindows) "specify.exe" else "specify"
        val candidate = File(home, ".local/bin/$fileName")
        return if (candidate.exists() && candidate.isFile) candidate.absolutePath else null
    }

    companion object {
        fun getInstance(project: Project): SpecifySetupService = project.service()
    }
}
