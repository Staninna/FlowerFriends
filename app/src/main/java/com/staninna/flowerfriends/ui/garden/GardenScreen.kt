package com.staninna.flowerfriends.ui.garden

import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import com.staninna.flowerfriends.core.AppUpdateChecker
import com.staninna.flowerfriends.domain.BloomAttention
import com.staninna.flowerfriends.domain.BloomCare
import com.staninna.flowerfriends.domain.model.Bloom
import com.staninna.flowerfriends.domain.model.BloomDraft
import com.staninna.flowerfriends.domain.model.FlowerType
import com.staninna.flowerfriends.domain.model.Interaction
import com.staninna.flowerfriends.domain.model.InteractionType
import com.staninna.flowerfriends.domain.model.RelationshipMode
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
import java.time.temporal.ChronoUnit

@Composable
fun GardenScreen(
    blooms: List<Bloom>,
    recentInteractions: List<Interaction>,
    recentCallSuggestion: RecentCallSuggestion?,
    remindersEnabled: Boolean,
    callLogEnabled: Boolean,
    reminderHour: Int,
    updateCheckState: UpdateCheckState,
    notificationPermissionNeeded: Boolean,
    callLogPermissionNeeded: Boolean,
    onToggleReminders: () -> Unit,
    onToggleCallLog: () -> Unit,
    onSetReminderHour: (Int) -> Unit,
    onSendTestNotification: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onSelectBloom: (Long?) -> Unit,
    onConfirmRecentCall: () -> Unit,
    onDismissRecentCall: () -> Unit,
    onLogCheckIn: (Long, String) -> Unit,
    onLogInteraction: (Long, InteractionType, String) -> Unit,
    onAddBloom: (BloomDraft) -> Unit,
    onUpdateBloom: (Long, BloomDraft) -> Unit,
    onDeleteBloom: (Long) -> Unit,
    onSavePlan: (Long, String, String) -> Unit,
    onClearPlan: (Long) -> Unit,
    onCompleteHangout: (Long, String) -> Unit,
    onSnoozeBloom: (Long, String) -> Unit,
    todayKey: String,
    onOpenMeetConfirmation: ((Long) -> Unit)? = null,
) {
    var selectedBloomId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editingBloomId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var showSettingsDialog by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxWidth < 430.dp
        val today = remember(todayKey) { BloomCare.parseLocalDateKey(todayKey) ?: LocalDate.now() }
        val selectedBloom = blooms.firstOrNull { it.id == selectedBloomId }
        val editingBloom = blooms.firstOrNull { it.id == editingBloomId }
        val inboxBlooms = remember(blooms, today) {
            blooms.filter { BloomAttention.shouldShowInInbox(it, today) }.take(4)
        }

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

                if (inboxBlooms.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        DoNowSection(
                            blooms = inboxBlooms,
                            todayKey = todayKey,
                            onOpen = { bloom ->
                                selectedBloomId = bloom.id
                                onSelectBloom(bloom.id)
                            },
                            onLogTexted = { bloom -> onLogCheckIn(bloom.id, "") },
                            onLogCalled = { bloom -> onLogInteraction(bloom.id, InteractionType.CALLED, "") },
                            onQuickPlan = { bloom ->
                                val tomorrow = BloomCare.localDateKey(today.plusDays(1))
                                onSavePlan(bloom.id, tomorrow, bloom.planNote)
                            },
                            onSnooze = { bloom ->
                                onSnoozeBloom(
                                    bloom.id,
                                    BloomCare.localDateKey(today.plusDays(3)),
                                )
                            },
                        )
                    }
                }

                items(items = blooms, key = { it.id }) { bloom ->
                    FlowerTile(
                        bloom = bloom,
                        compact = compact,
                        onOpen = {
                            selectedBloomId = bloom.id
                            onSelectBloom(bloom.id)
                        },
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
                recentInteractions = recentInteractions,
                compact = compact,
                todayKey = todayKey,
                onDismiss = {
                    selectedBloomId = null
                    onSelectBloom(null)
                },
                onEdit = {
                    selectedBloomId = null
                    onSelectBloom(null)
                    editingBloomId = selectedBloom.id
                },
                onLogCheckIn = { note -> onLogCheckIn(selectedBloom.id, note) },
                onLogInteraction = { type, note -> onLogInteraction(selectedBloom.id, type, note) },
                onSavePlan = { date, note -> onSavePlan(selectedBloom.id, date, note) },
                onClearPlan = { onClearPlan(selectedBloom.id) },
                onCompleteHangout = { note -> onCompleteHangout(selectedBloom.id, note) },
                onOpenMeetConfirmation = if (onOpenMeetConfirmation != null) {
                    {
                        selectedBloomId = null
                        onSelectBloom(null)
                        onOpenMeetConfirmation(selectedBloom.id)
                    }
                } else {
                    null
                },
            )
        }

        if (showAddDialog) {
            AddEditBloomDialog(
                title = "Add bloom buddy",
                compact = compact,
                initialBloom = null,
                onDismiss = { showAddDialog = false },
                onSave = { draft ->
                    onAddBloom(draft)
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
                onSave = { draft ->
                    onUpdateBloom(editingBloom.id, draft)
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
                updateCheckState = updateCheckState,
                notificationPermissionNeeded = notificationPermissionNeeded,
                callLogPermissionNeeded = callLogPermissionNeeded,
                onDismiss = { showSettingsDialog = false },
                onToggleReminders = onToggleReminders,
                onToggleCallLog = onToggleCallLog,
                onSetReminderHour = onSetReminderHour,
                onSendTestNotification = onSendTestNotification,
                onCheckForUpdates = onCheckForUpdates,
            )
        }
    }
}

