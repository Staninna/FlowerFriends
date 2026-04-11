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
import com.staninna.flowerfriends.R
import com.staninna.flowerfriends.domain.BloomCare
import com.staninna.flowerfriends.domain.IntervalParts
import com.staninna.flowerfriends.domain.model.Bloom
import com.staninna.flowerfriends.domain.model.FlowerType
import com.staninna.flowerfriends.domain.model.PreferredContactMethod
import com.staninna.flowerfriends.ui.FlowerCatalog
import com.staninna.flowerfriends.ui.flowerImageForHealth
import com.staninna.flowerfriends.ui.theme.BlossomPalette
import com.staninna.flowerfriends.ui.theme.BlossomTheme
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
    onWaterThisWeek: (Long) -> Unit,
    onAddBloom: (String, String?, FlowerType, Int, String?, String?, String?, String?, PreferredContactMethod?) -> Unit,
    onUpdateBloom: (Long, String, String?, FlowerType, Int, String?, String?, String?, String?, PreferredContactMethod?) -> Unit,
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
                onSave = { name, nickname, type, seeEveryDays, phoneNumber, email, address, birthday, preferredContactMethod ->
                    onAddBloom(name, nickname, type, seeEveryDays, phoneNumber, email, address, birthday, preferredContactMethod)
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
                onSave = { name, nickname, type, seeEveryDays, phoneNumber, email, address, birthday, preferredContactMethod ->
                    onUpdateBloom(editingBloom.id, name, nickname, type, seeEveryDays, phoneNumber, email, address, birthday, preferredContactMethod)
                    editingBloomId = null
                },
                onDelete = {
                    onDeleteBloom(editingBloom.id)
                    editingBloomId = null
                },
            )
        }
    }
}

