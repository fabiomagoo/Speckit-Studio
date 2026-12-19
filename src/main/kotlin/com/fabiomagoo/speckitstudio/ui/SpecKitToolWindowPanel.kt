package com.fabiomagoo.speckitstudio.ui

import com.fabiomagoo.speckitstudio.SpecKitBundle
import com.fabiomagoo.speckitstudio.actions.*
import com.fabiomagoo.speckitstudio.model.SpecArtifact
import com.fabiomagoo.speckitstudio.model.SpecFeature
import com.fabiomagoo.speckitstudio.services.SpecDiscoveryService
import com.fabiomagoo.speckitstudio.services.SpecifyCliService
import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.DefaultActionGroup
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.options.ShowSettingsUtil
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.SimpleToolWindowPanel
import com.intellij.ui.ColoredTreeCellRenderer
import com.intellij.ui.SimpleTextAttributes
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.treeStructure.Tree
import com.intellij.util.ui.JBUI
import java.awt.BorderLayout
import java.awt.CardLayout
import java.awt.FlowLayout
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import javax.swing.JButton
import javax.swing.JPanel
import javax.swing.JTree
import javax.swing.tree.DefaultMutableTreeNode
import javax.swing.tree.DefaultTreeModel

class SpecKitToolWindowPanel(private val project: Project) : SimpleToolWindowPanel(true, true) {

    private val rootNode = DefaultMutableTreeNode(SpecKitBundle.message("toolwindow.tree.root"))
    private val treeModel = DefaultTreeModel(rootNode)
    private val tree = Tree(treeModel)

    private val cardLayout = CardLayout()
    private val contentCards = JPanel(cardLayout)

    init {
        val actionGroup = DefaultActionGroup().apply {
            add(InitSpecKitAction())
            addSeparator()
            add(ConstitutionAction())
            add(SpecifyAction())
            add(ClarifyAction())
            add(PlanAction())
            add(TasksAction())
            add(ImplementAction())
        }

        val actionToolbar = ActionManager.getInstance()
            .createActionToolbar("SpecKitStudioToolbar", actionGroup, true)
        actionToolbar.targetComponent = this
        toolbar = actionToolbar.component

        tree.isRootVisible = false
        tree.showsRootHandles = true
        tree.cellRenderer = object : ColoredTreeCellRenderer() {
            override fun customizeCellRenderer(
                tree: JTree,
                value: Any?,
                selected: Boolean,
                expanded: Boolean,
                leaf: Boolean,
                row: Int,
                hasFocus: Boolean
            ) {
                val node = value as? DefaultMutableTreeNode ?: return
                when (val userObject = node.userObject) {
                    is SpecFeature -> {
                        append(userObject.name, SimpleTextAttributes.REGULAR_BOLD_ATTRIBUTES)
                        append(" (${userObject.artifacts.size})", SimpleTextAttributes.GRAYED_ATTRIBUTES)
                    }
                    is SpecArtifact -> {
                        append(userObject.file.name, SimpleTextAttributes.REGULAR_ATTRIBUTES)
                        append(" ? ${userObject.type.label}", SimpleTextAttributes.GRAYED_ATTRIBUTES)
                    }
                    else -> append(userObject.toString())
                }
            }
        }
        tree.addMouseListener(object : MouseAdapter() {
            override fun mouseClicked(e: MouseEvent) {
                if (e.clickCount == 2) {
                    val node = tree.lastSelectedPathComponent as? DefaultMutableTreeNode ?: return
                    val artifact = node.userObject as? SpecArtifact ?: return
                    FileEditorManager.getInstance(project).openFile(artifact.file, true)
                }
            }
        })

        contentCards.add(JBScrollPane(tree), CARD_TREE)
        contentCards.add(createNotInitializedPanel(), CARD_EMPTY)
        setContent(contentCards)

        refresh()
    }

    private fun createNotInitializedPanel(): JPanel {
        val panel = JPanel(BorderLayout(0, JBUI.scale(12))).apply {
            border = JBUI.Borders.empty(16)
        }

        val infoLabel = JBLabel(SpecKitBundle.message("toolwindow.empty.instructions")).apply {
            verticalAlignment = JBLabel.TOP
        }

        val initButton = JButton(SpecKitBundle.message("toolwindow.empty.button.init")).apply {
            addActionListener {
                SpecifyCliService.getInstance(project).runCommand(listOf("init")) { exitCode, _ ->
                    if (exitCode == 0) {
                        ApplicationManager.getApplication().invokeLater { refresh() }
                    }
                }
            }
        }

        val settingsButton = JButton(SpecKitBundle.message("notification.action.openSettings")).apply {
            addActionListener {
                ShowSettingsUtil.getInstance()
                    .showSettingsDialog(project, "com.fabiomagoo.speckitstudio.settings")
            }
        }

        val buttonsPanel = JPanel(FlowLayout(FlowLayout.LEFT, JBUI.scale(8), 0)).apply {
            add(initButton)
            add(settingsButton)
        }

        panel.add(JBScrollPane(infoLabel), BorderLayout.CENTER)
        panel.add(buttonsPanel, BorderLayout.SOUTH)
        return panel
    }

    fun refresh() {
        val discoveryService = SpecDiscoveryService.getInstance(project)
        val initialized = discoveryService.isSpecKitInitialized()

        if (!initialized) {
            cardLayout.show(contentCards, CARD_EMPTY)
            return
        }

        val features: List<SpecFeature> = discoveryService.discoverFeatures()
        rootNode.removeAllChildren()

        features.forEach { feature ->
            val featureNode = DefaultMutableTreeNode(feature)
            feature.artifacts.forEach { artifact ->
                featureNode.add(DefaultMutableTreeNode(artifact))
            }
            rootNode.add(featureNode)
        }

        treeModel.reload()
        for (i in 0 until tree.rowCount) {
            tree.expandRow(i)
        }
        cardLayout.show(contentCards, CARD_TREE)
    }

    companion object {
        private const val CARD_TREE = "TREE"
        private const val CARD_EMPTY = "EMPTY"
    }
}
