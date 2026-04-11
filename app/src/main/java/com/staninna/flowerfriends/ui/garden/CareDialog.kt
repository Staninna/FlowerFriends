package com.staninna.flowerfriends.ui.garden

import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.staninna.flowerfriends.domain.BloomCare
import com.staninna.flowerfriends.domain.model.Bloom
import com.staninna.flowerfriends.domain.model.RelationshipMode
import com.staninna.flowerfriends.ui.theme.BlossomPalette
import com.staninna.flowerfriends.ui.theme.Bubblegum
import com.staninna.flowerfriends.ui.theme.Cream
import com.staninna.flowerfriends.ui.theme.HealthHigh
import com.staninna.flowerfriends.ui.theme.HealthLow
import com.staninna.flowerfriends.ui.theme.HealthMid
import com.staninna.flowerfriends.ui.theme.Ink
import com.staninna.flowerfriends.ui.theme.StickerButton
import com.staninna.flowerfriends.ui.theme.StickerChip
import com.staninna.flowerfriends.ui.theme.StickerListItem
import com.staninna.flowerfriends.ui.theme.StickerSectionTitle
import com.staninna.flowerfriends.ui.theme.StickerSurface
import com.staninna.flowerfriends.ui.theme.StickerTextField
import java.time.LocalDate

@Composable
internal fun CareDialog(
    bloom: Bloom,
    compact: Boolean,
    todayKey: String,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onLogCheckIn: () -> Unit,
    onSavePlan: (String, String) -> Unit,
    onClearPlan: () -> Unit,
    onCompleteHangout: () -> Unit,
) {
    var tab by rememberSaveable(bloom.id) { mutableStateOf("water") }
    var planDate by rememberSaveable(bloom.id, bloom.plannedDate) { mutableStateOf(bloom.plannedDate ?: todayKey) }
    var planNote by rememberSaveable(bloom.id, bloom.planNote) { mutableStateOf(bloom.planNote) }
    val uriHandler = LocalUriHandler.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Ink.copy(alpha = 0.35f))
                .clickable(onClick = onDismiss),
            contentAlignment = if (compact) Alignment.BottomCenter else Alignment.Center,
        ) {
            StickerSurface(
                modifier = Modifier
                    .widthIn(max = if (compact) 380.dp else 440.dp)
                    .fillMaxWidth()
                    .clickable(enabled = false, onClick = {})
                    .navigationBarsPadding()
                    .padding(horizontal = if (compact) 12.dp else 20.dp, vertical = if (compact) 0.dp else 20.dp),
                shape = RoundedCornerShape(
                    topStart = 28.dp,
                    topEnd = 28.dp,
                    bottomStart = if (compact) 0.dp else 28.dp,
                    bottomEnd = if (compact) 0.dp else 28.dp,
                ),
                containerColor = Cream,
                shadowColor = Bubblegum.copy(alpha = 0.14f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .animateContentSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        StickerSectionTitle(
                            eyebrow = "Bloom",
                            title = bloom.nickname?.takeIf { it.isNotBlank() }?.let { "${bloom.name} \"$it\"" } ?: bloom.name,
                            body = "${bloom.relationshipMode.label} rhythm",
                            modifier = Modifier.weight(1f),
                        )
                        StickerButton(
                            text = "Edit",
                            onClick = onEdit,
                            modifier = Modifier.width(92.dp),
                            containerColor = Color(0xFFFFE7A3),
                        )
                    }

                    CareHealthBar(
                        health = bloom.health,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    val metaLines = listOfNotNull(
                        bloom.birthday?.takeIf { it.isNotBlank() }?.let { "Birthday $it" },
                        bloom.address?.takeIf { it.isNotBlank() }?.let { "Near $it" },
                    )
                    if (metaLines.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            metaLines.forEach { line ->
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BlossomPalette.mutedText,
                                )
                            }
                        }
                    }

                    CareContactActions(
                        phoneNumber = bloom.phoneNumber,
                        email = bloom.email,
                        address = bloom.address,
                        onOpenPhone = {
                            bloom.phoneNumber?.let { uriHandler.openUri("tel:${it.filterNot(Char::isWhitespace)}") }
                        },
                        onOpenEmail = {
                            bloom.email?.let { uriHandler.openUri("mailto:$it") }
                        },
                        onOpenAddress = {
                            bloom.address?.let { uriHandler.openUri("geo:0,0?q=${Uri.encode(it)}") }
                        },
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StickerChip(
                            text = "Water",
                            selected = tab == "water",
                            onClick = { tab = "water" },
                            selectedColor = Color(0xFFD7ECFF),
                        )
                        StickerChip(
                            text = "Fertilize",
                            selected = tab == "fertilize",
                            onClick = { tab = "fertilize" },
                            selectedColor = Color(0xFFDDF5D6),
                        )
                    }

                    if (tab == "water") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = careWaterCopy(bloom.relationshipMode),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Ink,
                            )
                            Text(
                                text = "Last logged chat: ${careRelativeDateLabel(bloom.lastChattedAt, "not yet")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BlossomPalette.mutedText,
                            )
                            StickerButton(
                                text = "Log check-in",
                                onClick = onLogCheckIn,
                                containerColor = Color(0xFFD7ECFF),
                                contentColor = Ink,
                            )
                        }
                    } else {
                        val hasPlan = bloom.plannedDate != null
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = careFertilizeCopy(bloom.relationshipMode),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Ink,
                            )
                            Text(
                                text = "Last seen: ${careRelativeDateLabel(bloom.lastInPersonAt, "not yet")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BlossomPalette.mutedText,
                            )

                            if (hasPlan) {
                                HorizontalDivider(color = BlossomPalette.subtleStroke, thickness = 2.dp)
                                Text(
                                    text = "Planned ${bloom.plannedDate}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Ink,
                                )
                                if (bloom.planNote.isNotBlank()) {
                                    Text(
                                        text = bloom.planNote,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BlossomPalette.mutedText,
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StickerButton(
                                        text = "We met",
                                        onClick = onCompleteHangout,
                                        modifier = Modifier.weight(1f),
                                        containerColor = Color(0xFFDDF5D6),
                                    )
                                    StickerButton(
                                        text = "Clear",
                                        onClick = onClearPlan,
                                        modifier = Modifier.weight(1f),
                                        containerColor = Color(0xFFF5E0E7),
                                    )
                                }
                            } else {
                                DatePickerField(
                                    value = planDate,
                                    onDateSelected = { planDate = it },
                                )
                                StickerTextField(
                                    value = planNote,
                                    onValueChange = { planNote = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = "Plan",
                                    placeholder = {
                                        Text("Coffee, walk, museum...")
                                    },
                                    minLines = 3,
                                )
                                StickerButton(
                                    text = "Save plan",
                                    onClick = { onSavePlan(planDate, planNote.trim()) },
                                    containerColor = Color(0xFFDDF5D6),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CareHealthBar(
    health: Double,
    modifier: Modifier = Modifier,
) {
    val fillColor = when {
        health < 50.0 -> HealthLow
        health < 70.0 -> HealthMid
        else -> HealthHigh
    }
    val careBand = BloomCare.careBand(health)

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Rhythm",
                style = MaterialTheme.typography.labelMedium,
                color = BlossomPalette.mutedText,
            )
            Text(
                text = careBand.label,
                style = MaterialTheme.typography.labelLarge,
                color = Ink,
            )
        }
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = CareCloudColor,
            border = BorderStroke(2.dp, Ink),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth((health / 100.0).toFloat().coerceIn(0f, 1f))
                        .height(14.dp),
                    shape = RoundedCornerShape(999.dp),
                    color = fillColor,
                ) {}
            }
        }
    }
}

