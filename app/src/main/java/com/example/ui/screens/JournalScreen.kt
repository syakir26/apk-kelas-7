package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.DateUtilsId
import com.example.data.JournalEntryEntity
import com.example.ui.ClassAdminUiState
import com.example.ui.components.AdminCard
import com.example.ui.components.ConfirmDangerDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueSoft
import com.example.ui.theme.AccentRed
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentTealSoft
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandEmeraldDark
import com.example.ui.theme.BrandMintPale
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun JournalScreen(
    state: ClassAdminUiState,
    onSaveEntry: (JournalEntryEntity) -> Unit,
    onToggleDone: (JournalEntryEntity) -> Unit,
    onDeleteEntry: (JournalEntryEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val currentType = when (selectedTab) {
        0 -> "RAPAT"
        1 -> "PROKER"
        else -> "CHECKLIST"
    }

    var editingEntry by remember { mutableStateOf<JournalEntryEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var deletingEntry by remember { mutableStateOf<JournalEntryEntity?>(null) }

    val items = remember(state.journalEntries, currentType) {
        state.journalEntries.filter { it.entryType == currentType }
    }
    val doneCount = items.count { it.isDone }
    val progress = if (items.isNotEmpty()) doneCount.toFloat() / items.size.toFloat() else 0f

    Box(modifier = modifier.fillMaxSize().testTag("journal_screen")) {
        Column(modifier = Modifier.fillMaxSize()) {
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = BrandEmerald
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Rapat") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Proker") })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Checklist") })
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    AdminCard(containerColor = BrandMintPale) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = when (currentType) {
                                        "RAPAT" -> "Agenda & Notulen Rapat"
                                        "PROKER" -> "Program Kerja Semester"
                                        else -> "Checklist Administrasi"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BrandEmeraldDark
                                )
                                Text(
                                    text = "$doneCount dari ${items.size} item selesai",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Text(
                                text = "${(progress * 100).toInt()}%",
                                style = MaterialTheme.typography.titleLarge,
                                color = BrandEmerald
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            color = BrandEmerald,
                            trackColor = Color.White,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                        )
                    }
                }

                if (items.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Belum ada data",
                            message = "Tambahkan agenda rapat, program kerja, atau checklist rapor/leger.",
                            icon = if (currentType == "CHECKLIST") Icons.Outlined.AssignmentTurnedIn else Icons.Outlined.EventNote,
                            actionText = "Tambah Item",
                            onAction = {
                                editingEntry = null
                                showDialog = true
                            }
                        )
                    }
                } else {
                    items(items, key = { it.id }) { entry ->
                        AdminCard(contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Checkbox(
                                    checked = entry.isDone,
                                    onCheckedChange = { onToggleDone(entry) },
                                    colors = CheckboxDefaults.colors(checkedColor = BrandEmerald)
                                )
                                Spacer(Modifier.width(4.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusPill(
                                            text = if (entry.isDone) "Selesai" else entry.status,
                                            textColor = when {
                                                entry.isDone || entry.status == "Selesai" -> AccentTeal
                                                entry.status == "Berjalan" -> AccentAmber
                                                else -> AccentBlue
                                            },
                                            bgColor = when {
                                                entry.isDone || entry.status == "Selesai" -> AccentTealSoft
                                                entry.status == "Berjalan" -> AccentAmberSoft
                                                else -> AccentBlueSoft
                                            }
                                        )
                                        Text(
                                            text = entry.date,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = entry.title,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            textDecoration = if (entry.isDone) TextDecoration.LineThrough else TextDecoration.None
                                        ),
                                        color = if (entry.isDone) TextMuted else TextPrimary
                                    )
                                    if (entry.summary.isNotBlank()) {
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = entry.summary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    if (entry.pic.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "PJ: ${entry.pic}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = BrandEmeraldDark
                                        )
                                    }
                                }
                                Column {
                                    IconButton(onClick = {
                                        editingEntry = entry
                                        showDialog = true
                                    }) {
                                        Icon(Icons.Outlined.Edit, "Ubah item", tint = BrandEmerald)
                                    }
                                    IconButton(onClick = { deletingEntry = entry }) {
                                        Icon(Icons.Outlined.Delete, "Hapus item", tint = AccentRed)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingEntry = null
                showDialog = true
            },
            containerColor = BrandEmerald,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_journal_fab")
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Tambah agenda/proker/checklist")
        }
    }

    if (showDialog) {
        JournalFormDialog(
            entryType = currentType,
            initial = editingEntry,
            onDismiss = { showDialog = false },
            onSave = {
                onSaveEntry(it)
                showDialog = false
            }
        )
    }

    deletingEntry?.let { entry ->
        ConfirmDangerDialog(
            title = "Hapus Item?",
            message = "'${entry.title}' akan dihapus permanen.",
            confirmText = "Hapus",
            onConfirm = {
                onDeleteEntry(entry)
                deletingEntry = null
            },
            onDismiss = { deletingEntry = null }
        )
    }
}

@Composable
private fun JournalFormDialog(
    entryType: String,
    initial: JournalEntryEntity?,
    onDismiss: () -> Unit,
    onSave: (JournalEntryEntity) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var date by remember { mutableStateOf(initial?.date ?: DateUtilsId.todayIso()) }
    var summary by remember { mutableStateOf(initial?.summary ?: "") }
    var pic by remember { mutableStateOf(initial?.pic ?: "Wali Kelas") }
    var status by remember { mutableStateOf(initial?.status ?: "Terjadwal") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val typeTitle = when (entryType) {
        "RAPAT" -> "Notulen / Agenda Rapat"
        "PROKER" -> "Program Kerja"
        else -> "Checklist Administrasi"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah $typeTitle" else "Edit $typeTitle") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (errorMsg != null) {
                    Text(errorMsg!!, color = AccentRed, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul / Kegiatan *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Tanggal / Target Waktu *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = summary,
                    onValueChange = { summary = it },
                    label = { Text("Ringkasan / Notulen / Catatan") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pic,
                    onValueChange = { pic = it },
                    label = { Text("Penanggung Jawab (PJ)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Status", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Terjadwal", "Berjalan", "Selesai").forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                onClick = {
                    if (title.isBlank() || date.isBlank()) {
                        errorMsg = "Judul dan tanggal/target wajib diisi."
                    } else {
                        onSave(
                            JournalEntryEntity(
                                id = initial?.id ?: "",
                                entryType = initial?.entryType ?: entryType,
                                title = title.trim(),
                                date = date.trim(),
                                summary = summary.trim(),
                                pic = pic.trim(),
                                status = status,
                                isDone = status == "Selesai"
                            )
                        )
                    }
                }
            ) { Text("Simpan") }
        }
    )
}
