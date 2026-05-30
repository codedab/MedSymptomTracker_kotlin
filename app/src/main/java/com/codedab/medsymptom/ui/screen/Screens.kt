package com.codedab.medsymptom.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.codedab.medsymptom.domain.model.FrequencyUnit
import com.codedab.medsymptom.domain.model.Severity
import com.codedab.medsymptom.domain.model.Symptom
import com.codedab.medsymptom.domain.model.VitalSign
import com.codedab.medsymptom.domain.model.VitalType
import com.codedab.medsymptom.ui.DashboardViewModel
import com.codedab.medsymptom.ui.MedicationViewModel
import com.codedab.medsymptom.ui.SymptomViewModel
import com.codedab.medsymptom.ui.VitalViewModel

// ── DashboardScreen ───────────────────────────────────────────────────────────

@Composable
fun DashboardScreen(vm: DashboardViewModel = hiltViewModel()) {
    val state by vm.uiState.collectAsState()

    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                "Health Dashboard",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard(
                    "Symptoms",
                    state.symptomCount.toString(),
                    Icons.Default.MonitorHeart,
                    Modifier.weight(1f),
                )
                SummaryCard(
                    "Medications",
                    state.medicationCount.toString(),
                    Icons.Default.Medication,
                    Modifier.weight(1f),
                )
                SummaryCard(
                    "Reminders",
                    state.activeReminders.size.toString(),
                    Icons.Default.Alarm,
                    Modifier.weight(1f),
                )
            }
        }
        if (state.recentSymptoms.isNotEmpty()) {
            item { SectionHeader("Recent Symptoms") }
            items(state.recentSymptoms) { symptom ->
                SymptomListItem(symptom = symptom, onDelete = {})
            }
        }
        if (state.recentVitals.isNotEmpty()) {
            item { SectionHeader("Recent Vitals") }
            items(state.recentVitals) { vital ->
                VitalListItem(vital = vital, onDelete = {})
            }
        }
    }
}

@Composable
fun SummaryCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Card(modifier) {
        Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(vertical = 4.dp),
    )
}

// ── SymptomScreen ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SymptomScreen(vm: SymptomViewModel = hiltViewModel()) {
    val state by vm.uiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Symptoms") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, "Add Symptom")
            }
        },
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        } else if (state.symptoms.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No symptoms recorded yet. Tap + to add one.")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                items(state.symptoms, key = { it.id }) { symptom ->
                    SymptomListItem(symptom = symptom, onDelete = { vm.deleteSymptom(symptom) })
                    HorizontalDivider()
                }
            }
        }
    }

    if (showDialog) {
        AddSymptomDialog(
            onDismiss = { showDialog = false },
            onAdd = { name, severity, notes ->
                vm.addSymptom(name, severity, notes)
                showDialog = false
            },
        )
    }
}

@Composable
fun SymptomListItem(
    symptom: Symptom,
    onDelete: () -> Unit,
) {
    ListItem(
        headlineContent = { Text(symptom.name) },
        supportingContent = {
            Text("${symptom.severity.label} • ${symptom.recordedAt.date}")
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SeverityChip(symptom.severity)
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                }
            }
        },
    )
}

@Composable
fun SeverityChip(severity: Severity) {
    val color =
        when (severity) {
            Severity.MILD -> MaterialTheme.colorScheme.tertiary
            Severity.MODERATE -> MaterialTheme.colorScheme.secondary
            Severity.SEVERE -> MaterialTheme.colorScheme.error
            Severity.CRITICAL -> MaterialTheme.colorScheme.error
        }
    AssistChip(
        onClick = {},
        label = { Text(severity.label, style = MaterialTheme.typography.labelSmall) },
        colors = AssistChipDefaults.assistChipColors(containerColor = color.copy(alpha = 0.15f)),
    )
}

