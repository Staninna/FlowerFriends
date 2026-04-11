package com.staninna.flowerfriends.ui.garden

import android.app.DatePickerDialog
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.staninna.flowerfriends.calllog.RecentCallSuggestion
import com.staninna.flowerfriends.R
import com.staninna.flowerfriends.domain.BloomCare
import com.staninna.flowerfriends.domain.IntervalParts
import com.staninna.flowerfriends.domain.model.Bloom
import com.staninna.flowerfriends.domain.model.FlowerType
import com.staninna.flowerfriends.domain.model.PreferredContactMethod
import com.staninna.flowerfriends.domain.model.RelationshipMode
import com.staninna.flowerfriends.ui.FlowerCatalog
import com.staninna.flowerfriends.ui.flowerImageForHealth
import com.staninna.flowerfriends.ui.theme.BlossomPalette
import com.staninna.flowerfriends.ui.theme.Bubblegum
import com.staninna.flowerfriends.ui.theme.Cream
import com.staninna.flowerfriends.ui.theme.Danger
import com.staninna.flowerfriends.ui.theme.FlowerFriendsTheme
import com.staninna.flowerfriends.ui.theme.HealthHigh
import com.staninna.flowerfriends.ui.theme.HealthLow
import com.staninna.flowerfriends.ui.theme.HealthMid
import com.staninna.flowerfriends.ui.theme.Ink
import com.staninna.flowerfriends.ui.theme.LemonPop
import com.staninna.flowerfriends.ui.theme.MintLeaf
import com.staninna.flowerfriends.ui.theme.PlumJam
import com.staninna.flowerfriends.ui.theme.StickerBadge
import com.staninna.flowerfriends.ui.theme.StickerButton
import com.staninna.flowerfriends.ui.theme.StickerChip
import com.staninna.flowerfriends.ui.theme.StickerListItem
import com.staninna.flowerfriends.ui.theme.StickerSectionTitle
import com.staninna.flowerfriends.ui.theme.StickerSurface
import com.staninna.flowerfriends.ui.theme.StickerTextField
import com.staninna.flowerfriends.ui.theme.Tangerine
import com.staninna.flowerfriends.ui.theme.WaterBlue
import java.time.LocalDate

