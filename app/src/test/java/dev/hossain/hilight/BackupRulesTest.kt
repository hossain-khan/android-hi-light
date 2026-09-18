package dev.hossain.hilight

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.w3c.dom.Element
import java.io.File
import javax.xml.parsers.DocumentBuilderFactory

class BackupRulesTest {
    private val resXmlDir = File("src/main/res/xml")

    @Test
    fun backupRules_excludesCredentialsAndIncludesUserContent() {
        val file = File(resXmlDir, "backup_rules.xml")
        assertTrue("backup_rules.xml should exist", file.exists())

        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val root = doc.documentElement
        assertEquals("full-backup-content", root.nodeName)

        val includes = root.getElementsByTagName("include")
        val excludes = root.getElementsByTagName("exclude")

        val excludePaths =
            (0 until excludes.length).map {
                val elem = excludes.item(it) as Element
                elem.getAttribute("domain") to elem.getAttribute("path")
            }
        val includePaths =
            (0 until includes.length).map {
                val elem = includes.item(it) as Element
                elem.getAttribute("domain") to elem.getAttribute("path")
            }

        // Credentials must be excluded unconditionally
        assertTrue(
            "credentials must be excluded from backup",
            excludePaths.contains("file" to "credentials"),
        )

        // Database and datastore must be included
        assertTrue(includePaths.contains("database" to "."))
        assertTrue(includePaths.contains("file" to "datastore"))
    }

    @Test
    fun dataExtractionRules_excludesCredentialsFromCloudAndDeviceTransfer() {
        val file = File(resXmlDir, "data_extraction_rules.xml")
        assertTrue("data_extraction_rules.xml should exist", file.exists())

        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val root = doc.documentElement
        assertEquals("data-extraction-rules", root.nodeName)

        val cloudBackup = root.getElementsByTagName("cloud-backup").item(0) as Element
        val deviceTransfer = root.getElementsByTagName("device-transfer").item(0) as Element

        fun getRules(
            parent: Element,
            tag: String,
        ): List<Pair<String, String>> {
            val list = parent.getElementsByTagName(tag)
            return (0 until list.length).map {
                val elem = list.item(it) as Element
                elem.getAttribute("domain") to elem.getAttribute("path")
            }
        }

        // Cloud backup
        assertTrue(getRules(cloudBackup, "exclude").contains("file" to "credentials"))
        assertTrue(getRules(cloudBackup, "include").contains("database" to "."))
        assertTrue(getRules(cloudBackup, "include").contains("file" to "datastore"))

        // Device transfer
        assertTrue(getRules(deviceTransfer, "exclude").contains("file" to "credentials"))
        assertTrue(getRules(deviceTransfer, "include").contains("database" to "."))
        assertTrue(getRules(deviceTransfer, "include").contains("file" to "datastore"))
    }
}
