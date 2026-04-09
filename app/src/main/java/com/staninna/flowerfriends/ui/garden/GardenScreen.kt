package com.staninna.flowerfriends.ui.garden

import android.app.DatePickerDialog
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.staninna.flowerfriends.R
import com.staninna.flowerfriends.domain.BudCare
import com.staninna.flowerfriends.domain.IntervalParts
import com.staninna.flowerfriends.domain.model.FlowerType
import com.staninna.flowerfriends.domain.model.Friend
import com.staninna.flowerfriends.domain.model.PreferredContactMethod
import com.staninna.flowerfriends.ui.FlowerCatalog
import com.staninna.flowerfriends.ui.flowerImageForHealth
import com.staninna.flowerfriends.ui.theme.Cream
import com.staninna.flowerfriends.ui.theme.FlowerFriendsTheme
import com.staninna.flowerfriends.ui.theme.Ink
import com.staninna.flowerfriends.ui.theme.LeafGreen
import com.staninna.flowerfriends.ui.theme.PetalPink
import com.staninna.flowerfriends.ui.theme.Sage
import com.staninna.flowerfriends.ui.theme.SkyBottom
import com.staninna.flowerfriends.ui.theme.SkyTop
import java.time.LocalDate

@Composable
fun GardenScreen(
    friends: List<Friend>,
    onWaterThisWeek: (Long) -> Unit,
    onAddFriend: (String, String?, FlowerType, Int, String?, String?, String?, String?, PreferredContactMethod?) -> Unit,
    onUpdateFriend: (Long, String, String?, FlowerType, Int, String?, String?, String?, String?, PreferredContactMethod?) -> Unit,
    onDeleteFriend: (Long) -> Unit,
    onSavePlan: (Long, String, String) -> Unit,
    onClearPlan: (Long) -> Unit,
    onCompleteFertilize: (Long) -> Unit,
    todayKey: String,
    waterPoints: Int,
) {
    var selectedBudId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editingBudId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val compact = maxWidth < 430.dp
        val selectedBud = friends.firstOrNull { it.id == selectedBudId }
        val editingBud = friends.firstOrNull { it.id == editingBudId }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(SkyTop, SkyBottom))),
        ) {
            if (!compact) {
                Image(
                    painter = painterResource(R.drawable.buds_bg),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth(),
                    contentScale = ContentScale.FillWidth,
                    alpha = 0.45f,
                )
            }

            LazyVerticalGrid(
                columns = if (compact) GridCells.Fixed(2) else GridCells.Adaptive(minSize = 132.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
                contentPadding = PaddingValues(
                    start = if (compact) 14.dp else 18.dp,
                    end = if (compact) 14.dp else 18.dp,
                    top = 18.dp,
                    bottom = 28.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 14.dp else 20.dp),
            ) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                    GardenHeader(compact = compact)
                }

                items(items = friends, key = { it.id }) { bud ->
                    FlowerTile(
                        bud = bud,
                        compact = compact,
                        onOpen = { selectedBudId = bud.id },
                    )
                }

                item {
                    AddBudTile(
                        compact = compact,
                        onClick = { showAddDialog = true },
                    )
                }
            }
        }

        if (selectedBud != null) {
            CareDialog(
                bud = selectedBud,
                compact = compact,
                todayKey = todayKey,
                waterPoints = waterPoints,
                onDismiss = { selectedBudId = null },
                onEdit = {
                    selectedBudId = null
                    editingBudId = selectedBud.id
                },
                onWaterThisWeek = { onWaterThisWeek(selectedBud.id) },
                onSavePlan = { date, note -> onSavePlan(selectedBud.id, date, note) },
                onClearPlan = { onClearPlan(selectedBud.id) },
                onCompleteFertilize = { onCompleteFertilize(selectedBud.id) },
            )
        }

        if (showAddDialog) {
            AddEditBudDialog(
                title = "Add a bud",
                compact = compact,
                initialBud = null,
                onDismiss = { showAddDialog = false },
                onSave = { name, nickname, type, seeEveryDays, phoneNumber, email, address, birthday, preferredContactMethod ->
                    onAddFriend(name, nickname, type, seeEveryDays, phoneNumber, email, address, birthday, preferredContactMethod)
                    showAddDialog = false
                },
                onDelete = null,
            )
        }

        if (editingBud != null) {
            AddEditBudDialog(
                title = "Edit bud",
                compact = compact,
                initialBud = editingBud,
                onDismiss = { editingBudId = null },
                onSave = { name, nickname, type, seeEveryDays, phoneNumber, email, address, birthday, preferredContactMethod ->
                    onUpdateFriend(editingBud.id, name, nickname, type, seeEveryDays, phoneNumber, email, address, birthday, preferredContactMethod)
                    editingBudId = null
                },
                onDelete = {
                    onDeleteFriend(editingBud.id)
                    editingBudId = null
                },
            )
        }
    }
}