@Composable
fun AddSymptomDialog(
    onDismiss: () -> Unit,
    onAdd: (String, Severity, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var severity by remember { mutableStateOf(Severity.MILD) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Symptom") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Symptom name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Severity", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Severity.values().forEach { s ->
                        FilterChip(
                            selected = severity == s,
                            onClick = { severity = s },
                            label = { Text(s.label, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (name.isNotBlank()) onAdd(name, severity, notes) }) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

// ── MedicationScreen ──────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicationScreen(vm: MedicationViewModel = hiltViewModel()) {
    val state by vm.uiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Medications") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, "Add Medication")
            }
        },
    ) { padding ->
        if (state.medications.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No medications added yet.")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                items(state.medications, key = { it.id }) { med ->
                    ListItem(
                        headlineContent = { Text(med.name) },
                        supportingContent = { Text("${med.dosage} every ${med.frequencyValue} ${med.frequencyUnit.name.lowercase()}") },
                        trailingContent = {
                            IconButton(onClick = { vm.deleteMedication(med) }) {
                                Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                            }
                        },
                    )
                    HorizontalDivider()
                }
            }
        }
    }

    if (showDialog) {
        AddMedicationDialog(
            onDismiss = { showDialog = false },
            onAdd = { name, dosage, freqVal, freqUnit, notes ->
                vm.addMedication(name, dosage, freqVal, freqUnit, notes)
                showDialog = false
            },
        )
    }
}

@Composable
fun AddMedicationDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, Int, FrequencyUnit, String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var freqValue by remember { mutableStateOf("8") }
    var freqUnit by remember { mutableStateOf(FrequencyUnit.HOURS) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Medication") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Medication name") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it },
                    label = { Text("Dosage (e.g. 500mg)") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = freqValue,
                        onValueChange = { freqValue = it },
                        label = { Text("Every") },
                        modifier = Modifier.weight(1f),
                    )
                    Column(Modifier.weight(1f)) {
                        FrequencyUnit.values().forEach { u ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = freqUnit == u, onClick = { freqUnit = u })
                                Text(u.name.lowercase().replaceFirstChar { it.uppercase() })
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank() && dosage.isNotBlank()) {
                    onAdd(name, dosage, freqValue.toIntOrNull() ?: 8, freqUnit, notes)
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

// ── VitalScreen ───────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VitalScreen(vm: VitalViewModel = hiltViewModel()) {
    val state by vm.uiState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Vital Signs") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, "Add Vital")
            }
        },
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            items(state.vitals, key = { it.id }) { vital ->
                VitalListItem(vital = vital, onDelete = { vm.deleteVital(vital) })
                HorizontalDivider()
            }
        }
    }

    if (showDialog) {
        AddVitalDialog(
            onDismiss = { showDialog = false },
            onAdd = { type, value, notes ->
                vm.addVital(type, value, notes)
                showDialog = false
            },
        )
    }
}

@Composable
fun VitalListItem(
    vital: VitalSign,
    onDelete: () -> Unit,
) {
    ListItem(
        headlineContent = { Text(vital.type.displayName) },
        supportingContent = { Text("${vital.value} ${vital.type.unit} • ${vital.recordedAt.date}") },
        trailingContent = {
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
            }
        },
    )
}

@Composable
fun AddVitalDialog(
    onDismiss: () -> Unit,
    onAdd: (VitalType, String, String) -> Unit,
) {
    var selectedType by remember { mutableStateOf(VitalType.HEART_RATE) }
    var value by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Vital Sign") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                    OutlinedTextField(
                        value = selectedType.displayName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Type") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        VitalType.values().forEach { type ->
                            DropdownMenuItem(
                                text = { Text(type.displayName) },
                                onClick = {
                                    selectedType = type
                                    expanded = false
                                },
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text("Value (${selectedType.unit})") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (value.isNotBlank()) onAdd(selectedType, value, notes) }) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

// ── ReminderScreen ────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderScreen() {
    Scaffold(topBar = { TopAppBar(title = { Text("Reminders") }) }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    Icons.Default.Alarm,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text("Reminders are scheduled via WorkManager", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "They fire even when the app is closed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