@Composable
private fun DoNowSection(
    blooms: List<Bloom>,
    todayKey: String,
    onOpen: (Bloom) -> Unit,
    onLogTexted: (Bloom) -> Unit,
    onLogCalled: (Bloom) -> Unit,
    onQuickPlan: (Bloom) -> Unit,
    onSnooze: (Bloom) -> Unit,
) {
    StickerSurface(
        containerColor = Color(0xFFFFFBF0),
        shadowColor = LemonPop.copy(alpha = 0.12f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StickerSectionTitle(
                eyebrow = "Do now",
                title = "Fast moves",
                body = "One-tap actions for blooms that need attention first.",
            )

            blooms.forEach { bloom ->
                InboxBloomRow(
                    bloom = bloom,
                    todayKey = todayKey,
                    onOpen = { onOpen(bloom) },
                    onLogTexted = { onLogTexted(bloom) },
                    onLogCalled = { onLogCalled(bloom) },
                    onQuickPlan = { onQuickPlan(bloom) },
                    onSnooze = { onSnooze(bloom) },
                )
            }
        }
    }
}

@Composable
private fun InboxBloomRow(
    bloom: Bloom,
    todayKey: String,
    onOpen: () -> Unit,
    onLogTexted: () -> Unit,
    onLogCalled: () -> Unit,
    onQuickPlan: () -> Unit,
    onSnooze: () -> Unit,
) {
    StickerSurface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        containerColor = CloudColor,
        shadowColor = BlossomPalette.shadow.copy(alpha = 0.08f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = bloom.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Ink,
                    )
                    Text(
                        text = inboxReasonLabel(bloom, todayKey),
                        style = MaterialTheme.typography.bodyMedium,
                        color = BlossomPalette.mutedText,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                StickerBadge(
                    text = relativeHealthLabel(bloom.health),
                    color = healthColor(bloom.health).copy(alpha = 0.22f),
                )
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                QuickActionChip(label = "Texted", onClick = onLogTexted, color = Color(0xFFD7ECFF))
                QuickActionChip(label = "Called", onClick = onLogCalled, color = Color(0xFFE8DFFF))
                QuickActionChip(label = "Plan", onClick = onQuickPlan, color = Color(0xFFDDF5D6))
                QuickActionChip(label = "Snooze", onClick = onSnooze, color = Color(0xFFF5E0E7))
            }
        }
    }
}

