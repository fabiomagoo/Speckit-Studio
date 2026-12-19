package com.fabiomagoo.speckitstudio.services

import com.fabiomagoo.speckitstudio.model.SpecArtifact
import com.fabiomagoo.speckitstudio.model.SpecArtifactType
import com.fabiomagoo.speckitstudio.model.SpecFeature
import com.fabiomagoo.speckitstudio.settings.SpecKitStudioSettingsState
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.service
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.vfs.VirtualFile

@Service(Service.Level.PROJECT)
class SpecDiscoveryService(private val project: Project) {

    fun isSpecKitInitialized(): Boolean {
        val baseDir = project.guessProjectDir() ?: return false
        val specifyDir = baseDir.findChild(".specify")
        return specifyDir != null && specifyDir.isDirectory
    }

    fun discoverFeatures(): List<SpecFeature> {
        val baseDir = project.guessProjectDir() ?: return emptyList()
        val settings = SpecKitStudioSettingsState.getInstance(project).state
        val specsRoot = baseDir.findFileByRelativePath(settings.specsRootFolder) ?: return emptyList()
        if (!specsRoot.isDirectory) return emptyList()

        return specsRoot.children
            .filter { it.isDirectory }
            .sortedBy { it.name }
            .map { featureDir ->
                val artifacts = collectArtifacts(featureDir)
                SpecFeature(
                    name = featureDir.name,
                    folder = featureDir,
                    artifacts = artifacts
                )
            }
    }

    private fun collectArtifacts(featureDir: VirtualFile): List<SpecArtifact> {
        return featureDir.children
            .filter { !it.isDirectory && it.name.endsWith(".md", ignoreCase = true) }
            .sortedBy { it.name }
            .map { file ->
                SpecArtifact(
                    type = SpecArtifactType.fromFileName(file.name),
                    file = file
                )
            }
    }

    companion object {
        fun getInstance(project: Project): SpecDiscoveryService = project.service()
    }
}