@Composable
private fun GardenHeader(
    compact: Boolean,
) {
    Column(modifier = Modifier.padding(bottom = if (compact) 4.dp else 8.dp)) {
        Text(
            text = "buds ✿",
            style = if (compact) MaterialTheme.typography.headlineMedium else MaterialTheme.typography.headlineLarge,
            color = Sage,
            fontFamily = FontFamily.Cursive,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Plant friends as flowers. Water chats. Fertilize hangouts.",
            style = MaterialTheme.typography.bodyLarge,
            color = Sage.copy(alpha = 0.92f),
        )
    }
}

@Composable
private fun FlowerTile(
    bud: Friend,
    compact: Boolean,
    onOpen: () -> Unit,
) {
    val tilt = when ((bud.id % 3).toInt()) {
        0 -> -3f
        1 -> 2f
        else -> 0f
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(top = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Image(
            painter = painterResource(flowerImageForHealth(bud.flowerType, bud.health)),
            contentDescription = bud.name,
            modifier = Modifier
                .size(if (compact) 96.dp else 120.dp)
                .rotate(if (bud.health >= 50.0) tilt else 0f),
            contentScale = ContentScale.Fit,
        )

        Text(
            text = bud.name,
            style = MaterialTheme.typography.titleMedium,
            color = Ink,
            textAlign = TextAlign.Center,
        )

        HealthBar(
            health = bud.health,
            modifier = Modifier.width(if (compact) 96.dp else 112.dp),
        )

        Text(
            text = "See every ${bud.seeEveryDays} day${if (bud.seeEveryDays == 1) "" else "s"}",
            style = MaterialTheme.typography.bodyMedium,
            color = Sage.copy(alpha = 0.82f),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun AddBudTile(
    compact: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 162.dp else 190.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .border(2.dp, Sage.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "+",
                style = MaterialTheme.typography.headlineLarge,
                color = Sage.copy(alpha = 0.7f),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "add bud",
                style = MaterialTheme.typography.titleMedium,
                color = Sage.copy(alpha = 0.7f),
            )
        }
    }
}

@Composable
private fun HealthBar(
    health: Double,
    modifier: Modifier = Modifier,
) {
    val fillColor = when {
        health < 50.0 -> Color(0xFFB08080)
        health < 70.0 -> Color(0xFFB89A6A)
        else -> Color(0xFF9AAA94)
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(10.dp)
                .background(Color(0xFFF5F5F5), RoundedCornerShape(999.dp))
                .border(1.dp, fillColor, RoundedCornerShape(999.dp)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((health / 100.0).toFloat().coerceIn(0f, 1f))
                    .height(10.dp)
                    .background(fillColor, RoundedCornerShape(999.dp)),
            )
        }
        Text(
            text = "${health.toInt()}%",
            style = MaterialTheme.typography.bodyMedium,
            color = Sage,
        )
    }
}

@Composable
private fun CareDialog(
    bud: Friend,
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
    var tab by rememberSaveable(bud.id) { mutableStateOf("water") }
    var planDate by rememberSaveable(bud.id, bud.plannedDate) { mutableStateOf(bud.plannedDate ?: todayKey) }
    var planNote by rememberSaveable(bud.id, bud.planNote) { mutableStateOf(bud.planNote) }
    val uriHandler = LocalUriHandler.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.18f))
                .clickable(onClick = onDismiss),
            contentAlignment = if (compact) Alignment.BottomCenter else Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = if (compact) 360.dp else 420.dp)
                    .fillMaxWidth()
                    .clickable(enabled = false, onClick = {})
                    .navigationBarsPadding()
                    .padding(horizontal = if (compact) 16.dp else 24.dp, vertical = if (compact) 0.dp else 24.dp),
                shape = RoundedCornerShape(
                    topStart = 22.dp,
                    topEnd = 22.dp,
                    bottomStart = if (compact) 0.dp else 22.dp,
                    bottomEnd = if (compact) 0.dp else 22.dp,
                ),
                color = Cream,
                tonalElevation = 4.dp,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = bud.nickname?.takeIf { it.isNotBlank() }?.let { "${bud.name} \"$it\"" } ?: bud.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = Sage,
                        )
                        Button(
                            onClick = onEdit,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFEAF4E7),
                                contentColor = Sage,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            Text("Edit")
                        }
                    }

                    HealthBar(
                        health = bud.health,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    val metaLines = listOfNotNull(
                        bud.preferredContactMethod?.let { "Best with ${it.label.lowercase()}" },
                        bud.birthday?.takeIf { it.isNotBlank() }?.let { "Birthday $it" },
                    )
                    if (metaLines.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            metaLines.forEach { line ->
                                Text(
                                    text = line,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Sage.copy(alpha = 0.9f),
                                )
                            }
                        }
                    }

                    ContactActions(
                        phoneNumber = bud.phoneNumber,
                        email = bud.email,
                        address = bud.address,
                        onOpenPhone = {
                            bud.phoneNumber?.let { uriHandler.openUri("tel:${it.filterNot(Char::isWhitespace)}") }
                        },
                        onOpenEmail = {
                            bud.email?.let { uriHandler.openUri("mailto:$it") }
                        },
                        onOpenAddress = {
                            bud.address?.let { uriHandler.openUri("geo:0,0?q=${android.net.Uri.encode(it)}") }
                        },
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CareTab("💧 Water", tab == "water") { tab = "water" }
                        CareTab("🌱 Fertilize", tab == "fertilize") { tab = "fertilize" }
                    }

                    if (tab == "water") {
                        val chattedThisWeek = BudCare.isWaterAlreadyLoggedThisWeek(
                            bud.lastWaterWeekStartKey,
                            LocalDate.now(),
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Small drops of connection keep friendship from drying out.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Sage,
                            )
                            Text(
                                text = "Last logged chat: ${relativeDateLabel(bud.lastChattedAt, "not yet")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Ink,
                            )
                            Button(
                                onClick = onWaterThisWeek,
                                enabled = !chattedThisWeek,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFEAF2FF),
                                    contentColor = Color(0xFF1C398E),
                                    disabledContainerColor = Color(0xFFEAF2FF),
                                    disabledContentColor = Color(0xFF1C398E).copy(alpha = 0.55f),
                                ),
                            ) {
                                Text(
                                    text = if (chattedThisWeek) {
                                        "Chatted this week · already logged"
                                    } else {
                                        "Chatted this week · +$waterPoints health"
                                    },
                                )
                            }
                        }
                    } else {
                        val hasPlan = bud.plannedDate != null
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Biggest boost comes from seeing your bud in person.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Sage,
                            )
                            Text(
                                text = "Last seen: ${relativeDateLabel(bud.lastInPersonAt, "not yet")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Ink,
                            )

                            if (hasPlan) {
                                Surface(
                                    color = Color(0xFFEAF2FF),
                                    shape = RoundedCornerShape(16.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = "Planned ${bud.plannedDate}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Ink,
                                        )
                                        if (bud.planNote.isNotBlank()) {
                                            Text(
                                                text = bud.planNote,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = Ink.copy(alpha = 0.8f),
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = onCompleteFertilize,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Sage,
                                                    contentColor = Cream,
                                                ),
                                            ) {
                                                Text("We met")
                                            }
                                            Button(
                                                onClick = onClearPlan,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color.White,
                                                    contentColor = Ink,
                                                ),
                                            ) {
                                                Text("Clear")
                                            }
                                        }
                                    }
                                }
                            } else {
                                DatePickerField(
                                    value = planDate,
                                    onDateSelected = { planDate = it },
                                )
                                OutlinedTextField(
                                    value = planNote,
                                    onValueChange = { planNote = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Plan") },
                                    placeholder = { Text("Coffee, walk, game night...") },
                                    minLines = 3,
                                )
                                Button(
                                    onClick = { onSavePlan(planDate, planNote.trim()) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Sage,
                                        contentColor = Cream,
                                    ),
                                ) {
                                    Text("Save plan")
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
private fun CareTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Color.White else Color(0xFFF0F0F0),
            contentColor = if (selected) Ink else Sage,
        ),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(label)
    }
}