@Composable
private fun CareContactActions(
    phoneNumber: String?,
    email: String?,
    address: String?,
    onOpenPhone: () -> Unit,
    onOpenEmail: () -> Unit,
    onOpenAddress: () -> Unit,
) {
    val actions = listOfNotNull(
        phoneNumber?.takeIf { it.isNotBlank() }?.let { Triple("Phone", it, onOpenPhone) },
        email?.takeIf { it.isNotBlank() }?.let { Triple("Email", it, onOpenEmail) },
        address?.takeIf { it.isNotBlank() }?.let { Triple("Address", it, onOpenAddress) },
    )
    if (actions.isEmpty()) return

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        actions.forEach { (label, value, action) ->
            StickerListItem(
                label = label,
                value = value,
                onClick = action,
            )
        }
    }
}

private fun careWaterCopy(mode: RelationshipMode): String = when (mode) {
    RelationshipMode.NEARBY -> "Chats help, but seeing each other drives this bloom most."
    RelationshipMode.LONG_DISTANCE -> "Calls and chats count as real care here."
    RelationshipMode.ONLINE -> "Online contact is full care for this bloom."
    RelationshipMode.MIXED -> "Online check-ins help keep this bloom on rhythm."
}

private fun careFertilizeCopy(mode: RelationshipMode): String = when (mode) {
    RelationshipMode.NEARBY -> "In-person time is main reset for this bloom."
    RelationshipMode.LONG_DISTANCE -> "Seeing each other is bonus care, not baseline."
    RelationshipMode.ONLINE -> "Meeting up is optional bonus for online blooms."
    RelationshipMode.MIXED -> "Meeting up gives extra lift, but not only path."
}

private fun careRelativeDateLabel(value: String?, empty: String): String {
    if (value == null) return empty
    val today = LocalDate.now()
    val date = BloomCare.parseLocalDateKey(value) ?: return value
    val diff = BloomCare.diffCalendarDays(value, today)
    return when {
        value == BloomCare.localDateKey(today) -> "today"
        diff == 1L -> "yesterday"
        diff <= 14L -> "$diff days ago"
        date.year == today.year -> "${date.month.name.lowercase().replaceFirstChar { it.titlecase() }} ${date.dayOfMonth}"
        else -> value
    }
}

private val CareCloudColor = Color(0xFFFFFCF4)
