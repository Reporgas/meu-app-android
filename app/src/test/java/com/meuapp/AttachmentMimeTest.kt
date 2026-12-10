package com.meuapp

import com.meuapp.ai.ProjectContext
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * O anexo do chat valida pela extensão do arquivo, não pelo MIME
 * declarado pelo seletor — um .kt renomeado para .jpg não entra.
 * Teste puro de JVM: não usa Context Android nem nada do sistema.
 */
class AttachmentMimeTest {

    @Test
    fun acceptedExtensionsAreTheDocumentedOnes() {
        val accepted = ProjectContext.ATTACHMENT_EXTENSIONS
        assertTrue(accepted.contains("kt"))
        assertTrue(accepted.contains("java"))
        assertTrue(accepted.contains("kts"))
        assertTrue(accepted.contains("txt"))
        assertTrue(accepted.contains("md"))
        assertTrue(accepted.contains("json"))
        assertTrue(accepted.contains("xml"))
        assertTrue(accepted.contains("gradle"))
        assertTrue(accepted.contains("properties"))
    }

    @Test
    fun extensionValidationRejectsMismatch() {
        val accepted = ProjectContext.ATTACHMENT_EXTENSIONS
        // Arquivo de código renomeado para imagem, foto, executável ou áudio.
        assertFalse(accepted.contains("jpg"))
        assertFalse(accepted.contains("png"))
        assertFalse(accepted.contains("exe"))
        assertFalse(accepted.contains("mp3"))
        assertFalse(accepted.contains(""))
    }
}
