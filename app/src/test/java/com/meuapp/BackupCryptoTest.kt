package com.meuapp

import com.meuapp.data.BackupCrypto
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupCryptoTest {

    private val password = "frase-segura-do-gustavo"

    @Test
    fun `roundtrip devolve o conteudo original`() {
        val plain = """{"chave":"segredo-de-teste","fatos":["mora em Curitiba"]}"""
            .toByteArray(Charsets.UTF_8)
        val encrypted = BackupCrypto.encrypt(plain, password)
        assertArrayEquals(plain, BackupCrypto.decrypt(encrypted, password))
    }

    @Test
    fun `arquivo nao expoe chave nem fato em claro`() {
        val plain = "minha-chave-secreta-e-meu-fato".toByteArray(Charsets.UTF_8)
        val encrypted = BackupCrypto.encrypt(plain, password)
        val asText = String(encrypted, Charsets.ISO_8859_1)
        assertFalse(asText.contains("minha-chave-secreta"))
        assertFalse(asText.contains("meu-fato"))
        assertTrue(asText.startsWith("SYNBKP01"))
    }

    @Test
    fun `senha errada nao abre o backup`() {
        val encrypted = BackupCrypto.encrypt("dados".toByteArray(), password)
        assertThrows(BackupCrypto.BackupException::class.java) {
            BackupCrypto.decrypt(encrypted, "senha-errada-mesmo")
        }
    }

    @Test
    fun `arquivo adulterado nao abre`() {
        val encrypted = BackupCrypto.encrypt("dados importantes".toByteArray(), password)
        encrypted[encrypted.lastIndex] = (encrypted.last().toInt() xor 1).toByte()
        assertThrows(BackupCrypto.BackupException::class.java) {
            BackupCrypto.decrypt(encrypted, password)
        }
    }

    @Test
    fun `arquivo que nao e backup e recusado`() {
        assertThrows(BackupCrypto.BackupException::class.java) {
            BackupCrypto.decrypt("isto nao e backup".toByteArray(), password)
        }
    }

    @Test
    fun `senha curta e recusada na exportacao`() {
        assertThrows(IllegalArgumentException::class.java) {
            BackupCrypto.encrypt("dados".toByteArray(), "curta")
        }
    }

    @Test
    fun `dois backups do mesmo conteudo sao diferentes`() {
        val plain = "mesmo conteudo".toByteArray()
        val first = BackupCrypto.encrypt(plain, password)
        val second = BackupCrypto.encrypt(plain, password)
        assertFalse(first.contentEquals(second))
        assertArrayEquals(plain, BackupCrypto.decrypt(first, password))
        assertArrayEquals(plain, BackupCrypto.decrypt(second, password))
    }

    @Test
    fun `pbkdf2 bate com vetor conhecido`() {
        // Vetor PBKDF2-HMAC-SHA256 publicado: senha "password", salt "salt",
        // 1 iteração, 32 bytes.
        val key = BackupCrypto.deriveKey("password", "salt".toByteArray(), 1)
        val hex = key.joinToString("") { "%02x".format(it) }
        assertEquals(
            "120fb6cffcf8b32c43e7225256c4f837a86548c92ccc35480805987cb70be17b",
            hex
        )
    }
}
