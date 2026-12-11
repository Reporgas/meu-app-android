package com.meuapp.data

import java.nio.ByteBuffer
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Backup criptografado do Synapse (v1.7.3) — lógica pura, sem Android,
 * para poder testar na JVM.
 *
 * Formato binário do arquivo `.synapsebackup`:
 *   magic "SYNBKP01" (8) | iterations int32 | saltLen int32 | salt |
 *   ivLen int32 | iv | ciphertext AES-256-GCM (com tag)
 *
 * A chave nasce da senha do Gustavo com PBKDF2-HMAC-SHA256 implementado
 * aqui (Mac HmacSHA256 existe em todo Android; SecretKeyFactory
 * PBKDF2WithHmacSHA256 só existe do Android 8 em diante e o minSdk é 24).
 * Salt e IV são aleatórios por arquivo. Senha errada ou arquivo adulterado
 * falham na tag do GCM — nunca devolvem dado pela metade.
 *
 * A senha nunca é guardada. Perdeu a senha, perdeu o backup: isso é
 * avisado na tela antes de exportar.
 */
object BackupCrypto {

    private val MAGIC = "SYNBKP01".toByteArray(Charsets.US_ASCII)
    const val DEFAULT_ITERATIONS = 210_000
    const val MIN_PASSWORD_LENGTH = 8
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val KEY_BYTES = 32
    private const val GCM_TAG_BITS = 128
    private const val MAX_ITERATIONS = 2_000_000

    class BackupException(message: String) : Exception(message)

    fun encrypt(plaintext: ByteArray, password: String): ByteArray {
        require(password.length >= MIN_PASSWORD_LENGTH) {
            "A senha do backup precisa de pelo menos $MIN_PASSWORD_LENGTH caracteres."
        }
        val random = SecureRandom()
        val salt = ByteArray(SALT_BYTES).also { random.nextBytes(it) }
        val iv = ByteArray(IV_BYTES).also { random.nextBytes(it) }
        val key = deriveKey(password, salt, DEFAULT_ITERATIONS)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
        cipher.updateAAD(MAGIC)
        val ciphertext = cipher.doFinal(plaintext)
        key.fill(0)

        val out = ByteBuffer.allocate(
            MAGIC.size + 4 + 4 + salt.size + 4 + iv.size + ciphertext.size
        )
        out.put(MAGIC)
        out.putInt(DEFAULT_ITERATIONS)
        out.putInt(salt.size)
        out.put(salt)
        out.putInt(iv.size)
        out.put(iv)
        out.put(ciphertext)
        return out.array()
    }

    fun decrypt(fileBytes: ByteArray, password: String): ByteArray {
        try {
            val buffer = ByteBuffer.wrap(fileBytes)
            val magic = ByteArray(MAGIC.size)
            buffer.get(magic)
            if (!MessageDigest.isEqual(magic, MAGIC)) {
                throw BackupException("Este arquivo não é um backup do Synapse.")
            }
            val iterations = buffer.int
            if (iterations !in 1..MAX_ITERATIONS) {
                throw BackupException("Backup inválido ou corrompido.")
            }
            val salt = readChunk(buffer, expected = SALT_BYTES)
            val iv = readChunk(buffer, expected = IV_BYTES)
            if (!buffer.hasRemaining()) throw BackupException("Backup inválido ou corrompido.")
            val ciphertext = ByteArray(buffer.remaining()).also { buffer.get(it) }

            val key = deriveKey(password, salt, iterations)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(GCM_TAG_BITS, iv))
            cipher.updateAAD(MAGIC)
            val plaintext = cipher.doFinal(ciphertext)
            key.fill(0)
            return plaintext
        } catch (e: BackupException) {
            throw e
        } catch (_: Exception) {
            // Senha errada e arquivo adulterado caem aqui (tag do GCM).
            // A mensagem não distingue os dois de propósito.
            throw BackupException("Não consegui abrir o backup. Confira a senha e se o arquivo é o backup certo.")
        }
    }

    private fun readChunk(buffer: ByteBuffer, expected: Int): ByteArray {
        val length = buffer.int
        if (length != expected || buffer.remaining() < length) {
            throw BackupException("Backup inválido ou corrompido.")
        }
        return ByteArray(length).also { buffer.get(it) }
    }

    /** PBKDF2-HMAC-SHA256 (RFC 2898) com saída de 32 bytes = 1 bloco. */
    internal fun deriveKey(password: String, salt: ByteArray, iterations: Int): ByteArray {
        val passwordBytes = password.toByteArray(Charsets.UTF_8)
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(passwordBytes, "HmacSHA256"))
        // U1 = PRF(senha, salt || INT32_BE(1))
        mac.update(salt)
        var u = mac.doFinal(byteArrayOf(0, 0, 0, 1))
        val result = u.copyOf()
        repeat(iterations - 1) {
            u = mac.doFinal(u)
            for (i in result.indices) {
                result[i] = (result[i].toInt() xor u[i].toInt()).toByte()
            }
        }
        passwordBytes.fill(0)
        return result.copyOf(KEY_BYTES)
    }
}
