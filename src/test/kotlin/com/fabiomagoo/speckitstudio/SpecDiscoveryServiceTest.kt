package com.fabiomagoo.speckitstudio

import com.fabiomagoo.speckitstudio.model.SpecArtifactType
import com.fabiomagoo.speckitstudio.services.SpecDiscoveryService
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class SpecDiscoveryServiceTest : BasePlatformTestCase() {

    fun testDiscoverFeaturesAndArtifacts() {
        myFixture.addFileToProject(".specify/constitution.md", "# Constitution")
        myFixture.addFileToProject(".specify/001-auth/spec.md", "# Spec")
        myFixture.addFileToProject(".specify/001-auth/plan.md", "# Plan")
        myFixture.addFileToProject(".specify/001-auth/tasks.md", "- [ ] Task 1")

        val service = SpecDiscoveryService.getInstance(project)
        val features = service.discoverFeatures()

        assertEquals(2, features.size)

        val rootFeature = features.first { it.name == "Projeto (Raiz)" }
        assertEquals(1, rootFeature.artifacts.size)
        assertEquals(SpecArtifactType.CONSTITUTION, rootFeature.artifacts[0].type)

        val authFeature = features.first { it.name == "001-auth" }
        assertEquals(3, authFeature.artifacts.size)
        assertEquals(SpecArtifactType.SPEC, authFeature.artifacts[0].type)
        assertEquals(SpecArtifactType.PLAN, authFeature.artifacts[1].type)
        assertEquals(SpecArtifactType.TASKS, authFeature.artifacts[2].type)
    }
}
