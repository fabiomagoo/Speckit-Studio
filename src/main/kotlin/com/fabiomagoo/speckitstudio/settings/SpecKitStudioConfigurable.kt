package com.fabiomagoo.speckitstudio.settings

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

class SpecKitStudioConfigurable(project: Project) : SearchableConfigurable {

    private val settings = SpecKitStudioSettingsState.getInstance(project).state
    private val panel = panel {
        group("Geral") {
            row("Caminho do executável specify:") {
                textField().bindText(settings::specifyExecutablePath)
            }
            row("Pasta raiz das specs:") {
                textField().bindText(settings::specsRootFolder)
            }
            row {
                checkBox("Atualizar árvore automaticamente ao alterar arquivos")
                    .bindSelected(settings::autoRefresh)
            }
        }

        group("Execução E Agente De IA") {
            lateinit var modeCombo: JComboBox<ExecutionMode>
            lateinit var agentCombo: JComboBox<SupportedAgent>

            row("Modo de execução:") {
                modeCombo = comboBox(ExecutionMode.entries)
                    .bindItem(
                        getter = { settings.executionMode },
                        setter = { if (it != null) settings.executionMode = it }
                    )
                    .component
            }

            row("Agente CLI:") {
                agentCombo = comboBox(SupportedAgent.entries)
                    .bindItem(
                        getter = { settings.selectedAgent },
                        setter = { if (it != null) settings.selectedAgent = it }
                    )
                    .component
            }.enabledIf(modeCombo.selectedValueIs(ExecutionMode.CLI_AGENT))

            row("Comando customizado:") {
                textField()
                    .bindText(settings::customAgentCommand)
                    .comment("Use {prompt} onde o comando /speckit.<fase> deve ser inserido")
            }.enabledIf(
                modeCombo.selectedValueIs(ExecutionMode.CLI_AGENT)
                    .and(agentCombo.selectedValueIs(SupportedAgent.CUSTOM))
            )
        }
    }

    override fun getId(): String = "com.fabiomagoo.speckitstudio.settings"
    override fun getDisplayName(): String = "SpecKit Studio"
    override fun createComponent(): JComponent = panel
    override fun isModified(): Boolean = panel.isModified()
    override fun apply() { panel.apply() }
    override fun reset() { panel.reset() }
}
