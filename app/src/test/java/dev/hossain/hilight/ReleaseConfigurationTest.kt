package dev.hossain.hilight

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Validates that release signing and R8 minification configuration are properly hardened
 * and satisfy security and build integrity invariants.
 */
class ReleaseConfigurationTest {
    private val rootDir: File =
        generateSequence(File(".").canonicalFile) { it.parentFile }
            .first { File(it, "build-logic").exists() }

    @Test
    fun releaseConventionPlugin_enablesMinificationAndResourceShrinking() {
        val pluginFile =
            File(
                rootDir,
                "build-logic/convention/src/main/kotlin/dev/hossain/hilight/buildlogic/AndroidApplicationConventionPlugin.kt",
            )
        assertTrue(pluginFile.exists())

        val content = pluginFile.readText()

        assertTrue(content.contains("isMinifyEnabled = true"))
        assertTrue(content.contains("isShrinkResources = true"))
    }

    @Test
    fun releaseConventionPlugin_neverReferencesDebugKeystoreOrPasswordsInReleaseSigning() {
        val pluginFile =
            File(
                rootDir,
                "build-logic/convention/src/main/kotlin/dev/hossain/hilight/buildlogic/AndroidApplicationConventionPlugin.kt",
            )
        assertTrue(pluginFile.exists())

        val content = pluginFile.readText()

        // Extract the release signing block inside signingConfigs
        val releaseSigningBlockRegex = Regex("""create\("release"\)\s*\{([^}]+)\}""")
        val releaseBlockMatch = releaseSigningBlockRegex.find(content)
        assertNotNull(releaseBlockMatch)
        val releaseBlock = releaseBlockMatch!!.groupValues[1]

        // Release signing block must not have fallback to debug.keystore or default debug credentials
        assertFalse(releaseBlock.contains("debug.keystore"))
        assertFalse(releaseBlock.contains("\"android\""))
        assertFalse(releaseBlock.contains("\"androiddebugkey\""))
    }

    @Test
    fun releaseConventionPlugin_containsFailClosedValidation() {
        val pluginFile =
            File(
                rootDir,
                "build-logic/convention/src/main/kotlin/dev/hossain/hilight/buildlogic/AndroidApplicationConventionPlugin.kt",
            )
        val content = pluginFile.readText()

        // Verifies checkReleaseConfiguration task exists
        assertTrue(content.contains("checkReleaseConfiguration"))
        // Verifies fail-closed check on validateSigningRelease
        assertTrue(content.contains("RELEASE SIGNING ERROR: Release signing credentials are not configured!"))
    }

    @Test
    fun appProguardRules_preservesStackTracesAndDocumentsFrameworkRules() {
        val proguardFile = File(rootDir, "app/proguard-rules.pro")
        assertTrue(proguardFile.exists())

        val content = proguardFile.readText()

        // Stack trace preservation for de-obfuscation in production
        assertTrue(content.contains("-keepattributes SourceFile,LineNumberTable"))
        assertTrue(content.contains("-renamesourcefileattribute SourceFile"))

        // Documentation of framework keep rules
        assertTrue(content.contains("Metro"))
        assertTrue(content.contains("Circuit"))
        assertTrue(content.contains("Room"))
        assertTrue(content.contains("Kotlinx Serialization"))
    }
}
