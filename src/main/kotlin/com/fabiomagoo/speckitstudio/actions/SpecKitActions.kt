package com.fabiomagoo.speckitstudio.actions

import com.fabiomagoo.speckitstudio.services.SpecPromptService
import com.fabiomagoo.speckitstudio.services.SpecifyCliService
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAware

class InitSpecKitAction : AnAction("Init", "Executa 'specify init' no projeto", null), DumbAware {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        SpecifyCliService.getInstance(project).runCommand(listOf("init"))
    }
}

abstract class BasePromptAction(
    private val phase: String,
    text: String,
    description: String
) : AnAction(text, description, null), DumbAware {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        SpecPromptService.getInstance(project).dispatchPhase(phase)
    }
}

class ConstitutionAction : BasePromptAction("constitution", "Constitution", "Envia /speckit.constitution")
class SpecifyAction : BasePromptAction("specify", "Specify", "Envia /speckit.specify")
class ClarifyAction : BasePromptAction("clarify", "Clarify", "Envia /speckit.clarify")
class PlanAction : BasePromptAction("plan", "Plan", "Envia /speckit.plan")
class TasksAction : BasePromptAction("tasks", "Tasks", "Envia /speckit.tasks")
class ImplementAction : BasePromptAction("implement", "Implement", "Envia /speckit.implement")