@Composable
fun GardenScreen(
    blooms: List<Bloom>,
    recentCallSuggestion: RecentCallSuggestion?,
    remindersEnabled: Boolean,
    callLogEnabled: Boolean,
    reminderHour: Int,
    notificationPermissionNeeded: Boolean,
    callLogPermissionNeeded: Boolean,
    onToggleReminders: () -> Unit,
    onToggleCallLog: () -> Unit,
    onSetReminderHour: (Int) -> Unit,
    onSendTestNotification: () -> Unit,
    onConfirmRecentCall: () -> Unit,
    onDismissRecentCall: () -> Unit,
    onWaterThisWeek: (Long) -> Unit,
    onAddBloom: (String, String?, FlowerType, Int, String?, String?, String?, String?, PreferredContactMethod?, RelationshipMode) -> Unit,
    onUpdateBloom: (Long, String, String?, FlowerType, Int, String?, String?, String?, String?, PreferredContactMethod?, RelationshipMode) -> Unit,
    onDeleteBloom: (Long) -> Unit,
    onSavePlan: (Long, String, String) -> Unit,
    onClearPlan: (Long) -> Unit,
    onCompleteFertilize: (Long) -> Unit,
    todayKey: String,
    waterPoints: Int,
) {
    var selectedBloomId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editingBloomId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showSettingsDialog by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxWidth < 430.dp
        val selectedBloom = blooms.firstOrNull { it.id == selectedBloomId }
        val editingBloom = blooms.firstOrNull { it.id == editingBloomId }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(BlossomPalette.backgroundGradient)),
        ) {
            Image(
                painter = painterResource(R.drawable.blooms_bg),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                contentScale = ContentScale.FillWidth,
                alpha = if (compact) 0.18f else 0.28f,
            )

            LazyVerticalGrid(
                columns = if (compact) GridCells.Fixed(2) else GridCells.Adaptive(minSize = 154.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                contentPadding = PaddingValues(
                    start = if (compact) 14.dp else 20.dp,
                    end = if (compact) 14.dp else 20.dp,
                    top = 18.dp,
                    bottom = 34.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(if (compact) 12.dp else 18.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 14.dp else 20.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    GardenHeader(
                        compact = compact,
                        blooms = blooms,
                        recentCallSuggestion = recentCallSuggestion,
                        remindersEnabled = remindersEnabled,
                        callLogEnabled = callLogEnabled,
                        reminderHour = reminderHour,
                        notificationPermissionNeeded = notificationPermissionNeeded,
                        callLogPermissionNeeded = callLogPermissionNeeded,
                        onToggleReminders = onToggleReminders,
                        onToggleCallLog = onToggleCallLog,
                        onSetReminderHour = onSetReminderHour,
                        onSendTestNotification = onSendTestNotification,
                        onConfirmRecentCall = onConfirmRecentCall,
                        onDismissRecentCall = onDismissRecentCall,
                        onOpenSettings = { showSettingsDialog = true },
                    )
                }

                items(items = blooms, key = { it.id }) { bloom ->
                    FlowerTile(
                        bloom = bloom,
                        compact = compact,
                        onOpen = { selectedBloomId = bloom.id },
                    )
                }

                item {
                    AddBloomTile(
                        compact = compact,
                        onClick = { showAddDialog = true },
                    )
                }
            }
        }

        if (selectedBloom != null) {
            CareDialog(
                bloom = selectedBloom,
                compact = compact,
                todayKey = todayKey,
                waterPoints = waterPoints,
                onDismiss = { selectedBloomId = null },
                onEdit = {
                    selectedBloomId = null
                    editingBloomId = selectedBloom.id
                },
                onWaterThisWeek = { onWaterThisWeek(selectedBloom.id) },
                onSavePlan = { date, note -> onSavePlan(selectedBloom.id, date, note) },
                onClearPlan = { onClearPlan(selectedBloom.id) },
                onCompleteFertilize = { onCompleteFertilize(selectedBloom.id) },
            )
        }

        if (showAddDialog) {
            AddEditBloomDialog(
                title = "Add bloom buddy",
                compact = compact,
                initialBloom = null,
                onDismiss = { showAddDialog = false },
                onSave = { name, nickname, type, seeEveryDays, phoneNumber, email, address, birthday, preferredContactMethod, relationshipMode ->
                    onAddBloom(name, nickname, type, seeEveryDays, phoneNumber, email, address, birthday, preferredContactMethod, relationshipMode)
                    showAddDialog = false
                },
                onDelete = null,
            )
        }

        if (editingBloom != null) {
            AddEditBloomDialog(
                title = "Tune bloom buddy",
                compact = compact,
                initialBloom = editingBloom,
                onDismiss = { editingBloomId = null },
                onSave = { name, nickname, type, seeEveryDays, phoneNumber, email, address, birthday, preferredContactMethod, relationshipMode ->
                    onUpdateBloom(editingBloom.id, name, nickname, type, seeEveryDays, phoneNumber, email, address, birthday, preferredContactMethod, relationshipMode)
                    editingBloomId = null
                },
                onDelete = {
                    onDeleteBloom(editingBloom.id)
                    editingBloomId = null
                },
            )
        }

        if (showSettingsDialog) {
            SettingsDialog(
                compact = compact,
                remindersEnabled = remindersEnabled,
                callLogEnabled = callLogEnabled,
                reminderHour = reminderHour,
                notificationPermissionNeeded = notificationPermissionNeeded,
                callLogPermissionNeeded = callLogPermissionNeeded,
                onDismiss = { showSettingsDialog = false },
                onToggleReminders = onToggleReminders,
                onToggleCallLog = onToggleCallLog,
                onSetReminderHour = onSetReminderHour,
                onSendTestNotification = onSendTestNotification,
            )
        }
    }
}

