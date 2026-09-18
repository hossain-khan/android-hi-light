package dev.hossain.hilight.core.datastore

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/**
 * File-based [SecureCredentialStore] that encrypts credentials at rest using a [KeyCipher].
 *
 * Each credential is saved in its own private file within [storageDir], written atomically
 * to prevent partial writes. Corrupted or unreadable files are removed safely.
 */
class EncryptedSecureCredentialStore(
    private val storageDir: File,
    private val cipher: KeyCipher,
) : SecureCredentialStore {
    private val mutex = Mutex()

    override suspend fun read(key: CredentialKey): String? =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val file = storageDir.resolve(key.keyName)
                if (!file.exists() || file.length() == 0L) {
                    return@withContext null
                }
                try {
                    val bytes = file.readBytes()
                    cipher.decrypt(bytes)
                } catch (e: Exception) {
                    // Decryption or format failure (e.g. corrupted file, bad tag, key invalidated).
                    // Safely remove the invalid file to recover, without leaking secrets in logs.
                    file.delete()
                    null
                }
            }
        }

    override suspend fun write(
        key: CredentialKey,
        value: String,
    ): Unit =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                if (!storageDir.exists()) {
                    storageDir.mkdirs()
                }
                val encryptedBytes = cipher.encrypt(value)
                val tempFile = File.createTempFile("${key.keyName}_", ".tmp", storageDir)
                try {
                    tempFile.writeBytes(encryptedBytes)
                    val destFile = storageDir.resolve(key.keyName)
                    if (!tempFile.renameTo(destFile)) {
                        tempFile.copyTo(destFile, overwrite = true)
                        tempFile.delete()
                    }
                } catch (e: Exception) {
                    tempFile.delete()
                    throw IOException("Failed to securely store credential", e)
                }
            }
        }

    override suspend fun remove(key: CredentialKey): Unit =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val file = storageDir.resolve(key.keyName)
                if (file.exists()) {
                    file.delete()
                }
            }
        }
}
