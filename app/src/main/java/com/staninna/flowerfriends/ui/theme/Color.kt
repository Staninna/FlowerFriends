package com.staninna.flowerfriends.ui.theme

import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF231534)
val Cream = Color(0xFFFFF7E8)
val Cloud = Color(0xFFFFFCF4)
val SkyTop = Color(0xFF8FD8FF)
val SkyBottom = Color(0xFFE2F7FF)
val Bubblegum = Color(0xFFFF7DAE)
val WaterBlue = Color(0xFF68B8FF)
val LemonPop = Color(0xFFFFD54A)
val MintLeaf = Color(0xFF8AE27A)
val Tangerine = Color(0xFFFF9B54)
val PlumJam = Color(0xFF8E62FF)
val Soil = Color(0xFF8D623B)
val Danger = Color(0xFFFF6B6B)
val OutlineSoft = Color(0xFF50345F)
val Success = Color(0xFF2F9E62)
val HealthHigh = Color(0xFF68D391)
val HealthMid = Color(0xFFFFC857)
val HealthLow = Color(0xFFFF8A7A)

object BlossomPalette {
    val backgroundGradient = listOf(SkyTop, SkyBottom)
    val panelGradient = listOf(Cloud, Cream)
    val heroGradient = listOf(LemonPop, Tangerine)
    val waterGradient = listOf(Color(0xFFB9E5FF), WaterBlue)
    val growthGradient = listOf(Color(0xFFC5FFB0), MintLeaf)
    val candyGradient = listOf(Color(0xFFFFC4D8), Bubblegum)
    val outline = Ink
    val shadow = OutlineSoft.copy(alpha = 0.34f)
    val mutedText = Ink.copy(alpha = 0.72f)
    val subtleStroke = OutlineSoft.copy(alpha = 0.18f)
}
