package com.staninna.flowerfriends

import com.staninna.flowerfriends.meet.JvmMeetCryptoProvider
import com.staninna.flowerfriends.meet.MeetConfirmationService
import com.staninna.flowerfriends.meet.TrustedPeerInfo
import com.staninna.flowerfriends.meet.VerifyResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MeetConfirmationServiceTest {

    private fun makePair(): Pair<ServiceWithCrypto, ServiceWithCrypto> {
        val aliceCrypto = JvmMeetCryptoProvider(id = "alice-device")
        val bobCrypto = JvmMeetCryptoProvider(id = "bob-device")
        val now = System.currentTimeMillis()
        val aliceService = ServiceWithCrypto(
            crypto = aliceCrypto,
            service = MeetConfirmationService(aliceCrypto, clock = { now }),
        )
        val bobService = ServiceWithCrypto(
            crypto = bobCrypto,
            service = MeetConfirmationService(bobCrypto, clock = { now }),
        )
        return aliceService to bobService
    }

    data class ServiceWithCrypto(
        val crypto: JvmMeetCryptoProvider,
        val service: MeetConfirmationService,
    )

    // ── Valid meet ───────────────────────────────────────────────

    @Test
    fun `valid meet payload is accepted`() {
        val (alice, bob) = makePair()

        // Alice generates payload targeting Bob
        val payload = alice.service.generateMeetPayload(bob.crypto.deviceId())

        // Bob verifies it
        val peerInfo = TrustedPeerInfo(
            peerDeviceId = alice.crypto.deviceId(),
            peerPublicKey = alice.crypto.publicKeyBase64(),
        )
        val result = bob.service.verifyMeetPayload(payload, peerInfo, emptySet())

        assertTrue("Expected Success but got $result", result is VerifyResult.Success)
    }

    // ── Expired ─────────────────────────────────────────────────

    @Test
    fun `expired meet payload is rejected`() {
        val aliceCrypto = JvmMeetCryptoProvider(id = "alice-device")
        val bobCrypto = JvmMeetCryptoProvider(id = "bob-device")

        val pastTime = System.currentTimeMillis() - 600_000L // 10 minutes ago
        val aliceService = MeetConfirmationService(aliceCrypto, clock = { pastTime })

        val payload = aliceService.generateMeetPayload(bobCrypto.deviceId())

        // Bob uses current time
        val bobService = MeetConfirmationService(bobCrypto)
        val peerInfo = TrustedPeerInfo(
            peerDeviceId = aliceCrypto.deviceId(),
            peerPublicKey = aliceCrypto.publicKeyBase64(),
        )
        val result = bobService.verifyMeetPayload(payload, peerInfo, emptySet())

        assertEquals(VerifyResult.Expired, result)
    }

    // ── Duplicate nonce ─────────────────────────────────────────

    @Test
    fun `duplicate nonce is rejected`() {
        val (alice, bob) = makePair()

        val payload = alice.service.generateMeetPayload(bob.crypto.deviceId())

        val peerInfo = TrustedPeerInfo(
            peerDeviceId = alice.crypto.deviceId(),
            peerPublicKey = alice.crypto.publicKeyBase64(),
        )

        // First scan succeeds
        val firstResult = bob.service.verifyMeetPayload(payload, peerInfo, emptySet())
        assertTrue(firstResult is VerifyResult.Success)

        // Second scan with same nonce in usedNonces set
        val usedNonces = setOf((firstResult as VerifyResult.Success).nonce)
        val secondResult = bob.service.verifyMeetPayload(payload, peerInfo, usedNonces)

        assertEquals(VerifyResult.DuplicateNonce, secondResult)
    }

    // ── Wrong peer ──────────────────────────────────────────────

    @Test
    fun `wrong peer device ID is rejected`() {
        val (alice, bob) = makePair()
        val evilCrypto = JvmMeetCryptoProvider(id = "evil-device")

        val payload = alice.service.generateMeetPayload(bob.crypto.deviceId())

        // Bob tries to verify but thinks the peer is "evil-device"
        val wrongPeerInfo = TrustedPeerInfo(
            peerDeviceId = evilCrypto.deviceId(),
            peerPublicKey = evilCrypto.publicKeyBase64(),
        )
        val result = bob.service.verifyMeetPayload(payload, wrongPeerInfo, emptySet())

        assertEquals(VerifyResult.WrongPeer, result)
    }

    // ── Wrong target ────────────────────────────────────────────

    @Test
    fun `payload intended for different device is rejected`() {
        val (alice, _) = makePair()
        val charlieCrypto = JvmMeetCryptoProvider(id = "charlie-device")
        val eavesdropperCrypto = JvmMeetCryptoProvider(id = "eavesdropper-device")

        // Alice generates payload for Charlie
        val payload = alice.service.generateMeetPayload(charlieCrypto.deviceId())

        // Eavesdropper tries to verify (has correct signer info but wrong target)
        val eaveService = MeetConfirmationService(eavesdropperCrypto)
        val peerInfo = TrustedPeerInfo(
            peerDeviceId = alice.crypto.deviceId(),
            peerPublicKey = alice.crypto.publicKeyBase64(),
        )
        val result = eaveService.verifyMeetPayload(payload, peerInfo, emptySet())

        assertEquals(VerifyResult.WrongTarget, result)
    }

    // ── Invalid signature ───────────────────────────────────────

    @Test
    fun `tampered payload fails signature verification`() {
        val (alice, bob) = makePair()

        val payload = alice.service.generateMeetPayload(bob.crypto.deviceId())

        // Use the correct device ID but wrong public key
        val fakeCrypto = JvmMeetCryptoProvider(id = alice.crypto.deviceId())
        val peerInfo = TrustedPeerInfo(
            peerDeviceId = alice.crypto.deviceId(),
            peerPublicKey = fakeCrypto.publicKeyBase64(), // different key!
        )
        val result = bob.service.verifyMeetPayload(payload, peerInfo, emptySet())

        assertEquals(VerifyResult.InvalidSignature, result)
    }

    // ── Pairing payload round-trip ──────────────────────────────

    @Test
    fun `pairing payload round trip works`() {
        val aliceCrypto = JvmMeetCryptoProvider(id = "alice-device")
        val service = MeetConfirmationService(aliceCrypto)

        val payload = service.generatePairingPayload()
        val info = service.parsePairingPayload(payload)

        assertNotNull(info)
        assertEquals("alice-device", info!!.deviceId)
        assertEquals(aliceCrypto.publicKeyBase64(), info.publicKey)
    }

    @Test
    fun `invalid pairing payload returns null`() {
        val aliceCrypto = JvmMeetCryptoProvider(id = "alice-device")
        val service = MeetConfirmationService(aliceCrypto)

        assertNull(service.parsePairingPayload("not json"))
        assertNull(service.parsePairingPayload("""{"v":1,"p":"wrong"}"""))
        assertNull(service.parsePairingPayload("""{"v":2,"p":"pair","deviceId":"x","publicKey":"y"}"""))
    }

    // ── Configurable drift ──────────────────────────────────────

    @Test
    fun `payload within custom drift is accepted`() {
        val aliceCrypto = JvmMeetCryptoProvider(id = "alice-device")
        val bobCrypto = JvmMeetCryptoProvider(id = "bob-device")

        val now = System.currentTimeMillis()
        // Alice signs 60 seconds ago
        val aliceService = MeetConfirmationService(aliceCrypto, clock = { now - 60_000 })

        val payload = aliceService.generateMeetPayload(bobCrypto.deviceId())

        // Bob uses current time with generous 120s drift
        val bobService = MeetConfirmationService(bobCrypto, clock = { now }, allowedDriftSeconds = 120)
        val peerInfo = TrustedPeerInfo(
            peerDeviceId = aliceCrypto.deviceId(),
            peerPublicKey = aliceCrypto.publicKeyBase64(),
        )
        val result = bobService.verifyMeetPayload(payload, peerInfo, emptySet())

        assertTrue("Expected Success but got $result", result is VerifyResult.Success)
    }

    @Test
    fun `payload outside custom drift is rejected`() {
        val aliceCrypto = JvmMeetCryptoProvider(id = "alice-device")
        val bobCrypto = JvmMeetCryptoProvider(id = "bob-device")

        val now = System.currentTimeMillis()
        // Alice signs 60 seconds ago
        val aliceService = MeetConfirmationService(aliceCrypto, clock = { now - 60_000 })

        val payload = aliceService.generateMeetPayload(bobCrypto.deviceId())

        // Bob uses current time with tight 30s drift
        val bobService = MeetConfirmationService(bobCrypto, clock = { now }, allowedDriftSeconds = 30)
        val peerInfo = TrustedPeerInfo(
            peerDeviceId = aliceCrypto.deviceId(),
            peerPublicKey = aliceCrypto.publicKeyBase64(),
        )
        val result = bobService.verifyMeetPayload(payload, peerInfo, emptySet())

        assertEquals(VerifyResult.Expired, result)
    }

    // ── Invalid payload format ──────────────────────────────────

    @Test
    fun `garbage payload returns InvalidPayload`() {
        val bobCrypto = JvmMeetCryptoProvider(id = "bob-device")
        val service = MeetConfirmationService(bobCrypto)
        val peerInfo = TrustedPeerInfo(peerDeviceId = "alice", peerPublicKey = "key")

        assertEquals(
            VerifyResult.InvalidPayload,
            service.verifyMeetPayload("not json at all", peerInfo, emptySet()),
        )
        assertEquals(
            VerifyResult.InvalidPayload,
            service.verifyMeetPayload("""{"v":99}""", peerInfo, emptySet()),
        )
    }
}
