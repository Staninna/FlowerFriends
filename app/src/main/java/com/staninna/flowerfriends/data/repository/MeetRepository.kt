package com.staninna.flowerfriends.data.repository

import androidx.room.withTransaction
import com.staninna.flowerfriends.data.local.AppDatabase
import com.staninna.flowerfriends.data.local.entity.TrustedPeerEntity
import com.staninna.flowerfriends.data.local.entity.VerifiedMeetingEntity
import com.staninna.flowerfriends.data.toDomain
import com.staninna.flowerfriends.data.toEntity
import com.staninna.flowerfriends.domain.BloomCare
import com.staninna.flowerfriends.domain.model.Interaction
import com.staninna.flowerfriends.domain.model.InteractionType
import com.staninna.flowerfriends.meet.MeetConfirmationService
import com.staninna.flowerfriends.meet.MeetCryptoProvider
import com.staninna.flowerfriends.meet.PairingInfo
import com.staninna.flowerfriends.meet.TrustedPeerInfo
import com.staninna.flowerfriends.meet.VerifyResult
import java.time.LocalDate

class MeetRepository(
    private val database: AppDatabase,
    private val crypto: MeetCryptoProvider,
    private val meetService: MeetConfirmationService,
) {
    private val trustedPeerDao = database.trustedPeerDao()
    private val verifiedMeetingDao = database.verifiedMeetingDao()
    private val bloomDao = database.bloomDao()
    private val interactionDao = database.interactionDao()

    // ── Pairing ──────────────────────────────────────────────────────

    fun generatePairingPayload(): String = meetService.generatePairingPayload()

    fun parsePairingPayload(payload: String): PairingInfo? =
        meetService.parsePairingPayload(payload)

    suspend fun completePairing(bloomId: Long, peerInfo: PairingInfo) {
        trustedPeerDao.insert(
            TrustedPeerEntity(
                bloomId = bloomId,
                peerDeviceId = peerInfo.deviceId,
                peerPublicKey = peerInfo.publicKey,
                pairedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun isPaired(bloomId: Long): Boolean =
        trustedPeerDao.getByBloomId(bloomId) != null

    suspend fun revokePairing(bloomId: Long) {
        trustedPeerDao.deleteByBloomId(bloomId)
        verifiedMeetingDao.deleteByBloomId(bloomId)
    }

    suspend fun getPairedBlooms(): List<Long> =
        trustedPeerDao.getAll().map { it.bloomId }

    // ── Meet confirmation ────────────────────────────────────────────

    fun generateMeetPayload(peerDeviceId: String): String =
        meetService.generateMeetPayload(peerDeviceId)

    suspend fun getPeerDeviceId(bloomId: Long): String? =
        trustedPeerDao.getByBloomId(bloomId)?.peerDeviceId

    /**
     * Verify a scanned meet QR for a specific bloom.
     * On success, stores the verified meeting proof, updates the bloom, and
     * logs a VERIFIED_IN_PERSON interaction.
     */
    suspend fun verifyAndRecordMeeting(
        bloomId: Long,
        payload: String,
        today: LocalDate,
    ): VerifyResult {
        val peer = trustedPeerDao.getByBloomId(bloomId) ?: return VerifyResult.WrongPeer

        val peerInfo = TrustedPeerInfo(
            peerDeviceId = peer.peerDeviceId,
            peerPublicKey = peer.peerPublicKey,
        )

        // Collect used nonces for this peer
        val usedNonces = verifiedMeetingDao.getByBloomId(bloomId)
            .map { it.nonce }
            .toSet()

        val result = meetService.verifyMeetPayload(payload, peerInfo, usedNonces)

        if (result is VerifyResult.Success) {
            database.withTransaction {
                // Store verified meeting proof
                verifiedMeetingDao.insert(
                    VerifiedMeetingEntity(
                        bloomId = bloomId,
                        peerDeviceId = peer.peerDeviceId,
                        verifiedAt = System.currentTimeMillis(),
                        nonce = result.nonce,
                    ),
                )

                // Update bloom lastInPersonAt
                val bloom = bloomDao.getBloom(bloomId)?.toDomain() ?: return@withTransaction
                val updated = BloomCare.completeHangout(bloom, today)
                bloomDao.update(updated.toEntity())

                // Log interaction
                interactionDao.insert(
                    Interaction(
                        id = 0,
                        bloomId = bloomId,
                        type = InteractionType.VERIFIED_IN_PERSON,
                        happenedAt = System.currentTimeMillis(),
                        note = "Verified in-person meeting",
                    ).toEntity(),
                )
            }
        }

        return result
    }
}
