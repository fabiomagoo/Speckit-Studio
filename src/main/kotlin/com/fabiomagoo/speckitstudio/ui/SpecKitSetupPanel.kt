package com.fabiomagoo.speckitstudio.ui

import com.fabiomagoo.speckitstudio.SpecKitBundle
import com.fabiomagoo.speckitstudio.services.SpecifyCliService
import com.fabiomagoo.speckitstudio.setup.SetupStep
import com.fabiomagoo.speckitstudio.setup.SpecifySetupService
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.options.ShowSettingsUtil
import com.intellij.openapi.project.Project
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTextArea
import com.intellij.util.ui.JBUI
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.Font
import javax.swing.JButton
import javax.swing.JPanel

class SpecKitSetupPanel(
    private val project: Project,
    private val onInitialized: () -> Unit
) : JPanel(BorderLayout(0, JBUI.scale(10))) {

    private val statusLabel = JBLabel("")
    private val logArea = JBTextArea(8, 40).apply {
        isEditable = false
        lineWrap = true
        wrapStyleWord = true
        font = Font(Font.MONOSPACED, Font.PLAIN, JBUI.scale(11))
    }

    init {
        border = JBUI.Borders.empty(16)

        val infoLabel = JBLabel(SpecKitBundle.message("toolwindow.empty.instructions")).apply {
            verticalAlignment = JBLabel.TOP
        }

        val logScroll = JBScrollPane(logArea).apply {
            preferredSize = Dimension(JBUI.scale(260), JBUI.scale(140))
        }

        val centerPanel = JPanel(BorderLayout(0, JBUI.scale(8))).apply {
            add(infoLabel, BorderLayout.NORTH)
            add(statusLabel, BorderLayout.CENTER)
            add(logScroll, BorderLayout.SOUTH)
        }

        val initButton = JButton(SpecKitBundle.message("toolwindow.empty.button.init")).apply {
            addActionListener {
                clearLog()
                statusLabel.text = SpecKitBundle.message("setup.step.init.running")
                SpecifyCliService.getInstance(project).runCommand(
                    args = listOf("init"),
                    onOutput = ::appendLog
                ) { exitCode, _ ->
                    if (exitCode == 0) {
                        ApplicationManager.getApplication().invokeLater { onInitialized() }
                    }
                }
            }
        }

        val installButton = JButton(SpecKitBundle.message("toolwindow.empty.button.install")).apply {
            addActionListener {
                clearLog()
                SpecifySetupService.getInstance(project).runGuidedSetup(
                    onLog = ::appendLog,
                    onStepChanged = { step, status ->
                        ApplicationManager.getApplication().invokeLater {
                            val stepNumber = when (step) {
                                SetupStep.CHECK_UV, SetupStep.INSTALL_UV -> "1/3"
                                SetupStep.INSTALL_SPECIFY -> "2/3"
                                SetupStep.INIT_PROJECT -> "3/3"
                            }
                            statusLabel.text = "[$stepNumber] $status"
                        }
                    },
                    onFinished = { success ->
                        ApplicationManager.getApplication().invokeLater {
                            if (success) onInitialized()
                        }
                    }
                )
            }
        }

        val settingsButton = JButton(SpecKitBundle.message("notification.action.openSettings")).apply {
            addActionListener {
                ShowSettingsUtil.getInstance()
                    .showSettingsDialog(project, "com.fabiomagoo.speckitstudio.settings")
            }
        }

        val buttonsPanel = JPanel(FlowLayout(FlowLayout.LEFT, JBUI.scale(8), JBUI.scale(4))).apply {
            add(initButton)
            add(installButton)
            add(settingsButton)
        }

        add(JBScrollPane(centerPanel), BorderLayout.CENTER)
        add(buttonsPanel, BorderLayout.SOUTH)
    }

    private fun clearLog() {
        statusLabel.text = ""
        logArea.text = ""
    }

    private fun appendLog(chunk: String) {
        ApplicationManager.getApplication().invokeLater {
            logArea.append(chunk)
            logArea.caretPosition = logArea.document.length
        }
    }
}