@Composable
private fun GardenHeader(
    compact: Boolean,
    blooms: List<Bloom>,
    recentCallSuggestion: RecentCallSuggestion?,
    remindersEnabled: Boolean,
    callLogEnabled: Boolean,
    reminderHour: Int,
    notificationPermissionNeeded: Boolean,
    callLogPermissionNeeded: Boolean,
    onToggleReminders: () -> Unit,
    onToggleCallLog: () -> Unit,
    onSetReminderHour: (Int) -> Unit,
    onSendTestNotification: () -> Unit,
    onConfirmRecentCall: () -> Unit,
    onDismissRecentCall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val needsCareCount = blooms.count { BloomCare.careBand(it.health) == BloomCare.CareBand.NEEDS_CARE }

    Column(
        modifier = Modifier.padding(bottom = if (compact) 4.dp else 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        StickerSurface(
            containerColor = Cream,
            shadowColor = BlossomPalette.shadow,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    StickerSectionTitle(
                        eyebrow = "Garden",
                        title = "Bloom crew",
                        body = "Keep in touch without losing track.",
                        modifier = Modifier.weight(1f),
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${blooms.size} blooms",
                            style = MaterialTheme.typography.labelLarge,
                            color = BlossomPalette.mutedText,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        StickerButton(
                            text = "⚙",
                            onClick = onOpenSettings,
                            modifier = Modifier.width(60.dp),
                            containerColor = Color(0xFFF1E8EC),
                        )
                    }
                }
                Text(
                    text = if (needsCareCount == 0) {
                        "Garden on rhythm."
                    } else {
                        "$needsCareCount bloom${if (needsCareCount == 1) "" else "s"} need care."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = BlossomPalette.mutedText,
                )

                TodayStrip(
                    overdueCount = blooms.count { isOverdue(it) },
                    plannedSoonCount = blooms.count { isPlannedSoon(it) },
                    birthdayCount = blooms.count { isBirthdaySoon(it) },
                )

                if (recentCallSuggestion != null) {
                    HorizontalDivider(color = BlossomPalette.subtleStroke, thickness = 2.dp)
                    UtilityCard(
                        title = "Recent call with ${recentCallSuggestion.bloomName}",
                        body = "Seen in call log ${recentCallSuggestion.relativeLabel}. Count it as a check-in?",
                        actionLabel = "Count it",
                        onAction = onConfirmRecentCall,
                        secondaryLabel = "Dismiss",
                        onSecondaryAction = onDismissRecentCall,
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsDialog(
    compact: Boolean,
    remindersEnabled: Boolean,
    callLogEnabled: Boolean,
    reminderHour: Int,
    notificationPermissionNeeded: Boolean,
    callLogPermissionNeeded: Boolean,
    onDismiss: () -> Unit,
    onToggleReminders: () -> Unit,
    onToggleCallLog: () -> Unit,
    onSetReminderHour: (Int) -> Unit,
    onSendTestNotification: () -> Unit,
) {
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
                shadowColor = BlossomPalette.shadow.copy(alpha = 0.12f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    StickerSectionTitle(
                        eyebrow = "Settings",
                        title = "Device features",
                        body = "Small controls for reminders and recent calls.",
                    )

                    SettingRow(
                        title = "Reminders",
                        body = when {
                            !remindersEnabled -> "Daily reminder worker stays quiet."
                            notificationPermissionNeeded -> "Enabled in app. Waiting on notification permission."
                            else -> "Daily reminder checks are ready."
                        },
                        actionLabel = if (remindersEnabled) "Turn off" else "Turn on",
                        onAction = onToggleReminders,
                        enabled = true,
                    )

                    if (remindersEnabled) {
                        HorizontalDivider(color = BlossomPalette.subtleStroke, thickness = 2.dp)
                        SettingChoiceRow(
                            title = "Reminder time",
                            selectedHour = reminderHour,
                            onSelectHour = onSetReminderHour,
                        )

                        TestNotificationRow(
                            onSendTestNotification = onSendTestNotification,
                        )
                    }

                    HorizontalDivider(color = BlossomPalette.subtleStroke, thickness = 2.dp)
                    SettingRow(
                        title = "Recent calls",
                        body = when {
                            !callLogEnabled -> "Call log stays unused."
                            callLogPermissionNeeded -> "Enabled in app. Waiting on call log permission."
                            else -> "Recent call suggestions are on."
                        },
                        actionLabel = if (callLogEnabled) "Turn off" else "Turn on",
                        onAction = onToggleCallLog,
                        enabled = true,
                    )

                    HorizontalDivider(color = BlossomPalette.subtleStroke, thickness = 2.dp)
                    StickerButton(
                        text = "Close",
                        onClick = onDismiss,
                        containerColor = Color(0xFFF1E8EC),
                    )
                }
            }
        }
    }
}

@Composable
private fun TestNotificationRow(
    onSendTestNotification: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
    ) {
        StickerButton(
            text = "Send now",
            onClick = onSendTestNotification,
            modifier = Modifier.width(132.dp),
            containerColor = Color(0xFFF1E8EC),
        )
    }
}

@Composable
private fun TodayStrip(
    overdueCount: Int,
    plannedSoonCount: Int,
    birthdayCount: Int,
) {
    val items = buildList {
        add("$overdueCount overdue")
        if (plannedSoonCount > 0) add("$plannedSoonCount soon")
        if (birthdayCount > 0) add("$birthdayCount birthdays")
    }
    Text(
        text = items.joinToString(" • "),
        style = MaterialTheme.typography.labelLarge,
        color = BlossomPalette.mutedText,
    )
}

@Composable
private fun SettingRow(
    title: String,
    body: String,
    actionLabel: String,
    onAction: () -> Unit,
    enabled: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = BlossomPalette.mutedText,
        )
        StickerButton(
            text = actionLabel,
            onClick = onAction,
            enabled = enabled,
            containerColor = if (enabled) Color(0xFFFFE7A3) else Color(0xFFF4EEE6),
            contentColor = Ink,
        )
    }
}

