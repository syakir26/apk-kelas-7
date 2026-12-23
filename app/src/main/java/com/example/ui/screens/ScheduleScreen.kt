package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import com.example.data.DateUtilsId
import com.example.data.PicketEntity
import com.example.data.ScheduleSlotEntity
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
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandEmeraldDark
import com.example.ui.theme.BrandMintPale
import com.example.ui.theme.BrandMintSoft
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ScheduleScreen(
    state: ClassAdminUiState,
    onSaveSlot: (ScheduleSlotEntity) -> Unit,
    onDeleteSlot: (ScheduleSlotEntity) -> Unit,
    onSavePicket: (PicketEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedDay by remember { mutableIntStateOf(1) }

    var editingSlot by remember { mutableStateOf<ScheduleSlotEntity?>(null) }
    var showSlotDialog by remember { mutableStateOf(false) }
    var deletingSlot by remember { mutableStateOf<ScheduleSlotEntity?>(null) }

    var editingPicket by remember { mutableStateOf<PicketEntity?>(null) }

    val daySlots = remember(state.schedules, selectedDay) {
        state.schedules.filter { it.dayOfWeek == selectedDay }.sortedBy { it.periodOrder }
    }

    Box(modifier = modifier.fillMaxSize().testTag("schedule_screen")) {
        Column(modifier = Modifier.fillMaxSize()) {
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = BrandEmerald
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Jadwal Pelajaran") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Jadwal Piket") }
                )
            }

            if (selectedTab == 0) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (1..5).forEach { dow ->
                            FilterChip(
                                selected = selectedDay == dow,
                                onClick = { selectedDay = dow },
                                label = { Text(DateUtilsId.dayName(dow)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = BrandEmerald,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 92.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (daySlots.isEmpty()) {
                            item {
                                EmptyStateCard(
                                    title = "Jadwal ${DateUtilsId.dayName(selectedDay)} kosong",
                                    message = "Tambahkan jam pelajaran, istirahat, atau kegiatan khusus.",
                                    icon = Icons.Outlined.Schedule,
                                    actionText = "Tambah Slot",
                                    onAction = {
                                        editingSlot = null
                                        showSlotDialog = true
                                    }
                                )
                            }
                        } else {
                            items(daySlots, key = { it.id }) { slot ->
                                val isRest = slot.isBreak && slot.breakLabel.contains("Istirahat", true)
                                val isSpecial = slot.isBreak && !isRest
                                val bgColor = when {
                                    isRest -> Color(0xFFFFFBF0)
                                    isSpecial -> BrandMintPale
                                    else -> MaterialTheme.colorScheme.surface
                                }
                                AdminCard(containerColor = bgColor, contentPadding = PaddingValues(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            color = when {
                                                isRest -> AccentAmberSoft
                                                isSpecial -> BrandMintSoft
                                                else -> AccentBlueSoft
                                            },
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier.size(40.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isRest) {
                                                    Icon(Icons.Outlined.Coffee, "Istirahat", tint = AccentAmber, modifier = Modifier.size(20.dp))
                                                } else if (isSpecial) {
                                                    Icon(Icons.Outlined.Flag, "Kegiatan khusus", tint = BrandEmerald, modifier = Modifier.size(20.dp))
                                                } else {
                                                    Text(
                                                        text = "#${slot.periodOrder}",
                                                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono),
                                                        color = AccentBlue
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Text(
                                                    text = slot.timeRange,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontWeight = FontWeight.SemiBold),
                                                    color = BrandEmeraldDark
                                                )
                                                if (slot.isBreak) {
                                                    StatusPill(
                                                        text = slot.breakLabel.ifBlank { "Istirahat" },
                                                        textColor = if (isRest) AccentAmber else BrandEmeraldDark,
                                                        bgColor = if (isRest) AccentAmberSoft else BrandMintSoft
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = slot.subject,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = TextPrimary
                                            )
                                            if (slot.teacherName.isNotBlank()) {
                                                Text(
                                                    text = slot.teacherName,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                        IconButton(onClick = {
                                            editingSlot = slot
                                            showSlotDialog = true
                                        }) {
                                            Icon(Icons.Outlined.Edit, "Ubah slot", tint = BrandEmerald)
                                        }
                                        IconButton(onClick = { deletingSlot = slot }) {
                                            Icon(Icons.Outlined.Delete, "Hapus slot", tint = AccentRed)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Picket tab
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        AdminCard(containerColor = BrandMintPale) {
                            Text(
                                text = "Jadwal Piket Kebersihan Kelas ${state.settings.className}",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrandEmeraldDark
                            )
                            Text(
                                text = "Setiap kelompok wajib hadir 15 menit lebih awal untuk menjaga kerapian ruang kelas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    items((1..5).toList(), key = { it }) { dow ->
                        val picket = state.pickets.find { it.dayOfWeek == dow }
                            ?: PicketEntity("pk-$dow", "VII-9", dow, "", "", "")
                        AdminCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    color = BrandMintSoft,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(42.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Outlined.CleaningServices, "Piket", tint = BrandEmerald, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = DateUtilsId.dayName(dow),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BrandEmeraldDark
                                    )
                                    if (picket.coordinator.isNotBlank()) {
                                        Text(
                                            text = "Koordinator: ${picket.coordinator}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = BrandEmerald
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = picket.membersText.ifBlank { "Belum ada anggota piket." },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextPrimary
                                    )
                                    if (picket.tasks.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Tugas: ${picket.tasks}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }
                                }
                                IconButton(onClick = { editingPicket = picket }) {
                                    Icon(Icons.Outlined.Edit, "Ubah piket ${DateUtilsId.dayName(dow)}", tint = BrandEmerald)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedTab == 0) {
            FloatingActionButton(
                onClick = {
                    editingSlot = null
                    showSlotDialog = true
                },
                containerColor = BrandEmerald,
                contentColor = Color.White,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Tambah jadwal pelajaran")
            }
        }
    }

    if (showSlotDialog) {
        ScheduleSlotDialog(
            dayOfWeek = selectedDay,
            nextOrder = (daySlots.maxOfOrNull { it.periodOrder } ?: 0) + 1,
            initial = editingSlot,
            onDismiss = { showSlotDialog = false },
            onSave = {
                onSaveSlot(it)
                showSlotDialog = false
            }
        )
    }

    deletingSlot?.let { slot ->
        ConfirmDangerDialog(
            title = "Hapus Slot Jadwal?",
            message = "${slot.subject} (${slot.timeRange}) akan dihapus dari hari ${DateUtilsId.dayName(slot.dayOfWeek)}.",
            confirmText = "Hapus",
            onConfirm = {
                onDeleteSlot(slot)
                deletingSlot = null
            },
            onDismiss = { deletingSlot = null }
        )
    }

    editingPicket?.let { picket ->
        PicketEditDialog(
            picket = picket,
            onDismiss = { editingPicket = null },
            onSave = {
                onSavePicket(it)
                editingPicket = null
            }
        )
    }
}

@Composable
private fun ScheduleSlotDialog(
    dayOfWeek: Int,
    nextOrder: Int,
    initial: ScheduleSlotEntity?,
    onDismiss: () -> Unit,
    onSave: (ScheduleSlotEntity) -> Unit
) {
    var timeRange by remember { mutableStateOf(initial?.timeRange ?: "07:00 - 07:40") }
    var subject by remember { mutableStateOf(initial?.subject ?: "") }
    var teacher by remember { mutableStateOf(initial?.teacherName ?: "") }
    var orderText by remember { mutableStateOf((initial?.periodOrder ?: nextOrder).toString()) }
    var isBreak by remember { mutableStateOf(initial?.isBreak ?: false) }
    var breakLabel by remember { mutableStateOf(initial?.breakLabel ?: "Istirahat") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Jadwal ${DateUtilsId.dayName(dayOfWeek)}" else "Edit Jadwal") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (errorMsg != null) {
                    Text(errorMsg!!, color = AccentRed, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = timeRange,
                    onValueChange = { timeRange = it },
                    label = { Text("Jam (mis. 07:40 - 09:00) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Mata Pelajaran / Kegiatan *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = teacher,
                    onValueChange = { teacher = it },
                    label = { Text("Guru Pengampu / Pembina") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = orderText,
                    onValueChange = { orderText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Urutan Jam") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isBreak, onCheckedChange = { isBreak = it })
                    Text("Tandai sebagai Istirahat / Kegiatan Khusus", style = MaterialTheme.typography.bodySmall)
                }
                if (isBreak) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Istirahat", "Kegiatan Khusus").forEach { lbl ->
                            FilterChip(
                                selected = breakLabel == lbl,
                                onClick = { breakLabel = lbl },
                                label = { Text(lbl) }
                            )
                        }
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                onClick = {
                    if (timeRange.isBlank() || subject.isBlank()) {
                        errorMsg = "Jam dan nama mata pelajaran/kegiatan wajib diisi."
                    } else {
                        onSave(
                            ScheduleSlotEntity(
                                id = initial?.id ?: "",
                                dayOfWeek = initial?.dayOfWeek ?: dayOfWeek,
                                periodOrder = orderText.toIntOrNull() ?: nextOrder,
                                timeRange = timeRange.trim(),
                                subject = subject.trim(),
                                teacherName = teacher.trim(),
                                isBreak = isBreak,
                                breakLabel = if (isBreak) breakLabel else ""
                            )
                        )
                    }
                }
            ) { Text("Simpan") }
        }
    )
}

@Composable
private fun PicketEditDialog(
    picket: PicketEntity,
    onDismiss: () -> Unit,
    onSave: (PicketEntity) -> Unit
) {
    var coordinator by remember { mutableStateOf(picket.coordinator) }
    var members by remember { mutableStateOf(picket.membersText) }
    var tasks by remember { mutableStateOf(picket.tasks) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Piket ${DateUtilsId.dayName(picket.dayOfWeek)}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = coordinator,
                    onValueChange = { coordinator = it },
                    label = { Text("Koordinator Hari") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = members,
                    onValueChange = { members = it },
                    label = { Text("Daftar Anggota Piket") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tasks,
                    onValueChange = { tasks = it },
                    label = { Text("Rincian Tugas") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                onClick = {
                    onSave(
                        picket.copy(
                            coordinator = coordinator.trim(),
                            membersText = members.trim(),
                            tasks = tasks.trim()
                        )
                    )
                }
            ) { Text("Simpan") }
        }
    )
}
