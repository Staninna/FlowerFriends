package com.staninna.flowerfriends.data.local

import androidx.room.TypeConverter
import com.staninna.flowerfriends.domain.model.FlowerType
import com.staninna.flowerfriends.domain.model.FriendState
import com.staninna.flowerfriends.domain.model.InteractionType
import com.staninna.flowerfriends.domain.model.PreferredContactMethod

class DatabaseConverters {
    @TypeConverter
    fun toFlowerType(value: String): FlowerType = FlowerType.valueOf(value)

    @TypeConverter
    fun fromFlowerType(value: FlowerType): String = value.name

    @TypeConverter
    fun toFriendState(value: String): FriendState = FriendState.valueOf(value)

    @TypeConverter
    fun fromFriendState(value: FriendState): String = value.name

    @TypeConverter
    fun toInteractionType(value: String): InteractionType = InteractionType.valueOf(value)

    @TypeConverter
    fun fromInteractionType(value: InteractionType): String = value.name

    @TypeConverter
    fun toPreferredContactMethod(value: String?): PreferredContactMethod? = value?.let {
        PreferredContactMethod.valueOf(it)
    }

    @TypeConverter
    fun fromPreferredContactMethod(value: PreferredContactMethod?): String? = value?.name
}
