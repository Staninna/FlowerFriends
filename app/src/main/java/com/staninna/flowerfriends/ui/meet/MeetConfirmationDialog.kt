package com.staninna.flowerfriends.ui.meet

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Image
import com.staninna.flowerfriends.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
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
import io.github.g00fy2.quickie.QRResult
import io.github.g00fy2.quickie.ScanCustomCode
import io.github.g00fy2.quickie.config.ScannerConfig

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
    val scanLauncher = rememberLauncherForActivityResult(ScanCustomCode()) { result ->
        if (result is QRResult.QRSuccess) {
            viewModel.completePairing(bloomId, result.content.rawValue ?: "")
        }
    }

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
    StickerSectionTitle(eyebrow = "Step 1", title = "Your pairing QR")
    Spacer(Modifier.height(8.dp))

    val pairingPayload = remember { viewModel.pairingPayload() }
    QRCodeDisplay(pairingPayload)

    Spacer(Modifier.height(24.dp))
    StickerSectionTitle(eyebrow = "Step 2", title = "Scan their QR")
    Spacer(Modifier.height(8.dp))

    StickerButton(
        text = "Scan QR Code",
        onClick = {
            scanLauncher.launch(
                ScannerConfig.build {
                    setOverlayStringRes(R.string.scan_pairing_qr)
                }
            )
        },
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

    val scanLauncher = rememberLauncherForActivityResult(ScanCustomCode()) { result ->
        if (result is QRResult.QRSuccess) {
            viewModel.verifyMeeting(bloomId, result.content.rawValue ?: "")
        }
    }

    Text(
        text = "✅ Devices are paired",
        style = MaterialTheme.typography.bodyMedium,
        color = Ink,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth(),
    )

    Spacer(Modifier.height(16.dp))

    StickerSectionTitle(eyebrow = "Show", title = "Your meet QR")
    Spacer(Modifier.height(8.dp))

    if (meetPayload == null) {
        StickerButton(
            text = "Generate Meet QR",
            onClick = {
                viewModel.generateMeetPayload(bloomId) { payload ->
                    meetPayload = payload
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    } else {
        QRCodeDisplay(meetPayload!!)
        Spacer(Modifier.height(12.dp))
        StickerButton(
            text = "Refresh Meet QR",
            onClick = {
                viewModel.generateMeetPayload(bloomId) { payload ->
                    meetPayload = payload
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }

    Spacer(Modifier.height(24.dp))

    StickerSectionTitle(eyebrow = "Scan", title = "Scan their meet QR")
    Spacer(Modifier.height(8.dp))

    StickerButton(
        text = "Scan Meet QR",
        onClick = {
            scanLauncher.launch(
                ScannerConfig.build {
                    setOverlayStringRes(R.string.scan_meet_qr)
                }
            )
        },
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

@Composable
private fun QRCodeDisplay(content: String) {
    val bitmap = remember(content) { QRCodeGenerator.generate(content, 512) }
    Box(
        modifier = Modifier
            .fillMaxWidth(0.8f)
            .aspectRatio(1f)
            .border(2.dp, BlossomPalette.outline, RoundedCornerShape(12.dp))
            .background(Color.White, RoundedCornerShape(12.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "QR Code",
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Fit,
            )
        } else {
            Text("Failed to generate QR", color = Color.Red)
        }
    }
}
