package com.fabiomagoo.speckitstudio.model

import com.intellij.openapi.vfs.VirtualFile

enum class SpecArtifactType(val fileName: String, val label: String) {
    CONSTITUTION("constitution.md", "Constitution"),
    SPEC("spec.md", "Specification"),
    PLAN("plan.md", "Plan"),
    TASKS("tasks.md", "Tasks"),
    OTHER("", "Other");

    companion object {
        fun fromFileName(name: String): SpecArtifactType =
            entries.firstOrNull { it.fileName.equals(name, ignoreCase = true) } ?: OTHER
    }
}

data class SpecArtifact(
    val type: SpecArtifactType,
    val file: VirtualFile
)

data class SpecFeature(
    val name: String,
    val folder: VirtualFile,
    val artifacts: List<SpecArtifact>
)
