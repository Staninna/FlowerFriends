package com.staninna.flowerfriends.meet

import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.util.UUID

/**
 * Generates and verifies meet-confirmation QR payloads.
 *
 * Payload JSON (sorted-key canonical form used for signing):
 * ```
 * { "v":1, "p":"meet", "s":"<signerDeviceId>", "d":"<peerDeviceId>",
 *   "t":<timeBucket>, "n":"<nonce>" }
 * ```
 *
 * The signature covers the canonical JSON bytes (without the `sig` field).
 */
class MeetConfirmationService(
    private val crypto: MeetCryptoProvider,
    private val clock: () -> Long = { System.currentTimeMillis() },
    private val allowedDriftSeconds: Long = DEFAULT_ALLOWED_DRIFT_SECONDS,
) {

    // ── QR generation ────────────────────────────────────────────────

    /**
     * Build a signed meet-QR payload targeting [peerDeviceId].
     * The QR rotates every [BUCKET_SIZE_SECONDS] seconds.
     */
    fun generateMeetPayload(peerDeviceId: String): String {
        val timeBucket = clock() / 1_000 / BUCKET_SIZE_SECONDS
        val nonce = UUID.randomUUID().toString()

        val canonical = canonicalPayload(
            signerDeviceId = crypto.deviceId(),
            peerDeviceId = peerDeviceId,
            timeBucket = timeBucket,
            nonce = nonce,
        )
        val signature = crypto.sign(canonical.toByteArray(StandardCharsets.UTF_8))

        return JSONObject().apply {
            put("v", VERSION)
            put("p", PURPOSE_MEET)
            put("s", crypto.deviceId())
            put("d", peerDeviceId)
            put("t", timeBucket)
            put("n", nonce)
            put("sig", signature)
        }.toString()
    }

    // ── QR verification ──────────────────────────────────────────────

    /**
     * Verify a scanned meet payload.
     *
     * @param payload      raw JSON string from the QR code
     * @param trustedPeer  the trusted peer record for the bloom being confirmed
     * @return [VerifyResult] indicating success or the specific failure reason
     */
    fun verifyMeetPayload(
        payload: String,
        trustedPeer: TrustedPeerInfo,
        usedNonces: Set<String>,
    ): VerifyResult {
        val json = try {
            JSONObject(payload)
        } catch (_: Exception) {
            return VerifyResult.InvalidPayload
        }

        if (json.optInt("v") != VERSION) return VerifyResult.InvalidPayload
        if (json.optString("p") != PURPOSE_MEET) return VerifyResult.InvalidPayload

        val signerDeviceId = json.optString("s")
        val peerDeviceId = json.optString("d")
        val timeBucket = json.optLong("t", -1)
        val nonce = json.optString("n")
        val signature = json.optString("sig")

        if (signerDeviceId.isBlank() || peerDeviceId.isBlank() ||
            timeBucket < 0 || nonce.isBlank() || signature.isBlank()
        ) {
            return VerifyResult.InvalidPayload
        }

        // Check peer identity
        if (signerDeviceId != trustedPeer.peerDeviceId) return VerifyResult.WrongPeer
        if (peerDeviceId != crypto.deviceId()) return VerifyResult.WrongTarget

        // Check time drift
        val nowBucket = clock() / 1_000 / BUCKET_SIZE_SECONDS
        val driftBuckets = allowedDriftSeconds / BUCKET_SIZE_SECONDS
        if (kotlin.math.abs(nowBucket - timeBucket) > driftBuckets) return VerifyResult.Expired

        // Check nonce replay
        if (nonce in usedNonces) return VerifyResult.DuplicateNonce

        // Verify signature
        val canonical = canonicalPayload(
            signerDeviceId = signerDeviceId,
            peerDeviceId = peerDeviceId,
            timeBucket = timeBucket,
            nonce = nonce,
        )
        val valid = crypto.verify(
            canonical.toByteArray(StandardCharsets.UTF_8),
            signature,
            trustedPeer.peerPublicKey,
        )
        if (!valid) return VerifyResult.InvalidSignature

        return VerifyResult.Success(nonce = nonce, timeBucket = timeBucket)
    }

    // ── Pairing QR helpers ───────────────────────────────────────────

    fun generatePairingPayload(): String {
        return JSONObject().apply {
            put("v", VERSION)
            put("p", PURPOSE_PAIR)
            put("deviceId", crypto.deviceId())
            put("publicKey", crypto.publicKeyBase64())
        }.toString()
    }

    fun parsePairingPayload(payload: String): PairingInfo? {
        return try {
            val json = JSONObject(payload)
            if (json.optInt("v") != VERSION) return null
            if (json.optString("p") != PURPOSE_PAIR) return null
            val deviceId = json.optString("deviceId")
            val publicKey = json.optString("publicKey")
            if (deviceId.isBlank() || publicKey.isBlank()) return null
            PairingInfo(deviceId = deviceId, publicKey = publicKey)
        } catch (_: Exception) {
            null
        }
    }

    // ── Internals ────────────────────────────────────────────────────

    private fun canonicalPayload(
        signerDeviceId: String,
        peerDeviceId: String,
        timeBucket: Long,
        nonce: String,
    ): String {
        // Deterministic JSON for signing (sorted keys, no whitespace)
        return """{"d":"$peerDeviceId","n":"$nonce","p":"$PURPOSE_MEET","s":"$signerDeviceId","t":$timeBucket,"v":$VERSION}"""
    }

    companion object {
        const val VERSION = 1
        const val BUCKET_SIZE_SECONDS = 30L
        const val DEFAULT_ALLOWED_DRIFT_SECONDS = 300L
        private const val PURPOSE_MEET = "meet"
        private const val PURPOSE_PAIR = "pair"
    }
}

/** Info extracted from a scanned pairing QR. */
data class PairingInfo(
    val deviceId: String,
    val publicKey: String,
)

/** Minimal peer info needed for verification. */
data class TrustedPeerInfo(
    val peerDeviceId: String,
    val peerPublicKey: String,
)

/** Result of verifying a meet QR payload. */
sealed interface VerifyResult {
    data class Success(val nonce: String, val timeBucket: Long) : VerifyResult
    data object InvalidPayload : VerifyResult
    data object WrongPeer : VerifyResult
    data object WrongTarget : VerifyResult
    data object Expired : VerifyResult
    data object DuplicateNonce : VerifyResult
    data object InvalidSignature : VerifyResult
}
