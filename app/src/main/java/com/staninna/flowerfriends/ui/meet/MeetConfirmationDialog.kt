package com.staninna.flowerfriends.ui.meet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.staninna.flowerfriends.ui.theme.BlossomPalette
import com.staninna.flowerfriends.ui.theme.Cream
import com.staninna.flowerfriends.ui.theme.Ink
import com.staninna.flowerfriends.ui.theme.StickerButton
import com.staninna.flowerfriends.ui.theme.StickerSectionTitle
import com.staninna.flowerfriends.ui.theme.StickerSurface
import com.staninna.flowerfriends.ui.theme.StickerTextField

/**
 * Dialog for the Meet Confirmation feature.
 * Shows pairing, meet-QR generation, scan input, and verification status.
 */
@Composable
fun MeetConfirmationDialog(
    bloomId: Long,
    bloomName: String,
    viewModel: MeetViewModel,
    onDismiss: () -> Unit,
) {
    val isPaired by viewModel.isPaired.collectAsState()
    val pairingState by viewModel.pairingState.collectAsState()
    val meetState by viewModel.meetState.collectAsState()

    LaunchedEffect(bloomId) {
        viewModel.checkPairing(bloomId)
        viewModel.resetPairingState()
        viewModel.resetMeetState()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        StickerSurface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StickerSectionTitle(
                    eyebrow = "Meet Confirmation",
                    title = bloomName,
                )
                Spacer(Modifier.height(12.dp))

                if (!isPaired) {
                    PairingSection(
                        viewModel = viewModel,
                        bloomId = bloomId,
                        pairingState = pairingState,
                    )
                } else {
                    PairedSection(
                        viewModel = viewModel,
                        bloomId = bloomId,
                        meetState = meetState,
                    )
                }
            }
        }
    }
}

@Composable
private fun PairingSection(
    viewModel: MeetViewModel,
    bloomId: Long,
    pairingState: PairingState,
) {
    var scannedText by remember { mutableStateOf("") }

    Text(
        text = "Pair devices to enable verified meetings.\n\n" +
            "1. Show your QR to your friend.\n" +
            "2. Scan their QR below.",
        style = MaterialTheme.typography.bodyMedium,
        color = Ink,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )

    Spacer(Modifier.height(16.dp))
    StickerSectionTitle(eyebrow = "Step 1", title = "Your pairing QR data")
    Spacer(Modifier.height(8.dp))

    val pairingPayload = remember { viewModel.pairingPayload() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BlossomPalette.outline, RoundedCornerShape(8.dp))
            .background(Color.White, RoundedCornerShape(8.dp))
            .padding(12.dp),
    ) {
        Text(
            text = pairingPayload,
            style = MaterialTheme.typography.bodySmall,
            color = Ink,
        )
    }

    Spacer(Modifier.height(16.dp))
    StickerSectionTitle(eyebrow = "Step 2", title = "Paste their pairing QR data")
    Spacer(Modifier.height(8.dp))

    StickerTextField(
        value = scannedText,
        onValueChange = { scannedText = it },
        label = "Scanned pairing payload",
        modifier = Modifier.fillMaxWidth(),
    )

    Spacer(Modifier.height(12.dp))

    StickerButton(
        text = "Complete Pairing",
        onClick = { viewModel.completePairing(bloomId, scannedText) },
        modifier = Modifier.fillMaxWidth(),
    )

    when (pairingState) {
        is PairingState.Done -> {
            Spacer(Modifier.height(8.dp))
            Text("✅ Paired successfully!", color = BlossomPalette.outline)
        }
        is PairingState.Error -> {
            Spacer(Modifier.height(8.dp))
            Text("❌ ${pairingState.message}", color = Color.Red)
        }
        else -> {}
    }
}

@Composable
private fun PairedSection(
    viewModel: MeetViewModel,
    bloomId: Long,
    meetState: MeetState,
) {
    var meetPayload by remember { mutableStateOf<String?>(null) }
    var scannedMeet by remember { mutableStateOf("") }

    Text(
        text = "✅ Devices are paired",
        style = MaterialTheme.typography.bodyMedium,
        color = Ink,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )

    Spacer(Modifier.height(16.dp))

    StickerSectionTitle(eyebrow = "Show", title = "Your meet QR data")
    Spacer(Modifier.height(8.dp))

    StickerButton(
        text = if (meetPayload == null) "Generate Meet QR" else "Refresh Meet QR",
        onClick = {
            viewModel.generateMeetPayload(bloomId) { payload ->
                meetPayload = payload
            }
        },
        modifier = Modifier.fillMaxWidth(),
    )

    if (meetPayload != null) {
        Spacer(Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BlossomPalette.outline, RoundedCornerShape(8.dp))
                .background(Color.White, RoundedCornerShape(8.dp))
                .padding(12.dp),
        ) {
            Text(
                text = meetPayload!!,
                style = MaterialTheme.typography.bodySmall,
                color = Ink,
            )
        }
    }

    Spacer(Modifier.height(16.dp))

    StickerSectionTitle(eyebrow = "Scan", title = "Paste their meet QR data")
    Spacer(Modifier.height(8.dp))

    StickerTextField(
        value = scannedMeet,
        onValueChange = { scannedMeet = it },
        label = "Scanned meet payload",
        modifier = Modifier.fillMaxWidth(),
    )

    Spacer(Modifier.height(12.dp))

    StickerButton(
        text = "Verify Meeting",
        onClick = { viewModel.verifyMeeting(bloomId, scannedMeet) },
        modifier = Modifier.fillMaxWidth(),
    )

    when (meetState) {
        is MeetState.Verified -> {
            Spacer(Modifier.height(8.dp))
            Text("✅ Meeting verified!", color = BlossomPalette.outline)
        }
        is MeetState.Failed -> {
            Spacer(Modifier.height(8.dp))
            Text("❌ ${meetState.message}", color = Color.Red)
        }
        is MeetState.Verifying -> {
            Spacer(Modifier.height(8.dp))
            Text("Verifying…", color = Ink)
        }
        else -> {}
    }

    Spacer(Modifier.height(24.dp))

    StickerButton(
        text = "Reset Pairing",
        onClick = { viewModel.revokePairing(bloomId) },
        modifier = Modifier.fillMaxWidth(),
        containerColor = Color.Red.copy(alpha = 0.15f),
    )
}
