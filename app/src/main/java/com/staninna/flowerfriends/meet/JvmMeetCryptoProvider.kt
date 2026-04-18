package com.staninna.flowerfriends.meet

import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.interfaces.ECPrivateKey
import java.security.interfaces.ECPublicKey
import java.security.spec.ECGenParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import java.util.UUID

/**
 * Pure-JVM [MeetCryptoProvider] that works without Android KeyStore.
 * Used in unit tests and for any non-device context.
 */
class JvmMeetCryptoProvider(
    private val id: String = UUID.randomUUID().toString(),
) : MeetCryptoProvider {

    private val keyPair = KeyPairGenerator.getInstance("EC").apply {
        initialize(ECGenParameterSpec("secp256r1"))
    }.generateKeyPair()

    override fun deviceId(): String = id

    override fun publicKeyBase64(): String =
        Base64.getEncoder().encodeToString(keyPair.public.encoded)

    override fun sign(data: ByteArray): String {
        val sig = Signature.getInstance(SIGNATURE_ALG).apply {
            initSign(keyPair.private)
            update(data)
        }
        return Base64.getEncoder().encodeToString(sig.sign())
    }

    override fun verify(data: ByteArray, signatureBase64: String, publicKeyBase64: String): Boolean {
        return try {
            val pubKeyBytes = Base64.getDecoder().decode(publicKeyBase64)
            val pubKey = KeyFactory.getInstance("EC")
                .generatePublic(X509EncodedKeySpec(pubKeyBytes))
            val sig = Signature.getInstance(SIGNATURE_ALG).apply {
                initVerify(pubKey)
                update(data)
            }
            sig.verify(Base64.getDecoder().decode(signatureBase64))
        } catch (_: Exception) {
            false
        }
    }

    companion object {
        private const val SIGNATURE_ALG = "SHA256withECDSA"
    }
}
