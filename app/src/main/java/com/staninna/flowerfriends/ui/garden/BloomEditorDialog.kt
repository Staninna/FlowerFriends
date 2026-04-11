package com.staninna.flowerfriends.ui.garden

import android.app.DatePickerDialog
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.staninna.flowerfriends.domain.BloomCare
import com.staninna.flowerfriends.domain.IntervalParts
import com.staninna.flowerfriends.domain.model.Bloom
import com.staninna.flowerfriends.domain.model.BloomDraft
import com.staninna.flowerfriends.domain.model.FlowerType
import com.staninna.flowerfriends.domain.model.RelationshipMode
import com.staninna.flowerfriends.ui.FlowerCatalog
import com.staninna.flowerfriends.ui.theme.BlossomPalette
import com.staninna.flowerfriends.ui.theme.Cream
import com.staninna.flowerfriends.ui.theme.Ink
import com.staninna.flowerfriends.ui.theme.LemonPop
import com.staninna.flowerfriends.ui.theme.PlumJam
import com.staninna.flowerfriends.ui.theme.StickerButton
import com.staninna.flowerfriends.ui.theme.StickerChip
import com.staninna.flowerfriends.ui.theme.StickerSectionTitle
import com.staninna.flowerfriends.ui.theme.StickerSurface
import com.staninna.flowerfriends.ui.theme.StickerTextField

private val EditorCloudColor = Color(0xFFFFFCF4)

