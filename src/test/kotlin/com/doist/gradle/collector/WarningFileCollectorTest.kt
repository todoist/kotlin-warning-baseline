package com.doist.gradle.collector

import org.junit.Assert.assertEquals
import org.junit.Test

class WarningFileCollectorTest {
    @Test
    fun `converts file uri warning to legacy format`() {
        assertEquals(
            "main/kotlin/demo/Demo.kt: (7, 5): 'oldFun(): Unit' is deprecated. old",
            normalizeFileUriWarning("main/kotlin/demo/Demo.kt:7:5 'oldFun(): Unit' is deprecated. old")
        )
    }

    @Test
    fun `decodes percent encoded path`() {
        assertEquals(
            "main/kotlin/My File.kt: (1, 2): unused variable",
            normalizeFileUriWarning("main/kotlin/My%20File.kt:1:2 unused variable")
        )
    }

    @Test
    fun `handles warning without line and column`() {
        assertEquals(
            "main/kotlin/Demo.kt: some warning",
            normalizeFileUriWarning("main/kotlin/Demo.kt some warning")
        )
    }
}
