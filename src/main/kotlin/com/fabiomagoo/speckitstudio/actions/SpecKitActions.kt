package com.fabiomagoo.speckitstudio.actions

import com.fabiomagoo.speckitstudio.services.SpecPromptService
import com.fabiomagoo.speckitstudio.services.SpecifyCliService
import com.fabiomagoo.speckitstudio.ui.SpecKitIcons
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAware
import javax.swing.Icon

class InitSpecKitAction : AnAction("Init", "Executa 'specify init' no projeto", SpecKitIcons.Init), DumbAware {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        SpecifyCliService.getInstance(project).runCommand(listOf("init"))
    }
}

abstract class BasePromptAction(
    private val phase: String,
    text: String,
    description: String,
    icon: Icon
) : AnAction(text, description, icon), DumbAware {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        SpecPromptService.getInstance(project).dispatchPhase(phase)
    }
}

class ConstitutionAction : BasePromptAction("constitution", "Constitution", "Envia /speckit.constitution", SpecKitIcons.Constitution)
class SpecifyAction : BasePromptAction("specify", "Specify", "Envia /speckit.specify", SpecKitIcons.Specify)
class ClarifyAction : BasePromptAction("clarify", "Clarify", "Envia /speckit.clarify", SpecKitIcons.Clarify)
class PlanAction : BasePromptAction("plan", "Plan", "Envia /speckit.plan", SpecKitIcons.Plan)
class TasksAction : BasePromptAction("tasks", "Tasks", "Envia /speckit.tasks", SpecKitIcons.Tasks)
class ImplementAction : BasePromptAction("implement", "Implement", "Envia /speckit.implement", SpecKitIcons.Implement)
