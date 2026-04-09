package com.staninna.flowerfriends.ui.garden

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.staninna.flowerfriends.data.repository.FriendRepository
import com.staninna.flowerfriends.domain.BudCare
import com.staninna.flowerfriends.domain.model.FlowerType
import com.staninna.flowerfriends.domain.model.Friend
import com.staninna.flowerfriends.domain.model.PreferredContactMethod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GardenViewModel(
    private val repository: FriendRepository,
) : ViewModel() {
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val friends: StateFlow<List<Friend>> = repository.observeFriends()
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

    fun waterThisWeek(friendId: Long) {
        viewModelScope.launch {
            repository.waterThisWeek(friendId)
            repository.refreshHealth()
        }
    }

    fun addFriend(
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
            repository.addFriend(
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

    fun updateFriend(
        friendId: Long,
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
            repository.updateFriend(
                friendId,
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

    fun deleteFriend(friendId: Long) {
        viewModelScope.launch {
            repository.deleteFriend(friendId)
        }
    }

    fun savePlan(friendId: Long, plannedDate: String, note: String) {
        viewModelScope.launch {
            repository.savePlan(friendId, plannedDate, note)
        }
    }

    fun clearPlan(friendId: Long) {
        viewModelScope.launch {
            repository.clearPlan(friendId)
        }
    }

    fun completeFertilize(friendId: Long) {
        viewModelScope.launch {
            repository.completeFertilize(friendId)
            repository.refreshHealth()
        }
    }

    fun todayKey(): String = BudCare.todayKey()

    fun waterPoints(): Int = BudCare.waterPointsThisWeek()

    fun refreshHealth() {
        viewModelScope.launch {
            repository.refreshHealth()
        }
    }

    companion object {
        fun factory(repository: FriendRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return GardenViewModel(repository) as T
                }
            }
    }
}
