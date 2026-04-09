package com.staninna.flowerfriends.ui

import androidx.annotation.DrawableRes
import com.staninna.flowerfriends.R
import com.staninna.flowerfriends.domain.model.FlowerType

data class FlowerSpriteSet(
    val type: FlowerType,
    val label: String,
    @param:DrawableRes val healthyRes: Int,
    @param:DrawableRes val sickRes: Int,
    @param:DrawableRes val joeverRes: Int,
)

val FlowerCatalog = listOf(
    FlowerSpriteSet(FlowerType.BLUE, "Blue", R.drawable.blue_flower_0, R.drawable.blue_flower_1, R.drawable.blue_flower_2),
    FlowerSpriteSet(FlowerType.DAFFODIL, "Daffodil", R.drawable.daffodil_0, R.drawable.daffodil_1, R.drawable.daffodil_2),
    FlowerSpriteSet(FlowerType.PINK, "Pink", R.drawable.pink_0, R.drawable.pink_1, R.drawable.pink_2),
    FlowerSpriteSet(FlowerType.TULIP, "Tulip", R.drawable.tulip_0, R.drawable.tulip_1, R.drawable.tulip_2),
    FlowerSpriteSet(FlowerType.PURPLE, "Purple", R.drawable.purple_0, R.drawable.purple_1, R.drawable.purple_2),
    FlowerSpriteSet(FlowerType.DAISY, "Daisy", R.drawable.daisy_0, R.drawable.daisy_1, R.drawable.daisy_2),
)

fun spriteSetFor(type: FlowerType): FlowerSpriteSet = FlowerCatalog.first { it.type == type }

@DrawableRes
fun flowerImageForHealth(type: FlowerType, health: Double): Int {
    val sprites = spriteSetFor(type)
    return when {
        health < 50.0 -> sprites.joeverRes
        health < 70.0 -> sprites.sickRes
        else -> sprites.healthyRes
    }
}