@Composable
private fun QuickActionChip(
    label: String,
    color: Color,
    onClick: () -> Unit,
) {
    StickerChip(
        text = label,
        selected = false,
        onClick = onClick,
        selectedColor = color,
        unselectedColor = color,
    )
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
    val today = LocalDate.now()
    val needsCareCount = blooms.count(BloomAttention::isOverdue)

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
                    overdueCount = blooms.count(BloomAttention::isOverdue),
                    plannedSoonCount = blooms.count { BloomAttention.isPlannedSoon(it, today) },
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
    updateCheckState: UpdateCheckState,
    notificationPermissionNeeded: Boolean,
    callLogPermissionNeeded: Boolean,
    onDismiss: () -> Unit,
    onToggleReminders: () -> Unit,
    onToggleCallLog: () -> Unit,
    onSetReminderHour: (Int) -> Unit,
    onSendTestNotification: () -> Unit,
    onCheckForUpdates: () -> Unit,
) {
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
                        body = "Small controls for reminders, recent calls, and app updates.",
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
                            callLogPermissionNeeded -> "Enabled in app. Waiting on call log and contacts permissions."
                            else -> "Recent call suggestions are on."
                        },
                        actionLabel = if (callLogEnabled) "Turn off" else "Turn on",
                        onAction = onToggleCallLog,
                        enabled = true,
                    )

                    HorizontalDivider(color = BlossomPalette.subtleStroke, thickness = 2.dp)
                    UpdateRow(
                        state = updateCheckState,
                        onCheckForUpdates = onCheckForUpdates,
                        onOpenRelease = {
                            val url = when (val state = updateCheckState) {
                                is UpdateCheckState.UpdateAvailable -> state.latest.releaseUrl
                                is UpdateCheckState.UpToDate -> state.releaseUrl
                                else -> AppUpdateChecker.ReleasesUrl
                            }
                            uriHandler.openUri(url)
                        },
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
private fun UpdateRow(
    state: UpdateCheckState,
    onCheckForUpdates: () -> Unit,
    onOpenRelease: () -> Unit,
) {
    val body = when (state) {
        UpdateCheckState.Idle -> "Check GitHub release feed for newer APK builds."
        UpdateCheckState.Checking -> "Checking latest.json from GitHub releases."
        is UpdateCheckState.UpToDate -> "You are on v${state.currentVersion}. No newer release found."
        is UpdateCheckState.UpdateAvailable -> "Update ready: v${state.latest.version} (you have v${state.currentVersion})."
        is UpdateCheckState.Error -> state.message
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "App updates",
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = BlossomPalette.mutedText,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StickerButton(
                text = if (state == UpdateCheckState.Checking) "Checking..." else "Check now",
                onClick = onCheckForUpdates,
                modifier = Modifier.weight(1f),
                enabled = state != UpdateCheckState.Checking,
                containerColor = Color(0xFFFFE7A3),
                contentColor = Ink,
            )
            StickerButton(
                text = "Open release",
                onClick = onOpenRelease,
                modifier = Modifier.weight(1f),
                containerColor = Color(0xFFF1E8EC),
            )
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
) {
    val items = buildList {
        add("$overdueCount overdue")
        if (plannedSoonCount > 0) add("$plannedSoonCount soon")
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
                    text = bloom.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = Ink,
                    textAlign = TextAlign.Center,
                )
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

private fun inboxReasonLabel(
    bloom: Bloom,
    todayKey: String,
): String {
    val today = BloomCare.parseLocalDateKey(todayKey) ?: LocalDate.now()
    val planned = BloomCare.parseLocalDateKey(bloom.plannedDate)
    return when {
        planned != null && !planned.isAfter(today) -> "Plan is due ${relativeDateShort(planned, today)}."
        planned != null && planned == today.plusDays(1) -> "Plan is tomorrow."
        BloomAttention.isOverdue(bloom) -> {
            val lastTouch = bloom.lastChattedAt ?: bloom.lastInPersonAt
            val days = lastTouch?.let { BloomCare.diffCalendarDays(it, today) }
            if (days == null || days <= 0) {
                "Needs care now."
            } else {
                "Last care $days days ago."
            }
        }

        else -> "Open bloom."
    }
}

private fun relativeDateShort(
    date: LocalDate,
    today: LocalDate,
): String {
    val days = ChronoUnit.DAYS.between(date, today)
    return when {
        days <= 0L -> "today"
        days == 1L -> "yesterday"
        else -> "$days days ago"
    }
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
                    flowerType = FlowerType.DAFFODIL,
                    seeEveryDays = 7,
                    health = 58.0,
                    healthUpdatedAt = BloomCare.todayKey(),
                    contactLookupKey = "lookup-maya",
                    relationshipMode = RelationshipMode.NEARBY,
                    profileNote = "",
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
                    flowerType = FlowerType.DAISY,
                    seeEveryDays = 5,
                    health = 42.0,
                    healthUpdatedAt = BloomCare.todayKey(),
                    contactLookupKey = null,
                    relationshipMode = RelationshipMode.ONLINE,
                    profileNote = "",
                    lastInPersonAt = null,
                    plannedDate = null,
                    planNote = "",
                    lastChattedAt = null,
                    lastWaterWeekStartKey = null,
                    snoozedUntil = null,
                ),
            ),
            recentInteractions = emptyList(),
            recentCallSuggestion = RecentCallSuggestion(
                key = "1:123",
                bloomId = 1,
                bloomName = "May",
                relativeLabel = "today",
            ),
            remindersEnabled = true,
            callLogEnabled = true,
            reminderHour = 9,
            updateCheckState = UpdateCheckState.Idle,
            notificationPermissionNeeded = true,
            callLogPermissionNeeded = false,
            onToggleReminders = {},
            onToggleCallLog = {},
            onSetReminderHour = {},
            onSendTestNotification = {},
            onCheckForUpdates = {},
            onSelectBloom = {},
            onConfirmRecentCall = {},
            onDismissRecentCall = {},
            onLogCheckIn = { _, _ -> },
            onLogInteraction = { _, _, _ -> },
            onAddBloom = {},
            onUpdateBloom = { _, _ -> },
            onDeleteBloom = {},
            onSavePlan = { _, _, _ -> },
            onClearPlan = {},
            onCompleteHangout = { _, _ -> },
            onSnoozeBloom = { _, _ -> },
            todayKey = BloomCare.todayKey(),
        )
    }
}