@Composable
internal fun AddEditBloomDialog(
    title: String,
    compact: Boolean,
    initialBloom: Bloom?,
    onDismiss: () -> Unit,
    onSave: (BloomDraft) -> Unit,
    onDelete: (() -> Unit)?,
) {
    val context = LocalContext.current
    val activity = context.findActivity()
    var name by rememberSaveable(initialBloom?.id) { mutableStateOf(initialBloom?.name ?: "") }
    var flowerType by rememberSaveable(initialBloom?.id) { mutableStateOf(initialBloom?.flowerType ?: FlowerType.BLUE) }
    var contactLookupKey by rememberSaveable(initialBloom?.id) { mutableStateOf(initialBloom?.contactLookupKey) }
    var relationshipMode by rememberSaveable(initialBloom?.id) { mutableStateOf(initialBloom?.relationshipMode ?: RelationshipMode.MIXED) }
    var profileNote by rememberSaveable(initialBloom?.id) { mutableStateOf(initialBloom?.profileNote ?: "") }
    var contactsRequestCount by rememberSaveable { mutableIntStateOf(0) }
    var intervalParts by remember(initialBloom?.id) {
        mutableStateOf(
            initialBloom?.let { BloomCare.seeEveryDaysToYmw(it.seeEveryDays) } ?: IntervalParts(0, 0, 1, 0),
        )
    }
    var showCustomCadence by rememberSaveable(initialBloom?.id) {
        mutableStateOf(
            initialBloom?.seeEveryDays?.let { it !in presetCadences.map(PresetCadence::days) } ?: false,
        )
    }
    val contactsGranted = hasReadContactsPermission(context)
    val shouldSendToSettings = contactLookupKey != null &&
        !contactsGranted &&
        contactsRequestCount > 0 &&
        activity?.shouldShowRequestPermissionRationale(Manifest.permission.READ_CONTACTS) == false
    val linkedContact = remember(initialBloom?.id, contactLookupKey, contactsGranted) {
        if (!contactsGranted) {
            null
        } else {
            contactLookupKey?.let { lookupKey -> loadLinkedContactSummary(context, lookupKey) }
        }
    }
    val totalDays = remember(intervalParts) { BloomCare.intervalTotalDays(intervalParts).coerceAtLeast(1) }
    val contactsPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (!granted) {
            contactsRequestCount += 1
        }
    }
    val contactPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickContact(),
    ) { uri ->
        val picked = uri?.let { loadPickedContact(context, it) } ?: return@rememberLauncherForActivityResult
        if (name.isBlank()) name = picked.displayName.orEmpty()
        contactLookupKey = picked.lookupKey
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
                    .widthIn(max = if (compact) 392.dp else 560.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(if (compact) 0.82f else 0.64f)
                    .clickable(enabled = false, onClick = {})
                    .navigationBarsPadding()
                    .padding(horizontal = if (compact) 12.dp else 24.dp, vertical = if (compact) 0.dp else 24.dp),
                shape = RoundedCornerShape(
                    topStart = 34.dp,
                    topEnd = 34.dp,
                    bottomStart = if (compact) 0.dp else 34.dp,
                    bottomEnd = if (compact) 0.dp else 34.dp,
                ),
                containerColor = Cream,
                shadowColor = PlumJam.copy(alpha = 0.2f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = if (compact) 740.dp else 780.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = if (compact) 14.dp else 18.dp, vertical = if (compact) 16.dp else 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    StickerSectionTitle(
                        eyebrow = "Editor",
                        title = title,
                        body = "Same flow, less noise.",
                    )

                    StickerTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = "Name",
                        singleLine = true,
                        placeholder = { Text("Name") },
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        StickerButton(
                            text = if (contactLookupKey == null) "Link contact" else "Relink contact",
                            onClick = { contactPicker.launch(null) },
                            containerColor = Color(0xFFD7ECFF),
                        )
                        if (contactLookupKey != null) {
                            AnimatedContent(Pair(contactsGranted, linkedContact != null)) { (granted, resolved) ->
                                if (granted && resolved) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = linkedContact?.displayName?.let { "Linked to $it" } ?: "Contact linked",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = BlossomPalette.mutedText,
                                        )
                                        if (!linkedContact?.phoneNumber.isNullOrBlank()) {
                                            Text(
                                                text = linkedContact?.phoneNumber.orEmpty(),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = BlossomPalette.mutedText,
                                            )
                                        }
                                    }
                                } else if (granted) {
                                    Text(
                                        text = "Contact linked, but details unavailable. Contact may have changed or been removed.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = BlossomPalette.mutedText,
                                    )
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = if (shouldSendToSettings) {
                                                "Contact linked. Android blocked contacts access. Open settings to allow details."
                                            } else {
                                                "Contact linked. Allow contacts access to show who it is."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = BlossomPalette.mutedText,
                                        )
                                        StickerButton(
                                            text = if (shouldSendToSettings) "Open settings" else "Allow contacts",
                                            onClick = {
                                                if (shouldSendToSettings) {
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
                            }
                            StickerChip(
                                text = "Unlink contact",
                                selected = false,
                                onClick = { contactLookupKey = null },
                                selectedColor = Color(0xFFF5E0E7),
                            )
                        }
                    }

                    Text(
                        text = "Flower type",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                    )

                    if (compact) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FlowerCatalog.forEach { flower ->
                                FlowerPickerCard(
                                    label = flower.label,
                                    imageRes = flower.healthyRes,
                                    selected = flowerType == flower.type,
                                    compact = true,
                                    onClick = { flowerType = flower.type },
                                )
                            }
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FlowerCatalog.forEach { flower ->
                                FlowerPickerCard(
                                    label = flower.label,
                                    imageRes = flower.healthyRes,
                                    selected = flowerType == flower.type,
                                    compact = false,
                                    onClick = { flowerType = flower.type },
                                )
                            }
                        }
                    }

                    Text(
                        text = "Relationship mode",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        RelationshipMode.entries.forEach { option ->
                            StickerChip(
                                text = option.label,
                                selected = relationshipMode == option,
                                onClick = { relationshipMode = option },
                                selectedColor = Color(0xFFD7ECFF),
                            )
                        }
                    }

                    Text(
                        text = relationshipMode.helper,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BlossomPalette.mutedText,
                    )

                    StickerTextField(
                        value = profileNote,
                        onValueChange = { profileNote = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = "Friend note",
                        placeholder = {
                            Text("Birthdays, context, gift ideas, boundaries, what matters")
                        },
                        minLines = 4,
                    )

                    Text(
                        text = "Care rhythm",
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        presetCadences.forEach { preset ->
                            StickerChip(
                                text = preset.label,
                                selected = !showCustomCadence && totalDays == preset.days,
                                onClick = {
                                    intervalParts = preset.parts
                                    showCustomCadence = false
                                },
                                selectedColor = Color(0xFFFFE7A3),
                            )
                        }
                        StickerChip(
                            text = "Custom",
                            selected = showCustomCadence,
                            onClick = { showCustomCadence = !showCustomCadence },
                            selectedColor = Color(0xFFE8DFFF),
                        )
                    }

                    AnimatedVisibility(showCustomCadence) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            StepperField(
                                label = "Days",
                                value = intervalParts.everyDays,
                                onDecrease = {
                                    intervalParts = intervalParts.copy(everyDays = (intervalParts.everyDays - 1).coerceAtLeast(0))
                                },
                                onIncrease = {
                                    intervalParts = intervalParts.copy(everyDays = (intervalParts.everyDays + 1).coerceAtMost(7))
                                },
                                modifier = if (compact) Modifier.fillMaxWidth() else Modifier.width(160.dp),
                            )
                            StepperField(
                                label = "Weeks",
                                value = intervalParts.everyWeeks,
                                onDecrease = {
                                    intervalParts = intervalParts.copy(everyWeeks = (intervalParts.everyWeeks - 1).coerceAtLeast(0))
                                },
                                onIncrease = {
                                    intervalParts = intervalParts.copy(everyWeeks = (intervalParts.everyWeeks + 1).coerceAtMost(52))
                                },
                                modifier = if (compact) Modifier.fillMaxWidth() else Modifier.width(160.dp),
                            )
                            StepperField(
                                label = "Months",
                                value = intervalParts.everyMonths,
                                onDecrease = {
                                    intervalParts = intervalParts.copy(everyMonths = (intervalParts.everyMonths - 1).coerceAtLeast(0))
                                },
                                onIncrease = {
                                    intervalParts = intervalParts.copy(everyMonths = (intervalParts.everyMonths + 1).coerceAtMost(12))
                                },
                                modifier = if (compact) Modifier.fillMaxWidth() else Modifier.width(160.dp),
                            )
                            StepperField(
                                label = "Years",
                                value = intervalParts.everyYears,
                                onDecrease = {
                                    intervalParts = intervalParts.copy(everyYears = (intervalParts.everyYears - 1).coerceAtLeast(0))
                                },
                                onIncrease = {
                                    intervalParts = intervalParts.copy(everyYears = (intervalParts.everyYears + 1).coerceAtMost(20))
                                },
                                modifier = if (compact) Modifier.fillMaxWidth() else Modifier.width(160.dp),
                            )
                        }
                    }

                    Text(
                        text = editorCadenceSummary(totalDays),
                        style = MaterialTheme.typography.bodyMedium,
                        color = BlossomPalette.mutedText,
                    )

                    HorizontalDivider(color = BlossomPalette.subtleStroke, thickness = 2.dp)

                    StickerButton(
                        text = if (initialBloom == null) "Plant bloom" else "Save bloom",
                        onClick = {
                            onSave(
                                BloomDraft(
                                    name = name.trim(),
                                    flowerType = flowerType,
                                    seeEveryDays = totalDays,
                                    contactLookupKey = contactLookupKey,
                                    relationshipMode = relationshipMode,
                                    profileNote = profileNote.trim(),
                                ),
                            )
                        },
                        enabled = name.isNotBlank(),
                        containerColor = Color(0xFFFFD3A8),
                    )

                    if (onDelete != null) {
                        StickerButton(
                            text = "Delete bloom",
                            onClick = onDelete,
                            containerColor = Color(0xFFF7D7D7),
                            contentColor = Ink,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun DatePickerField(
    value: String,
    onDateSelected: (String) -> Unit,
    label: String = "Visit date",
) {
    val context = LocalContext.current
    val initialDate = BloomCare.parseLocalDateKey(value) ?: java.time.LocalDate.now()

    StickerTextField(
        value = value,
        onValueChange = {},
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        onDateSelected(BloomCare.localDateKey(java.time.LocalDate.of(year, month + 1, dayOfMonth)))
                    },
                    initialDate.year,
                    initialDate.monthValue - 1,
                    initialDate.dayOfMonth,
                ).show()
            },
        readOnly = true,
        singleLine = true,
        label = label,
    )
}

