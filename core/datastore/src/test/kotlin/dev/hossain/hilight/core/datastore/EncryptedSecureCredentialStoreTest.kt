package dev.hossain.hilight.core.datastore

import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.nio.ByteBuffer
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

class EncryptedSecureCredentialStoreTest {
    @get:Rule
    val tmpFolder: TemporaryFolder = TemporaryFolder()

    private lateinit var storageDir: File
    private lateinit var store: EncryptedSecureCredentialStore
    private lateinit var testCipher: KeyCipher

    @Before
    fun setup() {
        storageDir = tmpFolder.newFolder("credentials")
        // Use a standard JVM AES-GCM cipher for testing file operations and encryption mechanics
        testCipher = JvmAesGcmCipher()
        store = EncryptedSecureCredentialStore(storageDir, testCipher)
    }

    @Test
    fun read_nonExistentKey_returnsNull() =
        runTest {
            val result = store.read(CredentialKey.GITHUB_TOKEN)
            assertThat(result).isNull()
        }

    @Test
    fun writeAndRead_persistsAndDecryptsCorrectly() =
        runTest {
            val token = "ghp_secure_secret_token_12345"
            store.write(CredentialKey.GITHUB_TOKEN, token)

            val readValue = store.read(CredentialKey.GITHUB_TOKEN)
            assertThat(readValue).isEqualTo(token)

            // Verify the file exists on disk and is NOT stored in plain text
            val file = storageDir.resolve(CredentialKey.GITHUB_TOKEN.keyName)
            assertThat(file.exists()).isTrue()
            val rawBytes = file.readBytes()
            val rawString = String(rawBytes)
            assertThat(rawString).doesNotContain(token)
        }

    @Test
    fun remove_deletesStoredFile() =
        runTest {
            store.write(CredentialKey.CHAT_API_KEY, "sk-test-secret")
            assertThat(store.read(CredentialKey.CHAT_API_KEY)).isEqualTo("sk-test-secret")

            store.remove(CredentialKey.CHAT_API_KEY)
            assertThat(store.read(CredentialKey.CHAT_API_KEY)).isNull()

            val file = storageDir.resolve(CredentialKey.CHAT_API_KEY.keyName)
            assertThat(file.exists()).isFalse()
        }

    @Test
    fun read_corruptedFile_deletesFileAndReturnsNull() =
        runTest {
            val file = storageDir.resolve(CredentialKey.GITHUB_TOKEN.keyName)
            file.writeBytes(byteArrayOf(0x00, 0x01, 0x02, 0x03, 0x04))

            val result = store.read(CredentialKey.GITHUB_TOKEN)
            assertThat(result).isNull()
            assertThat(file.exists()).isFalse()
        }

    @Test
    fun write_overwritesExistingKey() =
        runTest {
            store.write(CredentialKey.CHAT_API_KEY, "old_key")
            assertThat(store.read(CredentialKey.CHAT_API_KEY)).isEqualTo("old_key")

            store.write(CredentialKey.CHAT_API_KEY, "new_key")
            assertThat(store.read(CredentialKey.CHAT_API_KEY)).isEqualTo("new_key")
        }

    /**
     * Test-only [KeyCipher] using standard JDK javax.crypto without depending on Android KeyStore daemon.
     */
    private class JvmAesGcmCipher : KeyCipher {
        private val secretKey = SecretKeySpec(ByteArray(32) { 0x42 }, "AES")
        private val random = SecureRandom()

        override fun encrypt(plainText: String): ByteArray {
            val iv = ByteArray(12).apply { random.nextBytes(this) }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            val cipherText = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

            return ByteBuffer
                .allocate(4 + iv.size + cipherText.size)
                .putInt(iv.size)
                .put(iv)
                .put(cipherText)
                .array()
        }

        override fun decrypt(cipherData: ByteArray): String {
            val buffer = ByteBuffer.wrap(cipherData)
            val ivSize = buffer.int
            val iv = ByteArray(ivSize)
            buffer.get(iv)
            val cipherText = ByteArray(buffer.remaining())
            buffer.get(cipherText)

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(128, iv))
            return String(cipher.doFinal(cipherText), Charsets.UTF_8)
        }
    }
}
