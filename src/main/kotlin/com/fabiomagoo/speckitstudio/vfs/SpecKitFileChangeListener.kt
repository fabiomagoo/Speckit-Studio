package com.fabiomagoo.speckitstudio.vfs

import com.fabiomagoo.speckitstudio.settings.SpecKitStudioSettingsState
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.vfs.newvfs.BulkFileListener
import com.intellij.openapi.vfs.newvfs.events.VFileEvent

class SpecKitFileChangeListener(
    private val project: Project,
    private val onSpecsChanged: () -> Unit
) : BulkFileListener {

    override fun after(events: List<VFileEvent>) {
        if (project.isDisposed) return
        val settings = SpecKitStudioSettingsState.getInstance(project).state
        if (!settings.autoRefresh) return

        val basePath = project.guessProjectDir()?.path ?: return
        val specsRootPath = "$basePath/${settings.specsRootFolder}"

        val hasRelevantChange = events.any { event ->
            val path = event.path
            path.startsWith(specsRootPath)
        }

        if (hasRelevantChange) {
            onSpecsChanged()
        }
    }
}
