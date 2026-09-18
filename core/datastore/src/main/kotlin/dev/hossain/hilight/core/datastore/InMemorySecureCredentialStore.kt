package dev.hossain.hilight.core.datastore

import java.util.concurrent.ConcurrentHashMap

/**
 * In-memory implementation of [SecureCredentialStore] suitable for testing or environments
 * without hardware Keystore support.
 */
class InMemorySecureCredentialStore : SecureCredentialStore {
    private val store = ConcurrentHashMap<CredentialKey, String>()

    override suspend fun read(key: CredentialKey): String? = store[key]

    override suspend fun write(
        key: CredentialKey,
        value: String,
    ) {
        store[key] = value
    }

    override suspend fun remove(key: CredentialKey) {
        store.remove(key)
    }

    /**
     * Clears all credentials in memory.
     */
    fun clear() {
        store.clear()
    }
}
