package com.staninna.flowerfriends.ui.garden

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.staninna.flowerfriends.data.repository.BloomRepository
import com.staninna.flowerfriends.domain.BloomCare
import com.staninna.flowerfriends.domain.model.FlowerType
import com.staninna.flowerfriends.domain.model.Bloom
import com.staninna.flowerfriends.domain.model.PreferredContactMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GardenViewModel(
    private val repository: BloomRepository,
) : ViewModel() {
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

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

    init {
        viewModelScope.launch {
            repository.seedIfEmpty()
            repository.refreshHealth()
        }
    }

    fun waterThisWeek(bloomId: Long) {
        viewModelScope.launch {
            repository.waterThisWeek(bloomId)
            repository.refreshHealth()
        }
    }

    fun addBloom(
        name: String,
        nickname: String?,
        flowerType: FlowerType,
        seeEveryDays: Int,
        phoneNumber: String?,
        email: String?,
        address: String?,
        birthday: String?,
        preferredContactMethod: PreferredContactMethod?,
    ) {
        viewModelScope.launch {
            repository.addBloom(
                name = name,
                nickname = nickname,
                flowerType = flowerType,
                seeEveryDays = seeEveryDays,
                phoneNumber = phoneNumber,
                email = email,
                address = address,
                birthday = birthday,
                preferredContactMethod = preferredContactMethod,
            )
            repository.refreshHealth()
        }
    }

    fun updateBloom(
        bloomId: Long,
        name: String,
        nickname: String?,
        flowerType: FlowerType,
        seeEveryDays: Int,
        phoneNumber: String?,
        email: String?,
        address: String?,
        birthday: String?,
        preferredContactMethod: PreferredContactMethod?,
    ) {
        viewModelScope.launch {
            repository.updateBloom(
                bloomId,
                name,
                nickname,
                flowerType,
                seeEveryDays,
                phoneNumber,
                email,
                address,
                birthday,
                preferredContactMethod,
            )
            repository.refreshHealth()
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

    fun completeFertilize(bloomId: Long) {
        viewModelScope.launch {
            repository.completeFertilize(bloomId)
            repository.refreshHealth()
        }
    }

    fun todayKey(): String = BloomCare.todayKey()

    fun waterPoints(): Int = BloomCare.waterPointsThisWeek()

    fun refreshHealth() {
        viewModelScope.launch {
            repository.refreshHealth()
        }
    }

    companion object {
        fun factory(repository: BloomRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GardenViewModel(repository) as T
                }
            }
    }
}
