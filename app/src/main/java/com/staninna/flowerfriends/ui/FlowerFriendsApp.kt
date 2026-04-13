package com.staninna.flowerfriends.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.staninna.flowerfriends.FlowerFriendsApplication
import com.staninna.flowerfriends.ui.garden.GardenScreen
import com.staninna.flowerfriends.ui.garden.GardenViewModel
import com.staninna.flowerfriends.ui.meet.MeetConfirmationDialog
import com.staninna.flowerfriends.ui.meet.MeetViewModel
import kotlinx.coroutines.launch

@Composable
fun FlowerFriendsApp() {
    val context = LocalContext.current
    val app = context.applicationContext as FlowerFriendsApplication
    val scope = rememberCoroutineScope()
    val gardenViewModel: GardenViewModel = viewModel(
        factory = GardenViewModel.factory(
            repository = app.repository,
            callLogRepository = app.callLogRepository,
            appUpdateChecker = app.appUpdateChecker,
        ),
    )
    val meetViewModel: MeetViewModel = viewModel(
        factory = MeetViewModel.factory(
            meetRepository = app.meetRepository,
            crypto = app.meetCryptoProvider,
            timeProvider = app.timeProvider,
        ),
    )
    val blooms by gardenViewModel.blooms.collectAsState()
    val recentInteractions by gardenViewModel.recentInteractions.collectAsState()
    val recentCallSuggestion by gardenViewModel.recentCallSuggestion.collectAsState()
    val updateCheckState by gardenViewModel.updateCheckState.collectAsState()
    val remindersEnabled by app.preferences.observeRemindersEnabled().collectAsState(initial = false)
    val callLogEnabled by app.preferences.observeCallLogEnabled().collectAsState(initial = false)
    val reminderHour by app.preferences.observeReminderHour().collectAsState(initial = 9)

    var meetConfirmationBloomId by rememberSaveable { mutableStateOf<Long?>(null) }
    val meetBloom = meetConfirmationBloomId?.let { id -> blooms.firstOrNull { it.id == id } }

    val notificationPermissionNeeded = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) != PackageManager.PERMISSION_GRANTED

    val callLogPermissionNeeded = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.READ_CALL_LOG,
    ) != PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.READ_CONTACTS,
    ) != PackageManager.PERMISSION_GRANTED

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { }
    val callLogPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { grants ->
        val granted = grants[Manifest.permission.READ_CALL_LOG] == true &&
            grants[Manifest.permission.READ_CONTACTS] == true
        if (granted) {
            gardenViewModel.refreshRecentCallSuggestion()
        }
    }

    LaunchedEffect(blooms, callLogEnabled, callLogPermissionNeeded) {
        if (!callLogEnabled || callLogPermissionNeeded) {
            gardenViewModel.clearRecentCallSuggestion()
        } else {
            gardenViewModel.refreshRecentCallSuggestion()
        }
    }

    GardenScreen(
        blooms = blooms,
        recentInteractions = recentInteractions,
        recentCallSuggestion = recentCallSuggestion,
        remindersEnabled = remindersEnabled,
        callLogEnabled = callLogEnabled,
        reminderHour = reminderHour,
        updateCheckState = updateCheckState,
        notificationPermissionNeeded = notificationPermissionNeeded,
        callLogPermissionNeeded = callLogPermissionNeeded,
        onToggleReminders = {
            scope.launch {
                val next = !remindersEnabled
                app.preferences.setRemindersEnabled(next)
                app.reminderScheduler.scheduleDailyReminders()
                if (next && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && notificationPermissionNeeded) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        },
        onToggleCallLog = {
            scope.launch {
                val next = !callLogEnabled
                app.preferences.setCallLogEnabled(next)
                if (next && callLogPermissionNeeded) {
                    callLogPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.READ_CALL_LOG,
                            Manifest.permission.READ_CONTACTS,
                        ),
                    )
                } else if (!next) {
                    gardenViewModel.clearRecentCallSuggestion()
                }
            }
        },
        onSetReminderHour = { hour ->
            scope.launch {
                app.preferences.setReminderHour(hour)
                app.reminderScheduler.scheduleDailyReminders()
            }
        },
        onSendTestNotification = {
            app.reminderScheduler.sendScheduledNotificationNow()
        },
        onCheckForUpdates = gardenViewModel::checkForUpdates,
        onSelectBloom = gardenViewModel::selectBloom,
        onConfirmRecentCall = gardenViewModel::confirmRecentCallSuggestion,
        onDismissRecentCall = gardenViewModel::dismissRecentCallSuggestion,
        onLogCheckIn = { bloomId, note -> gardenViewModel.logCheckIn(bloomId, note) },
        onLogInteraction = { bloomId, type, note -> gardenViewModel.logInteraction(bloomId, type, note) },
        onAddBloom = gardenViewModel::addBloom,
        onUpdateBloom = gardenViewModel::updateBloom,
        onDeleteBloom = gardenViewModel::deleteBloom,
        onSavePlan = gardenViewModel::savePlan,
        onClearPlan = gardenViewModel::clearPlan,
        onCompleteHangout = { bloomId, note -> gardenViewModel.completeHangout(bloomId, note) },
        onSnoozeBloom = gardenViewModel::snoozeBloom,
        todayKey = gardenViewModel.todayKey(),
        onOpenMeetConfirmation = { bloomId -> meetConfirmationBloomId = bloomId },
    )

    if (meetBloom != null) {
        MeetConfirmationDialog(
            bloomId = meetBloom.id,
            bloomName = meetBloom.name,
            viewModel = meetViewModel,
            onDismiss = { meetConfirmationBloomId = null },
        )
    }
}
