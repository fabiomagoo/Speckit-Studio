package com.fabiomagoo.speckitstudio.ui

import com.fabiomagoo.speckitstudio.vfs.SpecKitFileChangeListener
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFileManager
import com.intellij.openapi.wm.ToolWindow
import com.intellij.openapi.wm.ToolWindowFactory
import com.intellij.ui.content.ContentFactory

class SpecKitToolWindowFactory : ToolWindowFactory, DumbAware {

    override fun createToolWindowContent(project: Project, toolWindow: ToolWindow) {
        val panel = SpecKitToolWindowPanel(project)
        val content = ContentFactory.getInstance().createContent(panel, "", false)
        toolWindow.contentManager.addContent(content)

        project.messageBus.connect(content).subscribe(
            VirtualFileManager.VFS_CHANGES,
            SpecKitFileChangeListener(project) {
                panel.refreshTree()
            }
        )
    }
}
