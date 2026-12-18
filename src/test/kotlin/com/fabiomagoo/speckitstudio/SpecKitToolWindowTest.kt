package com.fabiomagoo.speckitstudio

import com.fabiomagoo.speckitstudio.ui.SpecKitToolWindowPanel
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class SpecKitToolWindowTest : BasePlatformTestCase() {

    fun testPanelInitializesAndRefreshesWithoutErrors() {
        myFixture.addFileToProject(".specify/001-auth/spec.md", "# Spec")
        val panel = SpecKitToolWindowPanel(project)
        panel.refreshTree()
        assertNotNull(panel.toolbar)
    }
}
