package com.staninna.flowerfriends.ui.garden

import com.staninna.flowerfriends.BuildConfig
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.staninna.flowerfriends.calllog.CallLogRepository
import com.staninna.flowerfriends.calllog.RecentCallSuggestion
import com.staninna.flowerfriends.core.AppUpdateChecker
import com.staninna.flowerfriends.core.AppUpdateInfo
import com.staninna.flowerfriends.data.repository.BloomRepository
import com.staninna.flowerfriends.domain.BloomCare
import com.staninna.flowerfriends.domain.model.Bloom
import com.staninna.flowerfriends.domain.model.BloomDraft
import com.staninna.flowerfriends.domain.model.Interaction
import com.staninna.flowerfriends.domain.model.InteractionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class GardenViewModel(
    private val repository: BloomRepository,
    private val callLogRepository: CallLogRepository,
    private val appUpdateChecker: AppUpdateChecker,
) : ViewModel() {
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    private val _recentCallSuggestion = MutableStateFlow<RecentCallSuggestion?>(null)
    val recentCallSuggestion: StateFlow<RecentCallSuggestion?> = _recentCallSuggestion.asStateFlow()
    private val _updateCheckState = MutableStateFlow<UpdateCheckState>(UpdateCheckState.Idle)
    val updateCheckState: StateFlow<UpdateCheckState> = _updateCheckState.asStateFlow()
    private val selectedBloomId = MutableStateFlow<Long?>(null)

    val blooms: StateFlow<List<Bloom>> = repository.observeBlooms()
        .catch { throwable ->
            _errorMessage.value = throwable.message ?: "Garden broke."
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val recentInteractions: StateFlow<List<Interaction>> = selectedBloomId
        .flatMapLatest { bloomId ->
            if (bloomId == null) {
                flowOf(emptyList())
            } else {
                repository.observeRecentInteractions(bloomId)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    init {
        viewModelScope.launch {
            repository.seedIfEmpty()
        }
    }

    fun logCheckIn(bloomId: Long) {
        logCheckIn(bloomId, "")
    }

    fun logCheckIn(
        bloomId: Long,
        note: String,
    ) {
        logInteraction(bloomId, InteractionType.TEXTED, note)
    }

    fun logInteraction(
        bloomId: Long,
        type: InteractionType,
        note: String = "",
    ) {
        viewModelScope.launch {
            repository.logInteraction(bloomId, type, note)
            refreshRecentCallSuggestion()
        }
    }

    fun addBloom(draft: BloomDraft) {
        viewModelScope.launch {
            val bloomId = repository.addBloom(draft)
            maybeShowRecentCallSuggestionForBloom(bloomId, draft.contactLookupKey)
        }
    }

    fun updateBloom(
        bloomId: Long,
        draft: BloomDraft,
    ) {
        viewModelScope.launch {
            repository.updateBloom(bloomId, draft)
            maybeShowRecentCallSuggestionForBloom(bloomId, draft.contactLookupKey)
        }
    }

    fun deleteBloom(bloomId: Long) {
        viewModelScope.launch {
            repository.deleteBloom(bloomId)
        }
    }

    fun savePlan(bloomId: Long, plannedDate: String, note: String) {
        viewModelScope.launch {
            repository.savePlan(bloomId, plannedDate, note)
        }
    }

    fun clearPlan(bloomId: Long) {
        viewModelScope.launch {
            repository.clearPlan(bloomId)
        }
    }

    fun snoozeBloom(
        bloomId: Long,
        until: String,
    ) {
        viewModelScope.launch {
            repository.snoozeBloom(bloomId, until)
        }
    }

    fun completeHangout(
        bloomId: Long,
        note: String = "",
    ) {
        viewModelScope.launch {
            repository.logInteraction(bloomId, InteractionType.HUNG_OUT, note)
        }
    }

    fun selectBloom(bloomId: Long?) {
        selectedBloomId.value = bloomId
    }

    fun todayKey(): String = BloomCare.todayKey()

    fun refreshRecentCallSuggestion() {
        viewModelScope.launch {
            _recentCallSuggestion.value = callLogRepository.findRecentSuggestion(repository.currentBlooms())
        }
    }

    fun checkForUpdates() {
        viewModelScope.launch {
            _updateCheckState.value = UpdateCheckState.Checking
            _updateCheckState.value = try {
                val latest = appUpdateChecker.fetchLatest()
                if (latest.versionCode > BuildConfig.VERSION_CODE) {
                    UpdateCheckState.UpdateAvailable(
                        latest = latest,
                        currentVersion = BuildConfig.VERSION_NAME,
                    )
                } else {
                    UpdateCheckState.UpToDate(
                        currentVersion = BuildConfig.VERSION_NAME,
                        releaseUrl = latest.releaseUrl,
                    )
                }
            } catch (error: Throwable) {
                UpdateCheckState.Error(error.message ?: "Update check failed.")
            }
        }
    }

    private suspend fun maybeShowRecentCallSuggestionForBloom(
        bloomId: Long,
        contactLookupKey: String?,
    ) {
        if (contactLookupKey.isNullOrBlank()) return
        val bloom = repository.currentBlooms().firstOrNull { it.id == bloomId } ?: return
        callLogRepository.findRecentSuggestionForBloom(bloom)?.let { suggestion ->
            _recentCallSuggestion.value = suggestion
        }
    }

    fun clearRecentCallSuggestion() {
        _recentCallSuggestion.value = null
    }

    fun dismissRecentCallSuggestion() {
        val suggestion = _recentCallSuggestion.value ?: return
        viewModelScope.launch {
            callLogRepository.dismissSuggestion(suggestion.key)
            _recentCallSuggestion.value = null
        }
    }

    fun confirmRecentCallSuggestion() {
        val suggestion = _recentCallSuggestion.value ?: return
        viewModelScope.launch {
            callLogRepository.clearDismissedSuggestion()
            repository.logInteraction(suggestion.bloomId, InteractionType.CALLED)
            _recentCallSuggestion.value = callLogRepository.findRecentSuggestion(repository.currentBlooms())
        }
    }

    companion object {
        fun factory(
            repository: BloomRepository,
            callLogRepository: CallLogRepository,
            appUpdateChecker: AppUpdateChecker,
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GardenViewModel(repository, callLogRepository, appUpdateChecker) as T
                }
            }
    }
}

sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data class UpToDate(
        val currentVersion: String,
        val releaseUrl: String,
    ) : UpdateCheckState
    data class UpdateAvailable(
        val latest: AppUpdateInfo,
        val currentVersion: String,
    ) : UpdateCheckState
    data class Error(
        val message: String,
    ) : UpdateCheckState
}