@Composable
private fun GardenHeader(
    compact: Boolean,
    blooms: List<Bloom>,
) {
    val thirstyCount = blooms.count { it.health < 60.0 }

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
                        eyebrow = "Sticker Garden",
                        title = "Bloom crew",
                        body = "Plant friends like flowers. Water chats. Fertilize hangouts.",
                        modifier = Modifier.weight(1f),
                    )
                    StickerBadge(text = "${blooms.size} planted", color = LemonPop)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StickerBadge(
                        text = if (thirstyCount == 0) "all happy" else "$thirstyCount need care",
                        color = if (thirstyCount == 0) MintLeaf else Bubblegum,
                    )
                    StickerBadge(text = "tap card for care", color = WaterBlue)
                }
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
        0 -> -5f
        1 -> 4f
        else -> -2f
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
        shadowColor = healthColor.copy(alpha = 0.22f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StickerBadge(
                    text = relativeHealthLabel(bloom.health),
                    color = healthColor,
                )
                StickerBadge(
                    text = "${bloom.seeEveryDays}d",
                    color = LemonPop,
                )
            }

            Box(contentAlignment = Alignment.BottomCenter) {
                Surface(
                    color = healthColor.copy(alpha = 0.24f),
                    shape = RoundedCornerShape(28.dp),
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
                    style = MaterialTheme.typography.titleLarge,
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
                text = "See every ${bloom.seeEveryDays} day${if (bloom.seeEveryDays == 1) "" else "s"}",
                style = MaterialTheme.typography.bodyMedium,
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
            .height(if (compact) 214.dp else 236.dp)
            .clickable(onClick = onClick),
        containerColor = Color(0xFFFFF1F8),
        shadowColor = Bubblegum.copy(alpha = 0.22f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color(0xFFFFD7E8), Color(0xFFFFF1F8)),
                    ),
                )
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = LemonPop,
                border = BorderStroke(3.dp, Ink),
            ) {
                Text(
                    text = "+",
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.displayLarge,
                    color = Ink,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Plant new bloom",
                style = MaterialTheme.typography.titleLarge,
                color = Ink,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "New sticker for garden wall.",
                style = MaterialTheme.typography.bodyMedium,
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

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "Health meter",
                style = MaterialTheme.typography.labelMedium,
                color = Bubblegum,
            )
            Text(
                text = "${health.toInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = Ink,
            )
        }
        Surface(
            shape = RoundedCornerShape(999.dp),
            color = CloudColor,
            border = BorderStroke(3.dp, Ink),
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
                    topStart = 34.dp,
                    topEnd = 34.dp,
                    bottomStart = if (compact) 0.dp else 34.dp,
                    bottomEnd = if (compact) 0.dp else 34.dp,
                ),
                containerColor = Cream,
                shadowColor = Bubblegum.copy(alpha = 0.28f),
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
                            eyebrow = "Bloom card",
                            title = bloom.nickname?.takeIf { it.isNotBlank() }?.let { "${bloom.name} \"$it\"" } ?: bloom.name,
                            body = bloom.preferredContactMethod?.let { "Best with ${it.label.lowercase()}" },
                            modifier = Modifier.weight(1f),
                        )
                        StickerButton(
                            text = "Edit",
                            onClick = onEdit,
                            modifier = Modifier.width(108.dp),
                            containerColor = LemonPop,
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
                            selectedColor = WaterBlue,
                        )
                        StickerChip(
                            text = "Fertilize",
                            selected = tab == "fertilize",
                            onClick = { tab = "fertilize" },
                            selectedColor = MintLeaf,
                        )
                    }

                    if (tab == "water") {
                        val chattedThisWeek = BloomCare.isWaterAlreadyLoggedThisWeek(
                            bloom.lastWaterWeekStartKey,
                            LocalDate.now(),
                        )

                        StickerSurface(
                            containerColor = Color(0xFFE8F5FF),
                            shadowColor = WaterBlue.copy(alpha = 0.18f),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Tiny drops count. Consistent chat keeps sticker garden bright.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Ink,
                                )
                                Text(
                                    text = "Last logged chat: ${relativeDateLabel(bloom.lastChattedAt, "not yet")}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BlossomPalette.mutedText,
                                )
                                StickerButton(
                                    text = if (chattedThisWeek) {
                                        "Already logged this week"
                                    } else {
                                        "Log chat +$waterPoints health"
                                    },
                                    onClick = onWaterThisWeek,
                                    enabled = !chattedThisWeek,
                                    containerColor = WaterBlue,
                                    contentColor = Cream,
                                )
                            }
                        }
                    } else {
                        val hasPlan = bloom.plannedDate != null
                        StickerSurface(
                            containerColor = Color(0xFFECFFE8),
                            shadowColor = MintLeaf.copy(alpha = 0.18f),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "Big boost comes from real hangout energy.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Ink,
                                )
                                Text(
                                    text = "Last seen: ${relativeDateLabel(bloom.lastInPersonAt, "not yet")}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BlossomPalette.mutedText,
                                )

                                if (hasPlan) {
                                    StickerSurface(
                                        containerColor = Color(0xFFFFF6D8),
                                        shadowColor = LemonPop.copy(alpha = 0.18f),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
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
                                                    containerColor = MintLeaf,
                                                )
                                                StickerButton(
                                                    text = "Clear",
                                                    onClick = onClearPlan,
                                                    modifier = Modifier.weight(1f),
                                                    containerColor = Bubblegum,
                                                )
                                            }
                                        }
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
                                            Text("Coffee, walk, museum, game night...")
                                        },
                                        minLines = 3,
                                    )
                                    StickerButton(
                                        text = "Save plan",
                                        onClick = { onSavePlan(planDate, planNote.trim()) },
                                        containerColor = MintLeaf,
                                    )
                                }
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
    onSave: (String, String?, FlowerType, Int, String?, String?, String?, String?, PreferredContactMethod?) -> Unit,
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
                        eyebrow = "Bloom editor",
                        title = title,
                        body = "Cartoon cards. Same flow. Better vibes.",
                    )

                    StickerTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = "Name",
                        singleLine = true,
                        placeholder = { Text("Who goes on sticker?") },
                    )

                    StickerChip(
                        text = if (showOptionalDetails) "Hide extra details" else "Add extra details",
                        selected = showOptionalDetails,
                        onClick = { showOptionalDetails = !showOptionalDetails },
                        selectedColor = Bubblegum,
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
                                        selectedColor = WaterBlue,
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
                        text = "See every",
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
                                selectedColor = LemonPop,
                            )
                        }
                        StickerChip(
                            text = "Custom",
                            selected = showCustomCadence,
                            onClick = { showCustomCadence = !showCustomCadence },
                            selectedColor = PlumJam,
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

                    StickerBadge(
                        text = cadenceSummary(totalDays),
                        color = MintLeaf,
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
                            )
                        },
                        enabled = name.isNotBlank(),
                        containerColor = Tangerine,
                    )

                    if (onDelete != null) {
                        StickerButton(
                            text = "Delete bloom",
                            onClick = onDelete,
                            containerColor = Danger,
                            contentColor = Cream,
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
        containerColor = if (selected) Color(0xFFFFF5C7) else CloudColor,
        shadowColor = if (selected) LemonPop.copy(alpha = 0.2f) else BlossomPalette.shadow,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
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
        shadowColor = PlumJam.copy(alpha = 0.12f),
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
                    color = Bubblegum,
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
        containerColor = LemonPop,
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

private fun relativeHealthLabel(health: Double): String = when {
    health < 50.0 -> "thirsty"
    health < 70.0 -> "wobbly"
    else -> "thriving"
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
                    lastInPersonAt = null,
                    plannedDate = null,
                    planNote = "",
                    lastChattedAt = BloomCare.todayKey(),
                    lastWaterWeekStartKey = BloomCare.todayKey(),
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
                    lastInPersonAt = null,
                    plannedDate = null,
                    planNote = "",
                    lastChattedAt = null,
                    lastWaterWeekStartKey = null,
                ),
            ),
            onWaterThisWeek = {},
            onAddBloom = { _, _, _, _, _, _, _, _, _ -> },
            onUpdateBloom = { _, _, _, _, _, _, _, _, _, _ -> },
            onDeleteBloom = {},
            onSavePlan = { _, _, _ -> },
            onClearPlan = {},
            onCompleteFertilize = {},
            todayKey = BloomCare.todayKey(),
            waterPoints = BloomCare.waterPointsThisWeek(),
        )
    }
}
