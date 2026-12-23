package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.DateUtilsId
import com.example.data.StudentEntity
import com.example.ui.ClassAdminUiState
import com.example.ui.components.AdminCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InitialAvatar
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueSoft
import com.example.ui.theme.AccentRed
import com.example.ui.theme.AccentRedSoft
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentTealSoft
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandEmeraldDark
import com.example.ui.theme.BrandMintPale
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AttendanceScreen(
    state: ClassAdminUiState,
    onChangeDate: (String) -> Unit,
    onChangeMonth: (String) -> Unit,
    onSetStatus: (date: String, studentId: String, status: String, note: String) -> Unit,
    onMarkAllPresent: (date: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var studentFilter by remember { mutableStateOf("") }
    var noteDialogTarget by remember { mutableStateOf<Pair<StudentEntity, String>?>(null) }

    val activeStudents = state.activeStudents
    val dateRecords = remember(state.attendance, state.selectedAttendanceDate) {
        state.attendance.filter { it.date == state.selectedAttendanceDate }.associateBy { it.studentId }
    }

    val hCount = dateRecords.values.count { it.status == "H" }
    val sCount = dateRecords.values.count { it.status == "S" }
    val iCount = dateRecords.values.count { it.status == "I" }
    val aCount = dateRecords.values.count { it.status == "A" }

    val filteredStudents = remember(activeStudents, studentFilter) {
        val q = studentFilter.trim().lowercase()
        if (q.isEmpty()) activeStudents
        else activeStudents.filter { it.name.lowercase().contains(q) || it.nis.contains(q) }
    }

    Column(modifier = modifier.fillMaxSize().testTag("attendance_screen")) {
        SecondaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = BrandEmerald
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Input Harian") },
                modifier = Modifier.testTag("tab_attendance_daily")
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Rekap Bulanan") },
                modifier = Modifier.testTag("tab_attendance_recap")
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    AdminCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = { onChangeDate(DateUtilsId.shiftDateIso(state.selectedAttendanceDate, -1)) }) {
                                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "Hari sebelumnya")
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = DateUtilsId.formatFullDate(state.selectedAttendanceDate),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = BrandEmeraldDark
                                )
                                Text(
                                    text = if (state.selectedAttendanceDate == DateUtilsId.todayIso()) "Hari Ini" else state.selectedAttendanceDate,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                    color = TextMuted
                                )
                            }
                            IconButton(onClick = { onChangeDate(DateUtilsId.shiftDateIso(state.selectedAttendanceDate, 1)) }) {
                                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = "Hari berikutnya")
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MiniStatChip("Hadir", hCount, AccentTeal, AccentTealSoft, Modifier.weight(1f))
                            MiniStatChip("Sakit", sCount, AccentAmber, AccentAmberSoft, Modifier.weight(1f))
                            MiniStatChip("Izin", iCount, AccentBlue, AccentBlueSoft, Modifier.weight(1f))
                            MiniStatChip("Alpa", aCount, AccentRed, AccentRedSoft, Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { onMarkAllPresent(state.selectedAttendanceDate) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("mark_all_present_button")
                        ) {
                            Icon(Icons.Outlined.DoneAll, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Tandai Semua Hadir (${activeStudents.size} Siswa)")
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = studentFilter,
                        onValueChange = { studentFilter = it },
                        placeholder = { Text("Filter nama atau NIS siswa...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Filter siswa") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (filteredStudents.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "Belum ada siswa aktif",
                            message = "Tambahkan siswa berstatus Aktif di menu Data Siswa.",
                            icon = Icons.Outlined.FactCheck
                        )
                    }
                } else {
                    items(filteredStudents, key = { it.id }) { student ->
                        val rec = dateRecords[student.id]
                        val currentStatus = rec?.status ?: ""
                        AdminCard(contentPadding = PaddingValues(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                InitialAvatar(name = student.name, sizeDp = 36)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(student.name, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        text = if (!rec?.note.isNullOrBlank()) "Catatan: ${rec?.note}" else "NIS ${student.nis}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (!rec?.note.isNullOrBlank()) AccentAmber else TextMuted
                                    )
                                }
                                IconButton(
                                    onClick = { noteDialogTarget = student to (rec?.note ?: "") }
                                ) {
                                    Icon(Icons.Outlined.EditNote, contentDescription = "Tambah catatan absensi", tint = TextSecondary)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    Triple("H", "Hadir", AccentTeal to AccentTealSoft),
                                    Triple("S", "Sakit", AccentAmber to AccentAmberSoft),
                                    Triple("I", "Izin", AccentBlue to AccentBlueSoft),
                                    Triple("A", "Alpa", AccentRed to AccentRedSoft)
                                ).forEach { (code, label, colors) ->
                                    val isSelected = currentStatus == code
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .height(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isSelected) colors.first else colors.second.copy(alpha = 0.55f))
                                            .clickable {
                                                onSetStatus(
                                                    state.selectedAttendanceDate,
                                                    student.id,
                                                    code,
                                                    rec?.note ?: ""
                                                )
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$code • $label",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = if (isSelected) Color.White else colors.first,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Monthly Recap Tab
            val monthRecords = remember(state.attendance, state.selectedMonthKey) {
                state.attendance.filter { it.date.startsWith(state.selectedMonthKey) }
            }
            val totalRecordedDays = remember(monthRecords) {
                monthRecords.map { it.date }.distinct().size
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    AdminCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = { onChangeMonth(DateUtilsId.shiftMonthKey(state.selectedMonthKey, -1)) }) {
                                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "Bulan sebelumnya")
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = DateUtilsId.formatMonthLabel(state.selectedMonthKey),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BrandEmeraldDark
                                )
                                Text(
                                    text = "$totalRecordedDays hari efektif terekam",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                            IconButton(onClick = { onChangeMonth(DateUtilsId.shiftMonthKey(state.selectedMonthKey, 1)) }) {
                                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = "Bulan berikutnya")
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = studentFilter,
                        onValueChange = { studentFilter = it },
                        placeholder = { Text("Filter nama siswa...") },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Filter") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    AdminCard(contentPadding = PaddingValues(0.dp)) {
                        Text(
                            text = "Geser tabel ke samping untuk melihat seluruh kolom",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                        Column(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            // Header
                            Row(
                                modifier = Modifier
                                    .background(BrandMintPale)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("No", Modifier.width(34.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text("Nama Siswa", Modifier.width(190.dp), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text("H", Modifier.width(44.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AccentTeal)
                                Text("S", Modifier.width(44.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AccentAmber)
                                Text("I", Modifier.width(44.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AccentBlue)
                                Text("A", Modifier.width(44.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = AccentRed)
                                Text("% Hadir", Modifier.width(72.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                            HorizontalDivider(color = BorderHairline)
                            filteredStudents.forEachIndexed { idx, student ->
                                val sr = monthRecords.filter { it.studentId == student.id }
                                val h = sr.count { it.status == "H" }
                                val sk = sr.count { it.status == "S" }
                                val iz = sr.count { it.status == "I" }
                                val al = sr.count { it.status == "A" }
                                val total = h + sk + iz + al
                                val pct = if (total > 0) h * 100 / total else 0
                                Row(
                                    modifier = Modifier
                                        .background(if (idx % 2 == 0) Color.White else Color(0xFFFAFBFB))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${idx + 1}", Modifier.width(34.dp), style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono), color = TextMuted)
                                    Text(student.name, Modifier.width(190.dp), style = MaterialTheme.typography.bodySmall, color = TextPrimary, fontWeight = FontWeight.Medium)
                                    Text("$h", Modifier.width(44.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono), color = AccentTeal)
                                    Text("$sk", Modifier.width(44.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono), color = AccentAmber)
                                    Text("$iz", Modifier.width(44.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono), color = AccentBlue)
                                    Text("$al", Modifier.width(44.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono), color = AccentRed)
                                    Text(
                                        "$pct%",
                                        Modifier.width(72.dp),
                                        textAlign = TextAlign.Center,
                                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold),
                                        color = if (pct >= 90) AccentTeal else if (pct >= 75) AccentAmber else AccentRed
                                    )
                                }
                                HorizontalDivider(color = BorderHairline)
                            }
                        }
                    }
                }
            }
        }
    }

    noteDialogTarget?.let { (student, existingNote) ->
        var noteText by remember { mutableStateOf(existingNote) }
        val currentStatus = dateRecords[student.id]?.status ?: "I"
        AlertDialog(
            onDismissRequest = { noteDialogTarget = null },
            title = { Text("Catatan Absensi") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${student.name} • ${DateUtilsId.formatShortDate(state.selectedAttendanceDate)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text("Alasan / Keterangan") },
                        placeholder = { Text("Mis. Surat izin orang tua, demam...") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = { TextButton(onClick = { noteDialogTarget = null }) { Text("Batal") } },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                    onClick = {
                        onSetStatus(state.selectedAttendanceDate, student.id, currentStatus, noteText.trim())
                        noteDialogTarget = null
                    }
                ) { Text("Simpan") }
            }
        )
    }
}

@Composable
private fun MiniStatChip(
    label: String,
    count: Int,
    fg: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold),
                color = fg
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg
            )
        }
    }
}
