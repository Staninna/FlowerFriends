package com.staninna.flowerfriends.ui.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.staninna.flowerfriends.domain.model.FlowerType
import com.staninna.flowerfriends.ui.theme.Cream
import com.staninna.flowerfriends.ui.theme.Ink
import com.staninna.flowerfriends.ui.theme.LeafGreen
import com.staninna.flowerfriends.ui.theme.SkyBottom
import com.staninna.flowerfriends.ui.theme.SkyTop

@Composable
fun EditFriendScreen(
    onSave: (name: String, flowerType: FlowerType, intervalDays: Int, notes: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var flowerType by remember { mutableStateOf(FlowerType.DAISY) }
    var intervalDays by remember { mutableIntStateOf(7) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyTop, SkyBottom))),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Plant new friend",
                style = MaterialTheme.typography.headlineMedium,
                color = Ink,
            )
            Text(
                text = "Quick setup. Cute flower. Reasonable cadence.",
                style = MaterialTheme.typography.bodyLarge,
                color = Ink.copy(alpha = 0.78f),
            )

            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Cream.copy(alpha = 0.96f),
                shadowElevation = 4.dp,
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Name") },
                        singleLine = true,
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Flower",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink,
                        )
                        FlowRowWrap {
                            FlowerType.entries.forEach { type ->
                                FilterChip(
                                    selected = flowerType == type,
                                    onClick = { flowerType = type },
                                    label = {
                                        Text(type.name.lowercase().replaceFirstChar { it.titlecase() })
                                    },
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Water cadence",
                            style = MaterialTheme.typography.titleMedium,
                            color = Ink,
                        )
                        FlowRowWrap {
                            listOf(3, 7, 14, 30).forEach { days ->
                                FilterChip(
                                    selected = intervalDays == days,
                                    onClick = { intervalDays = days },
                                    label = { Text(labelForDays(days)) },
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Notes") },
                        minLines = 3,
                    )

                    Button(
                        onClick = {
                            onSave(
                                name.trim(),
                                flowerType,
                                intervalDays,
                                notes.trim(),
                            )
                        },
                        enabled = name.isNotBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LeafGreen,
                            contentColor = Cream,
                        ),
                        contentPadding = PaddingValues(vertical = 14.dp),
                    ) {
                        Text("Plant friend")
                    }
                }
            }
        }
    }
}

@Composable
private fun FlowRowWrap(
    content: @Composable androidx.compose.foundation.layout.FlowRowScope.() -> Unit,
) {
    androidx.compose.foundation.layout.FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

private fun labelForDays(days: Int): String = when (days) {
    3 -> "Few days"
    7 -> "Weekly"
    14 -> "2 weeks"
    30 -> "Monthly"
    else -> "$days days"
}