@Composable
private fun SettingChoiceRow(
    title: String,
    selectedHour: Int,
    onSelectHour: (Int) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf(9 to "Morning", 14 to "Afternoon", 19 to "Evening").forEach { (hour, label) ->
                StickerChip(
                    text = label,
                    selected = selectedHour == hour,
                    onClick = { onSelectHour(hour) },
                    selectedColor = Color(0xFFFFE7A3),
                )
            }
        }
    }
}

@Composable
private fun UtilityCard(
    title: String,
    body: String,
    actionLabel: String,
    onAction: () -> Unit,
    secondaryLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = BlossomPalette.mutedText,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StickerButton(
                text = actionLabel,
                onClick = onAction,
                modifier = Modifier.weight(1f),
                containerColor = Color(0xFFFFE7A3),
            )
            if (secondaryLabel != null && onSecondaryAction != null) {
                StickerButton(
                    text = secondaryLabel,
                    onClick = onSecondaryAction,
                    modifier = Modifier.weight(1f),
                    containerColor = Color(0xFFF1E8EC),
                )
            }
        }
    }
}

@Composable
private fun FlowerTile(
    bloom: Bloom,
    compact: Boolean,
    onOpen: () -> Unit,
) {
    val tilt = when ((bloom.id % 3).toInt()) {
        0 -> -2f
        1 -> 2f
        else -> 0f
    }
    val healthColor = healthColor(bloom.health)
    val scale by animateFloatAsState(
        targetValue = if (bloom.health < 50.0) 0.96f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.62f),
        label = "tileScale",
    )

    StickerSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .scale(scale),
        containerColor = Cream,
        shadowColor = healthColor.copy(alpha = 0.12f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = relativeHealthLabel(bloom.health),
                    style = MaterialTheme.typography.labelLarge,
                    color = healthColor,
                )
                Text(
                    text = bloom.relationshipMode.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = BlossomPalette.mutedText,
                )
            }

            Box(contentAlignment = Alignment.BottomCenter) {
                Surface(
                    color = healthColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(24.dp),
                ) {
                    Spacer(
                        modifier = Modifier
                            .size(if (compact) 88.dp else 108.dp),
                    )
                }
                Image(
                    painter = painterResource(flowerImageForHealth(bloom.flowerType, bloom.health)),
                    contentDescription = bloom.name,
                    modifier = Modifier
                        .size(if (compact) 88.dp else 110.dp)
                        .rotate(tilt),
                    contentScale = ContentScale.Fit,
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = bloom.nickname?.takeIf { it.isNotBlank() } ?: bloom.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    textAlign = TextAlign.Center,
                )
                if (!bloom.nickname.isNullOrBlank()) {
                    Text(
                        text = bloom.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BlossomPalette.mutedText,
                    )
                }
            }

            HealthBar(
                health = bloom.health,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = cadenceSummary(totalDays = bloom.seeEveryDays),
                style = MaterialTheme.typography.labelMedium,
                color = BlossomPalette.mutedText,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun AddBloomTile(
    compact: Boolean,
    onClick: () -> Unit,
) {
    StickerSurface(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 190.dp else 210.dp)
            .clickable(onClick = onClick),
        containerColor = Cream,
        shadowColor = Bubblegum.copy(alpha = 0.08f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "new",
                    style = MaterialTheme.typography.labelLarge,
                    color = Bubblegum,
                )
                Text(
                    text = "tap to add",
                    style = MaterialTheme.typography.labelMedium,
                    color = BlossomPalette.mutedText,
                )
            }

            Box(contentAlignment = Alignment.Center) {
                Surface(
                    color = LemonPop.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(24.dp),
                ) {
                    Spacer(
                        modifier = Modifier.size(if (compact) 88.dp else 108.dp),
                    )
                }
                Text(
                    text = "✿",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Ink,
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Add bloom",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = "Create a new card.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BlossomPalette.mutedText,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "Start tracking someone new",
                style = MaterialTheme.typography.labelMedium,
                color = BlossomPalette.mutedText,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun HealthBar(
    health: Double,
    modifier: Modifier = Modifier,
) {
    val fillColor = healthColor(health)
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
            color = CloudColor,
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
private fun CareDialog(
    bloom: Bloom,
    compact: Boolean,
    todayKey: String,
    waterPoints: Int,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onWaterThisWeek: () -> Unit,
    onSavePlan: (String, String) -> Unit,
    onClearPlan: () -> Unit,
    onCompleteFertilize: () -> Unit,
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
                        .animateContentSize(),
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

                    HealthBar(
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

                    ContactActions(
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
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = waterCopy(bloom.relationshipMode),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Ink,
                            )
                            Text(
                                text = "Last logged chat: ${relativeDateLabel(bloom.lastChattedAt, "not yet")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BlossomPalette.mutedText,
                            )
                            StickerButton(
                                text = "Log check-in",
                                onClick = onWaterThisWeek,
                                containerColor = Color(0xFFD7ECFF),
                                contentColor = Ink,
                            )
                        }
                    } else {
                        val hasPlan = bloom.plannedDate != null
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = fertilizeCopy(bloom.relationshipMode),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Ink,
                            )
                            Text(
                                text = "Last seen: ${relativeDateLabel(bloom.lastInPersonAt, "not yet")}",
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
                                        onClick = onCompleteFertilize,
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
private fun DatePickerField(
    value: String,
    onDateSelected: (String) -> Unit,
    label: String = "Visit date",
) {
    val context = LocalContext.current
    val initialDate = BloomCare.parseLocalDateKey(value) ?: LocalDate.now()

    StickerTextField(
        value = value,
        onValueChange = {},
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        onDateSelected(BloomCare.localDateKey(LocalDate.of(year, month + 1, dayOfMonth)))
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
private fun AddEditBloomDialog(
    title: String,
    compact: Boolean,
    initialBloom: Bloom?,
    onDismiss: () -> Unit,
    onSave: (String, String?, FlowerType, Int, String?, String?, String?, String?, PreferredContactMethod?, RelationshipMode) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var name by rememberSaveable(initialBloom?.id) { mutableStateOf(initialBloom?.name ?: "") }
    var nickname by rememberSaveable(initialBloom?.id) { mutableStateOf(initialBloom?.nickname.orEmpty()) }
    var flowerType by rememberSaveable(initialBloom?.id) { mutableStateOf(initialBloom?.flowerType ?: FlowerType.BLUE) }
    var phoneNumber by rememberSaveable(initialBloom?.id) { mutableStateOf(initialBloom?.phoneNumber.orEmpty()) }
    var email by rememberSaveable(initialBloom?.id) { mutableStateOf(initialBloom?.email.orEmpty()) }
    var address by rememberSaveable(initialBloom?.id) { mutableStateOf(initialBloom?.address.orEmpty()) }
    var birthday by rememberSaveable(initialBloom?.id) { mutableStateOf(initialBloom?.birthday ?: BloomCare.todayKey()) }
    var preferredContactMethod by rememberSaveable(initialBloom?.id) { mutableStateOf(initialBloom?.preferredContactMethod) }
    var relationshipMode by rememberSaveable(initialBloom?.id) { mutableStateOf(initialBloom?.relationshipMode ?: RelationshipMode.MIXED) }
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
    var showOptionalDetails by rememberSaveable(initialBloom?.id) {
        mutableStateOf(
            listOf(initialBloom?.nickname, initialBloom?.phoneNumber, initialBloom?.email, initialBloom?.address, initialBloom?.birthday).any { !it.isNullOrBlank() } ||
                initialBloom?.preferredContactMethod != null,
        )
    }

    val totalDays = remember(intervalParts) { BloomCare.intervalTotalDays(intervalParts).coerceAtLeast(1) }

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

                    StickerChip(
                        text = if (showOptionalDetails) "Hide extra details" else "Add extra details",
                        selected = showOptionalDetails,
                        onClick = { showOptionalDetails = !showOptionalDetails },
                        selectedColor = Color(0xFFF5E0E7),
                    )

                    AnimatedVisibility(showOptionalDetails) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            StickerTextField(
                                value = nickname,
                                onValueChange = { nickname = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = "Nickname",
                                singleLine = true,
                            )
                            StickerTextField(
                                value = phoneNumber,
                                onValueChange = { phoneNumber = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = "Phone number",
                                singleLine = true,
                            )
                            StickerTextField(
                                value = email,
                                onValueChange = { email = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = "Email",
                                singleLine = true,
                            )
                            StickerTextField(
                                value = address,
                                onValueChange = { address = it },
                                modifier = Modifier.fillMaxWidth(),
                                label = "Address",
                                minLines = 2,
                            )
                            DatePickerField(
                                value = birthday,
                                onDateSelected = { birthday = it },
                                label = "Birthday",
                            )
                            Text(
                                text = "Preferred contact",
                                style = MaterialTheme.typography.titleSmall,
                                color = Ink,
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                preferredContactOptions.forEach { option ->
                                    StickerChip(
                                        text = option.label,
                                        selected = preferredContactMethod == option,
                                        onClick = {
                                            preferredContactMethod = if (preferredContactMethod == option) null else option
                                        },
                                        selectedColor = Color(0xFFD7ECFF),
                                    )
                                }
                            }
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
                        relationshipModeOptions.forEach { option ->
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
                                    intervalParts = intervalParts.copy(
                                        everyDays = (intervalParts.everyDays - 1).coerceAtLeast(0),
                                    )
                                },
                                onIncrease = {
                                    intervalParts = intervalParts.copy(
                                        everyDays = (intervalParts.everyDays + 1).coerceAtMost(7),
                                    )
                                },
                                modifier = if (compact) Modifier.fillMaxWidth() else Modifier.width(160.dp),
                            )
                            StepperField(
                                label = "Weeks",
                                value = intervalParts.everyWeeks,
                                onDecrease = {
                                    intervalParts = intervalParts.copy(
                                        everyWeeks = (intervalParts.everyWeeks - 1).coerceAtLeast(0),
                                    )
                                },
                                onIncrease = {
                                    intervalParts = intervalParts.copy(
                                        everyWeeks = (intervalParts.everyWeeks + 1).coerceAtMost(52),
                                    )
                                },
                                modifier = if (compact) Modifier.fillMaxWidth() else Modifier.width(160.dp),
                            )
                            StepperField(
                                label = "Months",
                                value = intervalParts.everyMonths,
                                onDecrease = {
                                    intervalParts = intervalParts.copy(
                                        everyMonths = (intervalParts.everyMonths - 1).coerceAtLeast(0),
                                    )
                                },
                                onIncrease = {
                                    intervalParts = intervalParts.copy(
                                        everyMonths = (intervalParts.everyMonths + 1).coerceAtMost(12),
                                    )
                                },
                                modifier = if (compact) Modifier.fillMaxWidth() else Modifier.width(160.dp),
                            )
                            StepperField(
                                label = "Years",
                                value = intervalParts.everyYears,
                                onDecrease = {
                                    intervalParts = intervalParts.copy(
                                        everyYears = (intervalParts.everyYears - 1).coerceAtLeast(0),
                                    )
                                },
                                onIncrease = {
                                    intervalParts = intervalParts.copy(
                                        everyYears = (intervalParts.everyYears + 1).coerceAtMost(20),
                                    )
                                },
                                modifier = if (compact) Modifier.fillMaxWidth() else Modifier.width(160.dp),
                            )
                        }
                    }

                    Text(
                        text = cadenceSummary(totalDays),
                        style = MaterialTheme.typography.bodyMedium,
                        color = BlossomPalette.mutedText,
                    )

                    HorizontalDivider(color = BlossomPalette.subtleStroke, thickness = 2.dp)

                    StickerButton(
                        text = if (initialBloom == null) "Plant bloom" else "Save bloom",
                        onClick = {
                            onSave(
                                name.trim(),
                                nickname.trim().ifBlank { null },
                                flowerType,
                                totalDays,
                                phoneNumber.trim().ifBlank { null },
                                email.trim().ifBlank { null },
                                address.trim().ifBlank { null },
                                birthday.takeIf { showOptionalDetails },
                                preferredContactMethod,
                                relationshipMode,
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
private fun FlowerPickerCard(
    label: String,
    imageRes: Int,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
) {
    StickerSurface(
        modifier = Modifier.clickable(onClick = onClick),
        containerColor = if (selected) Color(0xFFFFF5D9) else CloudColor,
        shadowColor = if (selected) LemonPop.copy(alpha = 0.08f) else BlossomPalette.shadow.copy(alpha = 0.08f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Image(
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
private fun ContactActions(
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
        containerColor = CloudColor,
        shadowColor = PlumJam.copy(alpha = 0.06f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = label.uppercase(),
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

private fun relativeDateLabel(value: String?, empty: String): String {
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

private val preferredContactOptions = PreferredContactMethod.entries
private val relationshipModeOptions = RelationshipMode.entries

private val CloudColor = Color(0xFFFFFCF4)

private fun cadenceSummary(totalDays: Int): String = when (totalDays) {
    3 -> "Every few days"
    7 -> "Every week"
    14 -> "Every 2 weeks"
    30 -> "Every month"
    else -> "About every $totalDays days"
}

private fun healthColor(health: Double): Color = when {
    health < 50.0 -> HealthLow
    health < 70.0 -> HealthMid
    else -> HealthHigh
}

private fun relativeHealthLabel(health: Double): String = when (BloomCare.careBand(health)) {
    BloomCare.CareBand.NEEDS_CARE -> "needs care"
    BloomCare.CareBand.DRY -> "dry"
    BloomCare.CareBand.STEADY -> "steady"
    BloomCare.CareBand.THRIVING -> "thriving"
}

private fun isOverdue(bloom: Bloom): Boolean {
    return BloomCare.careBand(bloom.health) == BloomCare.CareBand.NEEDS_CARE
}

private fun waterCopy(mode: RelationshipMode): String = when (mode) {
    RelationshipMode.NEARBY -> "Chats help, but seeing each other drives this bloom most."
    RelationshipMode.LONG_DISTANCE -> "Calls and chats count as real care here."
    RelationshipMode.ONLINE -> "Online contact is full care for this bloom."
    RelationshipMode.MIXED -> "Online check-ins help keep this bloom on rhythm."
}

private fun fertilizeCopy(mode: RelationshipMode): String = when (mode) {
    RelationshipMode.NEARBY -> "In-person time is main reset for this bloom."
    RelationshipMode.LONG_DISTANCE -> "Seeing each other is bonus care, not baseline."
    RelationshipMode.ONLINE -> "Meeting up is optional bonus for online blooms."
    RelationshipMode.MIXED -> "Meeting up gives extra lift, but not only path."
}

private fun isPlannedSoon(bloom: Bloom): Boolean {
    val today = LocalDate.now()
    val planned = BloomCare.parseLocalDateKey(bloom.plannedDate) ?: return false
    return !planned.isBefore(today) && !planned.isAfter(today.plusDays(2))
}

private fun isBirthdaySoon(bloom: Bloom): Boolean {
    val birthday = BloomCare.parseLocalDateKey(bloom.birthday) ?: return false
    val today = LocalDate.now()
    val nextBirthday = birthday.withYear(today.year).let { if (it.isBefore(today)) it.plusYears(1) else it }
    val days = java.time.temporal.ChronoUnit.DAYS.between(today, nextBirthday)
    return days in 0..7
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun GardenPreview() {
    FlowerFriendsTheme {
        GardenScreen(
            blooms = listOf(
                Bloom(
                    id = 1,
                    name = "Maya",
                    nickname = "May",
                    flowerType = FlowerType.DAFFODIL,
                    seeEveryDays = 7,
                    health = 58.0,
                    healthUpdatedAt = BloomCare.todayKey(),
                    phoneNumber = "+31612345678",
                    email = "maya@example.com",
                    address = "Nieuwmarkt 1, Amsterdam",
                    birthday = "1996-05-18",
                    preferredContactMethod = PreferredContactMethod.TEXT,
                    relationshipMode = RelationshipMode.NEARBY,
                    lastInPersonAt = null,
                    plannedDate = null,
                    planNote = "",
                    lastChattedAt = BloomCare.todayKey(),
                    lastWaterWeekStartKey = BloomCare.todayKey(),
                    snoozedUntil = null,
                ),
                Bloom(
                    id = 2,
                    name = "Rin",
                    nickname = null,
                    flowerType = FlowerType.DAISY,
                    seeEveryDays = 5,
                    health = 42.0,
                    healthUpdatedAt = BloomCare.todayKey(),
                    phoneNumber = null,
                    email = null,
                    address = null,
                    birthday = null,
                    preferredContactMethod = null,
                    relationshipMode = RelationshipMode.ONLINE,
                    lastInPersonAt = null,
                    plannedDate = null,
                    planNote = "",
                    lastChattedAt = null,
                    lastWaterWeekStartKey = null,
                    snoozedUntil = null,
                ),
            ),
            recentCallSuggestion = RecentCallSuggestion(
                key = "1:123",
                bloomId = 1,
                bloomName = "May",
                relativeLabel = "today",
            ),
            remindersEnabled = true,
            callLogEnabled = true,
            reminderHour = 9,
            notificationPermissionNeeded = true,
            callLogPermissionNeeded = false,
            onToggleReminders = {},
            onToggleCallLog = {},
            onSetReminderHour = {},
            onSendTestNotification = {},
            onConfirmRecentCall = {},
            onDismissRecentCall = {},
            onWaterThisWeek = {},
            onAddBloom = { _, _, _, _, _, _, _, _, _, _ -> },
            onUpdateBloom = { _, _, _, _, _, _, _, _, _, _, _ -> },
            onDeleteBloom = {},
            onSavePlan = { _, _, _ -> },
            onClearPlan = {},
            onCompleteFertilize = {},
            todayKey = BloomCare.todayKey(),
            waterPoints = BloomCare.waterPointsThisWeek(),
        )
    }
}
