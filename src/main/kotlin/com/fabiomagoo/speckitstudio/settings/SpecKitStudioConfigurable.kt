package com.fabiomagoo.speckitstudio.settings

import com.fabiomagoo.speckitstudio.SpecKitBundle
import com.intellij.openapi.options.SearchableConfigurable
import com.intellij.openapi.project.Project
import com.intellij.ui.dsl.builder.bindItem
import com.intellij.ui.dsl.builder.bindSelected
import com.intellij.ui.dsl.builder.bindText
import com.intellij.ui.dsl.builder.panel
import com.intellij.ui.layout.and
import com.intellij.ui.layout.selectedValueIs
import javax.swing.JComboBox
import javax.swing.JComponent

class SpecKitStudioConfigurable(private val project: Project) : SearchableConfigurable {

    private val settings = SpecKitStudioSettingsState.getInstance(project).state
    private val panel = panel {
        group(SpecKitBundle.message("settings.group.general")) {
            row(SpecKitBundle.message("settings.label.specifyPath")) {
                textField().bindText(settings::specifyExecutablePath)
            }
            row(SpecKitBundle.message("settings.label.specsRoot")) {
                textField().bindText(settings::specsRootFolder)
            }
            row {
                checkBox(SpecKitBundle.message("settings.checkbox.autoRefresh"))
                    .bindSelected(settings::autoRefresh)
            }
        }

        group(SpecKitBundle.message("settings.group.execution")) {
            lateinit var modeCombo: JComboBox<ExecutionMode>
            lateinit var agentCombo: JComboBox<SupportedAgent>

            row(SpecKitBundle.message("settings.label.executionMode")) {
                modeCombo = comboBox(ExecutionMode.entries)
                    .bindItem(
                        getter = { settings.executionMode },
                        setter = { if (it != null) settings.executionMode = it }
                    )
                    .component
            }

            row(SpecKitBundle.message("settings.label.cliAgent")) {
                agentCombo = comboBox(SupportedAgent.entries)
                    .bindItem(
                        getter = { settings.selectedAgent },
                        setter = { if (it != null) settings.selectedAgent = it }
                    )
                    .component
            }.enabledIf(modeCombo.selectedValueIs(ExecutionMode.CLI_AGENT))

            row(SpecKitBundle.message("settings.label.customCommand")) {
                textField()
                    .bindText(settings::customAgentCommand)
                    .comment(SpecKitBundle.message("settings.comment.customCommand"))
            }.enabledIf(
                modeCombo.selectedValueIs(ExecutionMode.CLI_AGENT)
                    .and(agentCombo.selectedValueIs(SupportedAgent.CUSTOM))
            )
        }
    }

    override fun getId(): String = "com.fabiomagoo.speckitstudio.settings"
    override fun getDisplayName(): String = SpecKitBundle.message("settings.displayName")
    override fun createComponent(): JComponent = panel
    override fun isModified(): Boolean = panel.isModified()
    override fun apply() { panel.apply() }
    override fun reset() { panel.reset() }
}