@Composable
private fun DatePickerField(
    value: String,
    onDateSelected: (String) -> Unit,
    label: String = "Visit date",
) {
    val context = LocalContext.current
    val initialDate = BudCare.parseLocalDateKey(value) ?: LocalDate.now()

    OutlinedTextField(
        value = value,
        onValueChange = { },
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        onDateSelected(BudCare.localDateKey(LocalDate.of(year, month + 1, dayOfMonth)))
                    },
                    initialDate.year,
                    initialDate.monthValue - 1,
                    initialDate.dayOfMonth,
                ).show()
            },
        readOnly = true,
        singleLine = true,
        label = { Text(label) },
    )
}

@Composable
private fun AddEditBudDialog(
    title: String,
    compact: Boolean,
    initialBud: Friend?,
    onDismiss: () -> Unit,
    onSave: (String, String?, FlowerType, Int, String?, String?, String?, String?, PreferredContactMethod?) -> Unit,
    onDelete: (() -> Unit)?,
) {
    var name by rememberSaveable(initialBud?.id) { mutableStateOf(initialBud?.name ?: "") }
    var nickname by rememberSaveable(initialBud?.id) { mutableStateOf(initialBud?.nickname.orEmpty()) }
    var flowerType by rememberSaveable(initialBud?.id) { mutableStateOf(initialBud?.flowerType ?: FlowerType.BLUE) }
    var phoneNumber by rememberSaveable(initialBud?.id) { mutableStateOf(initialBud?.phoneNumber.orEmpty()) }
    var email by rememberSaveable(initialBud?.id) { mutableStateOf(initialBud?.email.orEmpty()) }
    var address by rememberSaveable(initialBud?.id) { mutableStateOf(initialBud?.address.orEmpty()) }
    var birthday by rememberSaveable(initialBud?.id) { mutableStateOf(initialBud?.birthday ?: BudCare.todayKey()) }
    var preferredContactMethod by rememberSaveable(initialBud?.id) { mutableStateOf(initialBud?.preferredContactMethod) }
    var intervalParts by remember(initialBud?.id) {
        mutableStateOf(
            initialBud?.let { BudCare.seeEveryDaysToYmw(it.seeEveryDays) } ?: IntervalParts(0, 0, 1, 0),
        )
    }
    var showCustomCadence by rememberSaveable(initialBud?.id) {
        mutableStateOf(
            initialBud?.seeEveryDays?.let { it !in presetCadences.map(PresetCadence::days) } ?: false,
        )
    }
    var showOptionalDetails by rememberSaveable(initialBud?.id) {
        mutableStateOf(
            listOf(initialBud?.nickname, initialBud?.phoneNumber, initialBud?.email, initialBud?.address, initialBud?.birthday).any { !it.isNullOrBlank() } ||
                initialBud?.preferredContactMethod != null,
        )
    }

    val totalDays = remember(intervalParts) { BudCare.intervalTotalDays(intervalParts).coerceAtLeast(1) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.18f))
                .clickable(onClick = onDismiss),
            contentAlignment = if (compact) Alignment.BottomCenter else Alignment.Center,
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = if (compact) 380.dp else 520.dp)
                    .fillMaxWidth()
                    .fillMaxHeight(if (compact) 0.78f else 0.58f)
                    .clickable(enabled = false, onClick = {})
                    .navigationBarsPadding()
                    .padding(horizontal = if (compact) 16.dp else 24.dp, vertical = if (compact) 0.dp else 24.dp),
                shape = RoundedCornerShape(
                    topStart = 24.dp,
                    topEnd = 24.dp,
                    bottomStart = if (compact) 0.dp else 24.dp,
                    bottomEnd = if (compact) 0.dp else 24.dp,
                ),
                color = Cream,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = if (compact) 700.dp else 720.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = if (compact) 14.dp else 18.dp, vertical = if (compact) 12.dp else 18.dp),
                    verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp),
                ) {
                    Text(
                        text = title,
                        style = if (compact) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineMedium,
                        color = Sage,
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Name") },
                        placeholder = { Text("bud's name") },
                        singleLine = true,
                    )

                    FilterChip(
                        selected = showOptionalDetails,
                        onClick = { showOptionalDetails = !showOptionalDetails },
                        label = { Text(if (showOptionalDetails) "Hide optional details" else "Add optional details") },
                    )

                    if (showOptionalDetails) {
                        OutlinedTextField(
                            value = nickname,
                            onValueChange = { nickname = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Nickname") },
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Phone number") },
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Email") },
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Address") },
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
                                FilterChip(
                                    selected = preferredContactMethod == option,
                                    onClick = {
                                        preferredContactMethod = if (preferredContactMethod == option) null else option
                                    },
                                    label = { Text(option.label) },
                                )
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FlowerCatalog.forEach { flower ->
                                Surface(
                                    modifier = Modifier.clickable { flowerType = flower.type },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (flowerType == flower.type) Color(0xFFECFDF5) else Color(0xFFF8F8F8),
                                    border = androidx.compose.foundation.BorderStroke(
                                        2.dp,
                                        if (flowerType == flower.type) LeafGreen else Color(0xFFE5E5E5),
                                    ),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Image(
                                            painter = painterResource(flower.healthyRes),
                                            contentDescription = flower.label,
                                            modifier = Modifier.size(60.dp),
                                        )
                                        Text(
                                            text = flower.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Ink,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(0.dp))
                            }
                        }
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            FlowerCatalog.forEach { flower ->
                                Surface(
                                    modifier = Modifier.clickable { flowerType = flower.type },
                                    shape = RoundedCornerShape(18.dp),
                                    color = if (flowerType == flower.type) Color(0xFFECFDF5) else Color(0xFFF8F8F8),
                                    border = androidx.compose.foundation.BorderStroke(
                                        2.dp,
                                        if (flowerType == flower.type) LeafGreen else Color(0xFFE5E5E5),
                                    ),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Image(
                                            painter = painterResource(flower.healthyRes),
                                            contentDescription = flower.label,
                                            modifier = Modifier.size(96.dp),
                                        )
                                        Text(
                                            text = flower.label,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Ink,
                                        )
                                    }
                                }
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
                            FilterChip(
                                selected = !showCustomCadence && totalDays == preset.days,
                                onClick = {
                                    intervalParts = preset.parts
                                    showCustomCadence = false
                                },
                                label = { Text(preset.label) },
                            )
                        }
                        FilterChip(
                            selected = showCustomCadence,
                            onClick = { showCustomCadence = !showCustomCadence },
                            label = { Text("Custom") },
                        )
                    }

                    if (showCustomCadence) {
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
                        style = MaterialTheme.typography.bodyLarge,
                        color = Sage,
                    )

                    HorizontalDivider(color = Color(0xFFE7E7E7))

                    Button(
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
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF356D6C),
                            contentColor = Cream,
                        ),
                    ) {
                        Text(if (initialBud == null) "Add" else "Save")
                    }

                    if (onDelete != null) {
                        Button(
                            onClick = onDelete,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFF1F2),
                                contentColor = PetalPink,
                            ),
                        ) {
                            Text("Delete friend")
                        }
                    }
                }
            }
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
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = action),
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF8F8F8),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E5E5)),
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        color = Sage,
                    )
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Ink,
                    )
                }
            }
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
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFF8F8F8),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E5E5)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = Sage,
                )
                Text(
                    text = value.toString(),
                    style = MaterialTheme.typography.titleMedium,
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
    Button(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp),
        modifier = Modifier.size(36.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = Ink,
        ),
    ) {
        Text(label)
    }
}

