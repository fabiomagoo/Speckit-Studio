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

    fun discoverFeatures(): List<SpecFeature> {
        val projectDir = project.guessProjectDir() ?: return emptyList()
        val settings = SpecKitStudioSettingsState.getInstance(project).state
        val specsRoot = projectDir.findFileByRelativePath(settings.specsRootFolder) ?: return emptyList()

        if (!specsRoot.isDirectory) return emptyList()

        val features = mutableListOf<SpecFeature>()

        val rootArtifacts = collectMarkdownArtifacts(specsRoot)
        if (rootArtifacts.isNotEmpty()) {
            features.add(
                SpecFeature(
                    name = "Projeto (Raiz)",
                    folder = specsRoot,
                    artifacts = rootArtifacts
                )
            )
        }

        specsRoot.children
            .filter { it.isDirectory && !it.name.startsWith(".") }
            .sortedBy { it.name }
            .forEach { featureDir ->
                val artifacts = collectMarkdownArtifacts(featureDir)
                if (artifacts.isNotEmpty()) {
                    features.add(
                        SpecFeature(
                            name = featureDir.name,
                            folder = featureDir,
                            artifacts = artifacts
                        )
                    )
                }
            }

        return features
    }

    private fun collectMarkdownArtifacts(dir: VirtualFile): List<SpecArtifact> {
        return dir.children
            .filter { !it.isDirectory && it.extension.equals("md", ignoreCase = true) }
            .map { file ->
                SpecArtifact(
                    type = SpecArtifactType.fromFileName(file.name),
                    file = file
                )
            }
            .sortedBy { it.type.ordinal }
    }

    companion object {
        fun getInstance(project: Project): SpecDiscoveryService = project.service()
    }
}
