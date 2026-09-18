package dev.hossain.hilight.core.datastore

/**
 * Low-level encryption engine for symmetric encryption/decryption of credential payloads.
 */
interface KeyCipher {
    /**
     * Encrypts [plainText] into serialized cipher bytes (containing IV and authenticated ciphertext).
     */
    fun encrypt(plainText: String): ByteArray

    /**
     * Decrypts [cipherData] back into the original plain text string.
     * Throws an exception if data is malformed, corrupted, or cannot be authenticated.
     */
    fun decrypt(cipherData: ByteArray): String
}
