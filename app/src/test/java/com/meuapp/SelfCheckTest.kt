package com.meuapp

import com.meuapp.createapp.GeneratedProject
import com.meuapp.createapp.SelfCheck
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class SelfCheckTest {

    private fun projectWith(files: Map<String, String>): GeneratedProject {
        val dir = Files.createTempDirectory("selfcheck").toFile()
        files.forEach { (path, content) ->
            val file = File(dir, path)
            file.parentFile?.mkdirs()
            file.writeText(content)
        }
        return GeneratedProject("Teste", "com.teste", dir, files.keys.toList())
    }

    @Test
    fun balancedKotlinPasses() {
        val project = projectWith(
            mapOf("MainActivity.kt" to "fun main() { println(\"olá {mundo}\") }\n")
        )
        assertTrue(SelfCheck.check(project).passed)
    }

    @Test
    fun unbalancedKotlinFails() {
        val project = projectWith(
            mapOf("MainActivity.kt" to "fun main() { println(\"olá\")\n")
        )
        val result = SelfCheck.check(project)
        assertFalse(result.passed)
        assertTrue(result.issues.any { it.file == "MainActivity.kt" })
    }

    @Test
    fun bracesInsideCommentsDoNotCount() {
        val project = projectWith(
            mapOf("MainActivity.kt" to "// fecha { aqui não conta\nfun main() { println(\"x\") }\n")
        )
        assertTrue(SelfCheck.check(project).passed)
    }

    @Test
    fun balancedXmlPasses() {
        val project = projectWith(
            mapOf(
                "AndroidManifest.xml" to
                    "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                    "<manifest><application><activity /></application></manifest>\n"
            )
        )
        assertTrue(SelfCheck.check(project).passed)
    }

    @Test
    fun selfClosingXmlTagsPass() {
        // Regressão do crash "No group 4": tags auto-fechadas com atributos
        // (ex.: <activity />) não podem derrubar a verificação.
        val project = projectWith(
            mapOf(
                "AndroidManifest.xml" to
                    "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                    "<manifest package=\"com.teste\">\n" +
                    "    <application android:label=\"Teste\">\n" +
                    "        <activity android:name=\".MainActivity\" android:exported=\"true\" />\n" +
                    "    </application>\n" +
                    "</manifest>\n",
                "strings.xml" to
                    "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n" +
                    "<resources>\n" +
                    "    <string name=\"app_name\">Teste</string>\n" +
                    "</resources>\n"
            )
        )
        assertTrue(SelfCheck.check(project).passed)
    }

    @Test
    fun mismatchedXmlFails() {
        val project = projectWith(
            mapOf("AndroidManifest.xml" to "<manifest><application></manifest>\n")
        )
        assertFalse(SelfCheck.check(project).passed)
    }

    @Test
    fun missingFileFails() {
        val dir = Files.createTempDirectory("selfcheck-missing").toFile()
        val project = GeneratedProject("Teste", "com.teste", dir, listOf("MainActivity.kt"))
        assertFalse(SelfCheck.check(project).passed)
    }

    @Test
    fun extractFencedCodeFindsBlock() {
        val text = "Aqui está:\n```kotlin\nfun main() {}\n```\nPronto."
        assertEquals("fun main() {}", SelfCheck.extractFencedCode(text))
    }

    @Test
    fun extractFencedCodeWithoutBlockIsNull() {
        assertNull(SelfCheck.extractFencedCode("sem bloco aqui"))
    }
}
