package com.fabiomagoo.speckitstudio.actions

import com.fabiomagoo.speckitstudio.SpecKitBundle
import com.fabiomagoo.speckitstudio.services.SpecDiscoveryService
import com.fabiomagoo.speckitstudio.services.SpecPromptService
import com.fabiomagoo.speckitstudio.services.SpecifyCliService
import com.fabiomagoo.speckitstudio.ui.SpecKitIcons
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.DumbAware
import javax.swing.Icon

class InitSpecKitAction : AnAction(
    SpecKitBundle.message("action.init.text"),
    SpecKitBundle.message("action.init.description"),
    SpecKitIcons.Init
), DumbAware {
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

    override fun update(e: AnActionEvent) {
        val project = e.project
        e.presentation.isEnabled = project != null &&
                SpecDiscoveryService.getInstance(project).isSpecKitInitialized()
    }
}

class ConstitutionAction : BasePromptAction(
    "constitution",
    SpecKitBundle.message("action.constitution.text"),
    SpecKitBundle.message("action.constitution.description"),
    SpecKitIcons.Constitution
)

class SpecifyAction : BasePromptAction(
    "specify",
    SpecKitBundle.message("action.specify.text"),
    SpecKitBundle.message("action.specify.description"),
    SpecKitIcons.Specify
)

class ClarifyAction : BasePromptAction(
    "clarify",
    SpecKitBundle.message("action.clarify.text"),
    SpecKitBundle.message("action.clarify.description"),
    SpecKitIcons.Clarify
)

class PlanAction : BasePromptAction(
    "plan",
    SpecKitBundle.message("action.plan.text"),
    SpecKitBundle.message("action.plan.description"),
    SpecKitIcons.Plan
)

class TasksAction : BasePromptAction(
    "tasks",
    SpecKitBundle.message("action.tasks.text"),
    SpecKitBundle.message("action.tasks.description"),
    SpecKitIcons.Tasks
)

class ImplementAction : BasePromptAction(
    "implement",
    SpecKitBundle.message("action.implement.text"),
    SpecKitBundle.message("action.implement.description"),
    SpecKitIcons.Implement
)
