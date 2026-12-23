package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableView
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ClassSettingsEntity
import com.example.data.DateUtilsId
import com.example.data.ReportPrintHelper
import com.example.ui.ClassAdminUiState
import com.example.ui.components.AdminCard
import com.example.ui.components.ConfirmDangerDialog
import com.example.ui.components.StatusPill
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentAmberSoft
import com.example.ui.theme.AccentBlue
import com.example.ui.theme.AccentBlueSoft
import com.example.ui.theme.AccentRed
import com.example.ui.theme.AccentRedSoft
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandEmeraldDark
import com.example.ui.theme.BrandMintPale
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun ReportsScreen(
    state: ClassAdminUiState,
    onSaveSettings: (ClassSettingsEntity) -> Unit,
    onResetSeed: () -> Unit,
    onClearAll: () -> Unit,
    onRequestBackupJson: suspend () -> String,
    onRestoreJson: (String) -> Unit,
    onRequestStudentsCsv: suspend () -> String,
    onRequestAttendanceCsv: suspend () -> String,
    onRequestCashCsv: suspend () -> String,
    onToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var pendingSaveContent by remember { mutableStateOf<String?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showClearDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val waSummary = remember(state) {
        ReportPrintHelper.buildWhatsAppSummary(
            settings = state.settings,
            students = state.students,
            attendance = state.attendance,
            cash = state.cashTransactions,
            notes = state.studentNotes,
            selectedDate = state.selectedAttendanceDate
        )
    }

    val createJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val content = pendingSaveContent
        if (uri != null && content != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(content.toByteArray(Charsets.UTF_8)) }
            }.onSuccess { onToast("Backup JSON berhasil disimpan") }
                .onFailure { onToast("Gagal menyimpan backup JSON") }
        }
        pendingSaveContent = null
    }

    val createCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        val content = pendingSaveContent
        if (uri != null && content != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { it.write(content.toByteArray(Charsets.UTF_8)) }
            }.onSuccess { onToast("Export CSV (Excel) berhasil disimpan") }
                .onFailure { onToast("Gagal menyimpan file CSV") }
        }
        pendingSaveContent = null
    }

    val openJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.onSuccess { text ->
                if (!text.isNullOrBlank()) onRestoreJson(text)
                else onToast("File JSON kosong")
            }.onFailure { onToast("Gagal membaca file backup") }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("reports_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Class Identity Card
        item {
            AdminCard(containerColor = BrandMintPale) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPill("Identitas Kelas", BrandEmeraldDark, Color.White)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "${state.settings.schoolName} • Kelas ${state.settings.className}",
                            style = MaterialTheme.typography.titleMedium,
                            color = BrandEmeraldDark
                        )
                        Text(
                            "TA ${state.settings.academicYear} (${state.settings.semester}) • ${state.settings.roomNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Text(
                            "Wali Kelas: ${state.settings.homeroomTeacher} (NIP. ${state.settings.teacherNip})",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    OutlinedButton(onClick = { showSettingsDialog = true }) {
                        Icon(Icons.Outlined.Edit, null, Modifier.size(16.dp), tint = BrandEmerald)
                        Spacer(Modifier.width(4.dp))
                        Text("Ubah", color = BrandEmerald)
                    }
                }
            }
        }

        // Print / PDF Section
        item {
            AdminCard {
                Text("Cetak Laporan / Simpan PDF", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                    "Format cetak A4 rapi siap simpan ke PDF atau cetak langsung melalui sistem Android.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(Modifier.height(12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val html = ReportPrintHelper.buildAttendanceHtml(
                                state.settings, state.selectedMonthKey, state.students, state.attendance
                            )
                            ReportPrintHelper.printHtml(context, "Rekap_Absensi_${state.selectedMonthKey}", html)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                        modifier = Modifier.fillMaxWidth().testTag("print_attendance_button")
                    ) {
                        Icon(Icons.Outlined.Print, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Cetak Rekap Absensi (${DateUtilsId.formatMonthLabel(state.selectedMonthKey)})")
                    }
                    OutlinedButton(
                        onClick = {
                            val html = ReportPrintHelper.buildCashHtml(state.settings, state.cashTransactions)
                            ReportPrintHelper.printHtml(context, "Laporan_Kas_VII_9", html)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("print_cash_button")
                    ) {
                        Icon(Icons.Outlined.Print, null, Modifier.size(18.dp), tint = BrandEmerald)
                        Spacer(Modifier.width(8.dp))
                        Text("Cetak Laporan Kas Kelas", color = BrandEmerald)
                    }
                    OutlinedButton(
                        onClick = {
                            val html = ReportPrintHelper.buildStudentsProfileHtml(
                                state.settings, state.students, state.officers
                            )
                            ReportPrintHelper.printHtml(context, "Profil_Siswa_VII_9", html)
                        },
                        modifier = Modifier.fillMaxWidth().testTag("print_students_button")
                    ) {
                        Icon(Icons.Outlined.Print, null, Modifier.size(18.dp), tint = BrandEmerald)
                        Spacer(Modifier.width(8.dp))
                        Text("Cetak Data Siswa & Pengurus", color = BrandEmerald)
                    }
                }
            }
        }

        // WhatsApp Summary Copy & Share
        item {
            AdminCard {
                Text("Ringkasan Laporan untuk WhatsApp", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                    "Siap ditempel ke grup Paguyuban Orang Tua atau laporan Kepala Sekolah.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(Modifier.height(10.dp))
                Surface(
                    color = Color(0xFFF6F9F8),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = waSummary,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                        color = TextPrimary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("Laporan VII 9", waSummary))
                            onToast("Ringkasan disalin untuk WhatsApp")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                        modifier = Modifier.weight(1f).testTag("copy_wa_button")
                    ) {
                        Icon(Icons.Outlined.ContentCopy, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Salin Teks")
                    }
                    OutlinedButton(
                        onClick = {
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, waSummary)
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Bagikan Laporan VII 9"))
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Share, null, Modifier.size(16.dp), tint = BrandEmerald)
                        Spacer(Modifier.width(6.dp))
                        Text("Bagikan", color = BrandEmerald)
                    }
                }
            }
        }

        // Backup / Restore JSON & CSV Export
        item {
            AdminCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Backup JSON & Export CSV / Excel", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    StatusPill("Siap Cloud", AccentBlue, AccentBlueSoft)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    "Data tersimpan lokal di perangkat (tanpa login). Format JSON siap diimpor ke Supabase/cloud di tahap berikutnya.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = {
                            scope.launch {
                                pendingSaveContent = onRequestBackupJson()
                                createJsonLauncher.launch("backup_walikelas_vii9_${DateUtilsId.todayIso()}.json")
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue),
                        modifier = Modifier.weight(1f).testTag("backup_json_button")
                    ) {
                        Icon(Icons.Outlined.Download, null, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Backup JSON")
                    }
                    OutlinedButton(
                        onClick = { openJsonLauncher.launch(arrayOf("application/json", "*/*")) },
                        modifier = Modifier.weight(1f).testTag("restore_json_button")
                    ) {
                        Icon(Icons.Outlined.CloudUpload, null, Modifier.size(16.dp), tint = AccentBlue)
                        Spacer(Modifier.width(6.dp))
                        Text("Restore JSON", color = AccentBlue)
                    }
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = BorderHairline)
                Spacer(Modifier.height(10.dp))
                Text("Export CSV (Kompatibel Excel)", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Spacer(Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                pendingSaveContent = onRequestStudentsCsv()
                                createCsvLauncher.launch("data_siswa_vii9.csv")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.TableView, null, Modifier.size(16.dp), tint = BrandEmerald)
                        Spacer(Modifier.width(6.dp))
                        Text("Export CSV Data Siswa", color = BrandEmerald)
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                pendingSaveContent = onRequestAttendanceCsv()
                                createCsvLauncher.launch("rekap_absensi_${state.selectedMonthKey}.csv")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.TableView, null, Modifier.size(16.dp), tint = BrandEmerald)
                        Spacer(Modifier.width(6.dp))
                        Text("Export CSV Rekap Absensi", color = BrandEmerald)
                    }
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                pendingSaveContent = onRequestCashCsv()
                                createCsvLauncher.launch("laporan_kas_vii9.csv")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.TableView, null, Modifier.size(16.dp), tint = BrandEmerald)
                        Spacer(Modifier.width(6.dp))
                        Text("Export CSV Kas Kelas", color = BrandEmerald)
                    }
                }
            }
        }

        // Data Management (Reset / Clear)
        item {
            AdminCard {
                Text("Manajemen Data Contoh", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(
                    "Gunakan tombol di bawah untuk mengembalikan data simulasi kelas VII 9 atau memulai dari kosong.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { showResetDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentAmberSoft,
                            contentColor = AccentAmber
                        ),
                        modifier = Modifier.weight(1f).testTag("reset_seed_button")
                    ) {
                        Icon(Icons.Outlined.RestartAlt, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset Contoh", fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    Button(
                        onClick = { showClearDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentRedSoft,
                            contentColor = AccentRed
                        ),
                        modifier = Modifier.weight(1f).testTag("clear_data_button")
                    ) {
                        Icon(Icons.Outlined.DeleteForever, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Kosongkan", fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showResetDialog) {
        ConfirmDangerDialog(
            title = "Reset ke Data Contoh VII 9?",
            message = "Data saat ini akan diganti dengan data contoh lengkap kelas VII 9 (16 siswa, absensi, jadwal, kas, catatan BK, dan jurnal).",
            confirmText = "Reset Sekarang",
            isDestructive = false,
            onConfirm = {
                onResetSeed()
                showResetDialog = false
            },
            onDismiss = { showResetDialog = false }
        )
    }

    if (showClearDialog) {
        ConfirmDangerDialog(
            title = "Kosongkan Seluruh Data?",
            message = "Semua siswa, absensi, kas, catatan BK, jadwal, dan jurnal akan dihapus permanen. Pastikan Anda sudah melakukan Backup JSON jika diperlukan.",
            confirmText = "Kosongkan",
            isDestructive = true,
            onConfirm = {
                onClearAll()
                showClearDialog = false
            },
            onDismiss = { showClearDialog = false }
        )
    }

    if (showSettingsDialog) {
        SettingsEditDialog(
            initial = state.settings,
            onDismiss = { showSettingsDialog = false },
            onSave = {
                onSaveSettings(it)
                showSettingsDialog = false
            }
        )
    }
}

@Composable
private fun SettingsEditDialog(
    initial: ClassSettingsEntity,
    onDismiss: () -> Unit,
    onSave: (ClassSettingsEntity) -> Unit
) {
    var schoolName by remember { mutableStateOf(initial.schoolName) }
    var className by remember { mutableStateOf(initial.className) }
    var academicYear by remember { mutableStateOf(initial.academicYear) }
    var semester by remember { mutableStateOf(initial.semester) }
    var teacher by remember { mutableStateOf(initial.homeroomTeacher) }
    var nip by remember { mutableStateOf(initial.teacherNip) }
    var room by remember { mutableStateOf(initial.roomNumber) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Ubah Identitas Kelas") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = schoolName, onValueChange = { schoolName = it }, label = { Text("Nama Sekolah") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Nama Kelas") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = academicYear, onValueChange = { academicYear = it }, label = { Text("Tahun Ajaran") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = semester, onValueChange = { semester = it }, label = { Text("Semester") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = teacher, onValueChange = { teacher = it }, label = { Text("Nama Wali Kelas") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = nip, onValueChange = { nip = it }, label = { Text("NIP") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Ruang Kelas") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                onClick = {
                    onSave(
                        initial.copy(
                            schoolName = schoolName.trim().ifBlank { initial.schoolName },
                            className = className.trim().ifBlank { initial.className },
                            academicYear = academicYear.trim().ifBlank { initial.academicYear },
                            semester = semester.trim().ifBlank { initial.semester },
                            homeroomTeacher = teacher.trim().ifBlank { initial.homeroomTeacher },
                            teacherNip = nip.trim(),
                            roomNumber = room.trim()
                        )
                    )
                }
            ) { Text("Simpan") }
        }
    )
}
