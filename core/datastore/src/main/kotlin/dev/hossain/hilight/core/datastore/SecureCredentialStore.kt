package dev.hossain.hilight.core.datastore

/**
 * Storage abstraction for sensitive credentials, protecting them at rest using
 * hardware-backed encryption.
 */
interface SecureCredentialStore {
    /**
     * Reads the decrypted credential value for [key], or returns null if not stored or unreadable.
     */
    suspend fun read(key: CredentialKey): String?

    /**
     * Encrypts and writes [value] for [key].
     */
    suspend fun write(
        key: CredentialKey,
        value: String,
    )

    /**
     * Removes the stored credential for [key] if present.
     */
    suspend fun remove(key: CredentialKey)
}
