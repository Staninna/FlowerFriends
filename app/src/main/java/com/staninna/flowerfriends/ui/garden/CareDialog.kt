package com.staninna.flowerfriends.ui.garden

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.staninna.flowerfriends.domain.BloomCare
import com.staninna.flowerfriends.domain.model.Bloom
import com.staninna.flowerfriends.domain.model.Interaction
import com.staninna.flowerfriends.domain.model.InteractionType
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
import com.staninna.flowerfriends.ui.theme.StickerSectionTitle
import com.staninna.flowerfriends.ui.theme.StickerSurface
import com.staninna.flowerfriends.ui.theme.StickerTextField
import java.time.LocalDate
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

@Composable
internal fun CareDialog(
    bloom: Bloom,
    recentInteractions: List<Interaction>,
    compact: Boolean,
    todayKey: String,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onLogCheckIn: (String) -> Unit,
    onLogInteraction: (InteractionType, String) -> Unit,
    onSavePlan: (String, String) -> Unit,
    onClearPlan: () -> Unit,
    onCompleteHangout: (String) -> Unit,
    onOpenMeetConfirmation: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    var tab by rememberSaveable(bloom.id) { mutableStateOf("water") }
    var planDate by rememberSaveable(bloom.id, bloom.plannedDate) { mutableStateOf(bloom.plannedDate ?: todayKey) }
    var planNote by rememberSaveable(bloom.id, bloom.planNote) { mutableStateOf(bloom.planNote) }
    var selectedInteractionType by rememberSaveable(bloom.id) { mutableStateOf(InteractionType.TEXTED) }
    var interactionNote by rememberSaveable(bloom.id) { mutableStateOf("") }
    var hangoutNote by rememberSaveable(bloom.id) { mutableStateOf("") }
    var contactsRequestCount by rememberSaveable(bloom.id) { mutableIntStateOf(0) }
    val linkedContactState = rememberLinkedContactAccessState(
        lookupKey = bloom.contactLookupKey,
        contactsRequestCount = contactsRequestCount,
    )
    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (!granted) {
            contactsRequestCount += 1
        }
    }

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
                            title = bloom.name,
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

                    if (bloom.profileNote.isNotBlank()) {
                        StickerSurface(
                            containerColor = CareCloudColor,
                            shadowColor = BlossomPalette.shadow.copy(alpha = 0.06f),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Friend note",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = BlossomPalette.mutedText,
                                )
                                Text(
                                    text = bloom.profileNote,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Ink,
                                )
                            }
                        }
                    }

                    if (!bloom.contactLookupKey.isNullOrBlank()) {
                        if (linkedContactState.contactsGranted && linkedContactState.linkedContact != null) {
                            Text(
                                text = "Linked contact: ${linkedContactState.linkedContact.displayName ?: "Saved contact"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BlossomPalette.mutedText,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                StickerButton(
                                    text = "Text",
                                    onClick = {
                                        openExternal(
                                            context,
                                            Intent(
                                                Intent.ACTION_SENDTO,
                                                Uri.parse("smsto:${Uri.encode(linkedContactState.linkedContact.phoneNumber.orEmpty())}"),
                                            ),
                                        )
                                    },
                                    modifier = Modifier.width(104.dp),
                                    enabled = !linkedContactState.linkedContact.phoneNumber.isNullOrBlank(),
                                    containerColor = Color(0xFFD7ECFF),
                                )
                                StickerButton(
                                    text = "Call",
                                    onClick = {
                                        openExternal(
                                            context,
                                            Intent(
                                                Intent.ACTION_DIAL,
                                                Uri.parse("tel:${Uri.encode(linkedContactState.linkedContact.phoneNumber.orEmpty())}"),
                                            ),
                                        )
                                    },
                                    modifier = Modifier.width(104.dp),
                                    enabled = !linkedContactState.linkedContact.phoneNumber.isNullOrBlank(),
                                    containerColor = Color(0xFFE8DFFF),
                                )
                                StickerButton(
                                    text = "Open",
                                    onClick = {
                                        linkedContactState.linkedContact.contactUri?.let { uri ->
                                            openExternal(context, Intent(Intent.ACTION_VIEW, uri))
                                        }
                                    },
                                    modifier = Modifier.width(104.dp),
                                    enabled = linkedContactState.linkedContact.contactUri != null,
                                    containerColor = Color(0xFFDDF5D6),
                                )
                            }
                        } else if (linkedContactState.contactsGranted) {
                            Text(
                                text = "Contact linked, but details unavailable. Contact may have changed or been removed.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BlossomPalette.mutedText,
                            )
                        } else {
                            Text(
                                text = if (linkedContactState.shouldSendToSettings) {
                                    "Contact linked. Android blocked contacts access. Open settings to restore linked-contact actions."
                                } else {
                                    "Contact linked. Allow contacts access to show contact actions."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = BlossomPalette.mutedText,
                            )
                            StickerButton(
                                text = if (linkedContactState.shouldSendToSettings) "Open settings" else "Allow contacts",
                                onClick = {
                                    if (linkedContactState.shouldSendToSettings) {
                                        openAppSettings(context)
                                    } else {
                                        contactsPermissionLauncher.launch(Manifest.permission.READ_CONTACTS)
                                    }
                                },
                                modifier = Modifier.width(170.dp),
                                containerColor = Color(0xFFFFE7A3),
                            )
                        }
                    }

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
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                waterInteractionTypes.forEach { type ->
                                    StickerChip(
                                        text = type.label,
                                        selected = selectedInteractionType == type,
                                        onClick = { selectedInteractionType = type },
                                        selectedColor = Color(0xFFD7ECFF),
                                    )
                                }
                            }
                            StickerTextField(
                                value = interactionNote,
                                onValueChange = { interactionNote = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = "Note",
                                placeholder = {
                                    Text("Tiny context, optional")
                                },
                                minLines = 2,
                            )
                            StickerButton(
                                text = "Log ${selectedInteractionType.label.lowercase()}",
                                onClick = {
                                    val note = interactionNote.trim()
                                    if (selectedInteractionType == InteractionType.TEXTED) {
                                        onLogCheckIn(note)
                                    } else {
                                        onLogInteraction(selectedInteractionType, note)
                                    }
                                    interactionNote = ""
                                },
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
                                StickerTextField(
                                    value = hangoutNote,
                                    onValueChange = { hangoutNote = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = "What happened",
                                    placeholder = {
                                        Text("Coffee after work, long walk, quick catch-up")
                                    },
                                    minLines = 2,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StickerButton(
                                        text = "We met",
                                        onClick = {
                                            onCompleteHangout(hangoutNote.trim())
                                            hangoutNote = ""
                                        },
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

                            if (onOpenMeetConfirmation != null) {
                                HorizontalDivider(color = BlossomPalette.subtleStroke, thickness = 2.dp)
                                StickerButton(
                                    text = "Verify meet \uD83D\uDD10",
                                    onClick = onOpenMeetConfirmation,
                                    containerColor = Color(0xFFE8E0F5),
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = BlossomPalette.subtleStroke, thickness = 2.dp)
                    RecentCareSection(recentInteractions = recentInteractions)
                }
            }
        }
    }
}

@Composable
private fun RecentCareSection(
    recentInteractions: List<Interaction>,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StickerSectionTitle(
            eyebrow = "Timeline",
            title = "Recent care",
            body = "Last five logged actions.",
        )
        if (recentInteractions.isEmpty()) {
            Text(
                text = "No care logged yet.",
                style = MaterialTheme.typography.bodyMedium,
                color = BlossomPalette.mutedText,
            )
        } else {
            recentInteractions.forEach { interaction ->
                StickerSurface(
                    borderColor = BlossomPalette.subtleStroke,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = interaction.type.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = Ink,
                            )
                            Text(
                                text = interactionRelativeLabel(interaction.happenedAt),
                                style = MaterialTheme.typography.bodySmall,
                                color = BlossomPalette.mutedText,
                            )
                        }
                        if (interaction.note.isNotBlank()) {
                            Text(
                                text = interaction.note,
                                style = MaterialTheme.typography.bodyMedium,
                                color = BlossomPalette.mutedText,
                            )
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

private fun interactionRelativeLabel(timestamp: Long): String {
    val date = java.time.Instant.ofEpochMilli(timestamp).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
    return careRelativeDateLabel(BloomCare.localDateKey(date), BloomCare.localDateKey(date))
}

private val waterInteractionTypes = listOf(
    InteractionType.TEXTED,
    InteractionType.CALLED,
    InteractionType.SENT_MEME,
    InteractionType.CUSTOM,
)

private val InteractionType.label: String
    get() = when (this) {
        InteractionType.TEXTED -> "Texted"
        InteractionType.CALLED -> "Called"
        InteractionType.HUNG_OUT -> "Hung out"
        InteractionType.SENT_MEME -> "Sent meme"
        InteractionType.CUSTOM -> "Custom"
        InteractionType.VERIFIED_IN_PERSON -> "Verified meet"
    }

private val CareCloudColor = Color(0xFFFFFCF4)

private fun openExternal(
    context: android.content.Context,
    intent: Intent,
) {
    val safeIntent = Intent(intent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    if (safeIntent.data?.scheme == "content") {
        safeIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    try {
        context.startActivity(safeIntent)
    } catch (_: ActivityNotFoundException) {
    } catch (_: SecurityException) {
    }
}