private fun relativeDateLabel(value: String?, empty: String): String {
    if (value == null) return empty
    val today = LocalDate.now()
    val date = BudCare.parseLocalDateKey(value) ?: return value
    val diff = BudCare.diffCalendarDays(value, today)
    return when {
        value == BudCare.localDateKey(today) -> "today"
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

private fun cadenceSummary(totalDays: Int): String = when (totalDays) {
    3 -> "Every few days"
    7 -> "Every week"
    14 -> "Every 2 weeks"
    30 -> "Every month"
    else -> "About every $totalDays days"
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun GardenPreview() {
    FlowerFriendsTheme {
        GardenScreen(
            friends = listOf(
                Friend(
                    id = 1,
                    name = "Maya",
                    nickname = "May",
                    flowerType = FlowerType.DAFFODIL,
                    seeEveryDays = 7,
                    health = 58.0,
                    healthUpdatedAt = BudCare.todayKey(),
                    phoneNumber = "+31612345678",
                    email = "maya@example.com",
                    address = "Nieuwmarkt 1, Amsterdam",
                    birthday = "1996-05-18",
                    preferredContactMethod = PreferredContactMethod.TEXT,
                    lastInPersonAt = null,
                    plannedDate = null,
                    planNote = "",
                    lastChattedAt = BudCare.todayKey(),
                    lastWaterWeekStartKey = BudCare.todayKey(),
                ),
                Friend(
                    id = 2,
                    name = "Rin",
                    nickname = null,
                    flowerType = FlowerType.DAISY,
                    seeEveryDays = 5,
                    health = 42.0,
                    healthUpdatedAt = BudCare.todayKey(),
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
            onAddFriend = { _, _, _, _, _, _, _, _, _ -> },
            onUpdateFriend = { _, _, _, _, _, _, _, _, _, _ -> },
            onDeleteFriend = {},
            onSavePlan = { _, _, _ -> },
            onClearPlan = {},
            onCompleteFertilize = {},
            todayKey = BudCare.todayKey(),
            waterPoints = BudCare.waterPointsThisWeek(),
        )
    }
}