@Composable
private fun FlowerPickerCard(
    label: String,
    imageRes: Int,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
) {
    StickerSurface(
        modifier = Modifier.clickable(onClick = onClick),
        containerColor = if (selected) Color(0xFFFFF5D9) else EditorCloudColor,
        shadowColor = if (selected) LemonPop.copy(alpha = 0.08f) else BlossomPalette.shadow.copy(alpha = 0.08f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            androidx.compose.foundation.Image(
                painter = painterResource(imageRes),
                contentDescription = label,
                modifier = Modifier.size(if (compact) 62.dp else 94.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = Ink,
            )
        }
    }
}

@Composable
private fun StepperField(
    label: String,
    value: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StickerSurface(
        modifier = modifier,
        containerColor = EditorCloudColor,
        shadowColor = PlumJam.copy(alpha = 0.06f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = BlossomPalette.mutedText,
                )
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    color = Ink,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MiniStepperButton(label = "-", onClick = onDecrease)
                MiniStepperButton(label = "+", onClick = onIncrease)
            }
        }
    }
}

@Composable
private fun MiniStepperButton(
    label: String,
    onClick: () -> Unit,
) {
    StickerButton(
        text = label,
        onClick = onClick,
        modifier = Modifier.width(54.dp),
        containerColor = Color(0xFFFFE7A3),
    )
}

private data class PresetCadence(
    val label: String,
    val days: Int,
    val parts: IntervalParts,
)

private val presetCadences = listOf(
    PresetCadence("Few days", 3, IntervalParts(0, 0, 0, 3)),
    PresetCadence("Weekly", 7, IntervalParts(0, 0, 1, 0)),
    PresetCadence("10 days", 10, IntervalParts(0, 0, 1, 3)),
    PresetCadence("2 weeks", 14, IntervalParts(0, 0, 2, 0)),
    PresetCadence("3 weeks", 21, IntervalParts(0, 0, 3, 0)),
    PresetCadence("Monthly", 30, IntervalParts(0, 1, 0, 0)),
    PresetCadence("2 months", 60, IntervalParts(0, 2, 0, 0)),
)

private fun editorCadenceSummary(totalDays: Int): String = when (totalDays) {
    3 -> "Every few days"
    7 -> "Every week"
    14 -> "Every 2 weeks"
    30 -> "Every month"
    else -> "About every $totalDays days"
}
