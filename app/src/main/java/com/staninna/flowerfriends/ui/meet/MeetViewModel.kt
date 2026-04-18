package com.staninna.flowerfriends.ui.meet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.staninna.flowerfriends.core.TimeProvider
import com.staninna.flowerfriends.data.repository.MeetRepository
import com.staninna.flowerfriends.meet.MeetCryptoProvider
import com.staninna.flowerfriends.meet.VerifyResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MeetViewModel(
    private val meetRepository: MeetRepository,
    private val crypto: MeetCryptoProvider,
    private val timeProvider: TimeProvider,
) : ViewModel() {

    private val _pairingState = MutableStateFlow<PairingState>(PairingState.Idle)
    val pairingState: StateFlow<PairingState> = _pairingState.asStateFlow()

    private val _meetState = MutableStateFlow<MeetState>(MeetState.Idle)
    val meetState: StateFlow<MeetState> = _meetState.asStateFlow()

    private val _isPaired = MutableStateFlow(false)
    val isPaired: StateFlow<Boolean> = _isPaired.asStateFlow()

    fun checkPairing(bloomId: Long) {
        viewModelScope.launch {
            _isPaired.value = meetRepository.isPaired(bloomId)
        }
    }

    /** Generate this device's pairing QR payload. */
    fun pairingPayload(): String = meetRepository.generatePairingPayload()

    /** Process a scanned pairing QR and store the trusted peer. */
    fun completePairing(bloomId: Long, scannedPayload: String) {
        viewModelScope.launch {
            val info = meetRepository.parsePairingPayload(scannedPayload)
            if (info == null) {
                _pairingState.value = PairingState.Error("Invalid pairing QR code")
                return@launch
            }
            if (info.deviceId == crypto.deviceId()) {
                _pairingState.value = PairingState.Error("Cannot pair with yourself")
                return@launch
            }
            meetRepository.completePairing(bloomId, info)
            _isPaired.value = true
            _pairingState.value = PairingState.Done
        }
    }

    /** Revoke the pairing and delete verified meetings for this bloom. */
    fun revokePairing(bloomId: Long) {
        viewModelScope.launch {
            meetRepository.revokePairing(bloomId)
            _isPaired.value = false
            _pairingState.value = PairingState.Idle
        }
    }

    /** Generate the meet-confirmation QR for this bloom's paired peer. */
    fun generateMeetPayload(bloomId: Long, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            val peerDeviceId = meetRepository.getPeerDeviceId(bloomId)
            if (peerDeviceId == null) {
                onResult(null)
                return@launch
            }
            onResult(meetRepository.generateMeetPayload(peerDeviceId))
        }
    }

    /** Verify a scanned meet QR for this bloom. */
    fun verifyMeeting(bloomId: Long, scannedPayload: String) {
        viewModelScope.launch {
            _meetState.value = MeetState.Verifying
            val result = meetRepository.verifyAndRecordMeeting(
                bloomId = bloomId,
                payload = scannedPayload,
                today = timeProvider.today(),
            )
            _meetState.value = when (result) {
                is VerifyResult.Success -> MeetState.Verified
                is VerifyResult.InvalidPayload -> MeetState.Failed("Invalid QR code")
                is VerifyResult.WrongPeer -> MeetState.Failed("QR is not from your paired friend")
                is VerifyResult.WrongTarget -> MeetState.Failed("QR is not intended for this device")
                is VerifyResult.Expired -> MeetState.Failed("QR code has expired")
                is VerifyResult.DuplicateNonce -> MeetState.Failed("This QR was already used")
                is VerifyResult.InvalidSignature -> MeetState.Failed("Signature verification failed")
            }
        }
    }

    fun resetMeetState() {
        _meetState.value = MeetState.Idle
    }

    fun resetPairingState() {
        _pairingState.value = PairingState.Idle
    }

    companion object {
        fun factory(
            meetRepository: MeetRepository,
            crypto: MeetCryptoProvider,
            timeProvider: TimeProvider,
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MeetViewModel(meetRepository, crypto, timeProvider) as T
                }
            }
    }
}

sealed interface PairingState {
    data object Idle : PairingState
    data object Done : PairingState
    data class Error(val message: String) : PairingState
}

sealed interface MeetState {
    data object Idle : MeetState
    data object Verifying : MeetState
    data object Verified : MeetState
    data class Failed(val message: String) : MeetState
}
