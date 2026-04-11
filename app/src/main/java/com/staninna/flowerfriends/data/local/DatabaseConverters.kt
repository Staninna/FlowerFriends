package com.staninna.flowerfriends.data.local

import androidx.room.TypeConverter
import com.staninna.flowerfriends.domain.model.FlowerType
import com.staninna.flowerfriends.domain.model.BloomState
import com.staninna.flowerfriends.domain.model.InteractionType
import com.staninna.flowerfriends.domain.model.PreferredContactMethod
import com.staninna.flowerfriends.domain.model.RelationshipMode

class DatabaseConverters {
    @TypeConverter
    fun toFlowerType(value: String): FlowerType = FlowerType.valueOf(value)

    @TypeConverter
    fun fromFlowerType(value: FlowerType): String = value.name

    @TypeConverter
    fun toBloomState(value: String): BloomState = BloomState.valueOf(value)

    @TypeConverter
    fun fromBloomState(value: BloomState): String = value.name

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

    @TypeConverter
    fun toRelationshipMode(value: String?): RelationshipMode = value?.let {
        RelationshipMode.valueOf(it)
    } ?: RelationshipMode.MIXED

    @TypeConverter
    fun fromRelationshipMode(value: RelationshipMode): String = value.name
}
