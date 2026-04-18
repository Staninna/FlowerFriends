package com.staninna.flowerfriends.meet

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.Signature
import java.security.KeyFactory
import java.security.spec.X509EncodedKeySpec
import java.util.UUID

/**
 * Production [MeetCryptoProvider] backed by the Android KeyStore (ECDSA / P-256).
 *
 * The private key never leaves the hardware-backed store.  The device ID is
 * persisted in SharedPreferences so it survives key rotations if the user
 * ever clears app data.
 */
class AndroidMeetCryptoProvider(context: Context) : MeetCryptoProvider {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val cachedDeviceId: String by lazy {
        prefs.getString(KEY_DEVICE_ID, null) ?: UUID.randomUUID().toString().also {
            prefs.edit().putString(KEY_DEVICE_ID, it).apply()
        }
    }

    init {
        ensureKeyPair()
    }

    override fun deviceId(): String = cachedDeviceId

    override fun publicKeyBase64(): String {
        val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val pubKey = ks.getCertificate(KEY_ALIAS)?.publicKey
            ?: throw IllegalStateException("Meet keypair missing")
        return android.util.Base64.encodeToString(pubKey.encoded, android.util.Base64.NO_WRAP)
    }

    override fun sign(data: ByteArray): String {
        val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val privateKey = (ks.getEntry(KEY_ALIAS, null) as KeyStore.PrivateKeyEntry).privateKey
        val sig = Signature.getInstance(SIGNATURE_ALG).apply {
            initSign(privateKey)
            update(data)
        }
        return android.util.Base64.encodeToString(sig.sign(), android.util.Base64.NO_WRAP)
    }

    override fun verify(data: ByteArray, signatureBase64: String, publicKeyBase64: String): Boolean {
        return try {
            val pubKeyBytes = android.util.Base64.decode(publicKeyBase64, android.util.Base64.NO_WRAP)
            val keySpec = X509EncodedKeySpec(pubKeyBytes)
            val pubKey = KeyFactory.getInstance(KeyProperties.KEY_ALGORITHM_EC).generatePublic(keySpec)
            val sig = Signature.getInstance(SIGNATURE_ALG).apply {
                initVerify(pubKey)
                update(data)
            }
            sig.verify(android.util.Base64.decode(signatureBase64, android.util.Base64.NO_WRAP))
        } catch (_: Exception) {
            false
        }
    }

    private fun ensureKeyPair() {
        val ks = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        if (ks.containsAlias(KEY_ALIAS)) return

        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_SIGN or KeyProperties.PURPOSE_VERIFY,
        )
            .setDigests(KeyProperties.DIGEST_SHA256)
            .build()

        KeyPairGenerator.getInstance(KeyProperties.KEY_ALGORITHM_EC, KEYSTORE_PROVIDER).apply {
            initialize(spec)
            generateKeyPair()
        }
    }

    companion object {
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "flowerfriends_meet_key"
        private const val SIGNATURE_ALG = "SHA256withECDSA"
        private const val PREFS_NAME = "meet_device_prefs"
        private const val KEY_DEVICE_ID = "device_id"
    }
}
