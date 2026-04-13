package com.staninna.flowerfriends.meet

/**
 * Abstraction over signing and verification so the implementation can be
 * swapped (e.g. AndroidKeyStore in production, pure-Java in tests).
 */
interface MeetCryptoProvider {
    /** Stable device identifier persisted across launches. */
    fun deviceId(): String

    /** Base-64-encoded public key for sharing during pairing. */
    fun publicKeyBase64(): String

    /** Sign [data] with the local private key; return Base-64 signature. */
    fun sign(data: ByteArray): String

    /** Verify [signatureBase64] over [data] using the given [publicKeyBase64]. */
    fun verify(data: ByteArray, signatureBase64: String, publicKeyBase64: String): Boolean
}
