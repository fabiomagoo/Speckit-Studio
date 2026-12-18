package com.fabiomagoo.speckitstudio.settings

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project

enum class ExecutionMode(val label: String) {
    ACTIVE_SHELL("Shell / Terminal integrado"),
    CLI_AGENT("Agente CLI (execução interna)"),
    CLIPBOARD_ONLY("Apenas copiar (Chat da IDE)")
}

enum class SupportedAgent(
    val label: String,
    val executable: String,
    val argsPrefix: List<String> = emptyList()
) {
    CLAUDE("Claude Code", "claude", listOf("-p")),
    GEMINI("Gemini CLI", "gemini", listOf("-p")),
    CODEX("Codex CLI", "codex", emptyList()),
    CUSTOM("Customizado", "", emptyList());

    override fun toString(): String = label
}

@Service(Service.Level.PROJECT)
@State(
    name = "SpecKitStudioSettingsState",
    storages = [Storage("speckit-studio-settings.xml")]
)
class SpecKitStudioSettingsState : PersistentStateComponent<SpecKitStudioSettingsState.State> {

    data class State(
        var specifyExecutablePath: String = "specify",
        var specsRootFolder: String = ".specify",
        var executionMode: ExecutionMode = ExecutionMode.ACTIVE_SHELL,
        var selectedAgent: SupportedAgent = SupportedAgent.CLAUDE,
        var customAgentCommand: String = "meu-agente {prompt}",
        var autoRefresh: Boolean = true
    )

    private var myState = State()

    override fun getState(): State = myState

    override fun loadState(state: State) {
        myState = state
    }

    companion object {
        fun getInstance(project: Project): SpecKitStudioSettingsState = project.service()
    }
}
