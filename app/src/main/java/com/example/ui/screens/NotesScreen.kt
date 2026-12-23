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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.StudentEntity
import com.example.data.StudentNoteEntity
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
import com.example.ui.theme.AccentRedSoft
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentTealSoft
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandEmeraldDark
import com.example.ui.theme.BrandMintPale
import com.example.ui.theme.BrandMintSoft
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private val NOTE_CATEGORIES = listOf("Semua", "Pembinaan", "Home Visit", "Panggilan Ortu", "Pelanggaran", "Prestasi")

@Composable
fun NotesScreen(
    state: ClassAdminUiState,
    onSaveNote: (StudentNoteEntity) -> Unit,
    onToggleResolved: (StudentNoteEntity) -> Unit,
    onDeleteNote: (StudentNoteEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var categoryFilter by remember { mutableStateOf("Semua") }
    var editingNote by remember { mutableStateOf<StudentNoteEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var deletingNote by remember { mutableStateOf<StudentNoteEntity?>(null) }

    val filtered = remember(state.studentNotes, categoryFilter) {
        if (categoryFilter == "Semua") state.studentNotes
        else state.studentNotes.filter { it.category == categoryFilter }
    }

    Box(modifier = modifier.fillMaxSize().testTag("notes_screen")) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NOTE_CATEGORIES.forEach { cat ->
                        FilterChip(
                            selected = categoryFilter == cat,
                            onClick = { categoryFilter = cat },
                            label = { Text(cat) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = BrandEmerald,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Belum ada catatan",
                        message = "Catat pembinaan, home visit, panggilan ortu, pelanggaran, atau prestasi siswa.",
                        icon = Icons.Outlined.Psychology,
                        actionText = "Tambah Catatan",
                        onAction = {
                            editingNote = null
                            showDialog = true
                        }
                    )
                }
            } else {
                items(filtered, key = { it.id }) { note ->
                    val isAchievement = note.category == "Prestasi"
                    AdminCard(containerColor = if (isAchievement) BrandMintPale else MaterialTheme.colorScheme.surface) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (isAchievement) {
                                    Icon(Icons.Outlined.EmojiEvents, "Prestasi", tint = BrandEmerald, modifier = Modifier.size(18.dp))
                                }
                                StatusPill(
                                    text = note.category,
                                    textColor = when (note.category) {
                                        "Prestasi" -> BrandEmeraldDark
                                        "Pelanggaran" -> AccentRed
                                        "Panggilan Ortu" -> AccentAmber
                                        else -> AccentBlue
                                    },
                                    bgColor = when (note.category) {
                                        "Prestasi" -> BrandMintSoft
                                        "Pelanggaran" -> AccentRedSoft
                                        "Panggilan Ortu" -> AccentAmberSoft
                                        else -> AccentBlueSoft
                                    }
                                )
                                StatusPill(
                                    text = "Urgensi: ${note.urgency}",
                                    textColor = when (note.urgency) {
                                        "Tinggi" -> AccentRed
                                        "Sedang" -> AccentAmber
                                        else -> AccentTeal
                                    },
                                    bgColor = when (note.urgency) {
                                        "Tinggi" -> AccentRedSoft
                                        "Sedang" -> AccentAmberSoft
                                        else -> AccentTealSoft
                                    }
                                )
                            }
                            Text(
                                text = DateUtilsId.formatShortDate(note.date),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(note.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = "Siswa: ${note.studentName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrandEmeraldDark
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(note.detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        if (note.followUp.isNotBlank()) {
                            Spacer(Modifier.height(6.dp))
                            Surface(color = Color(0xFFF3F6F5), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "Tindak Lanjut: ${note.followUp}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(8.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { onToggleResolved(note) }) {
                                Icon(
                                    Icons.Outlined.CheckCircle,
                                    contentDescription = "Ubah status selesai",
                                    tint = if (note.isResolved) AccentTeal else TextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (note.isResolved) "Selesai" else "Tandai Selesai",
                                    color = if (note.isResolved) AccentTeal else TextSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row {
                                IconButton(onClick = {
                                    editingNote = note
                                    showDialog = true
                                }) {
                                    Icon(Icons.Outlined.Edit, "Ubah catatan", tint = BrandEmerald)
                                }
                                IconButton(onClick = { deletingNote = note }) {
                                    Icon(Icons.Outlined.Delete, "Hapus catatan", tint = AccentRed)
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                editingNote = null
                showDialog = true
            },
            containerColor = BrandEmerald,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_note_fab")
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Tambah catatan BK/Prestasi")
        }
    }

    if (showDialog) {
        NoteFormDialog(
            initial = editingNote,
            students = state.students,
            onDismiss = { showDialog = false },
            onSave = {
                onSaveNote(it)
                showDialog = false
            }
        )
    }

    deletingNote?.let { n ->
        ConfirmDangerDialog(
            title = "Hapus Catatan?",
            message = "Catatan '${n.title}' milik ${n.studentName} akan dihapus.",
            confirmText = "Hapus",
            onConfirm = {
                onDeleteNote(n)
                deletingNote = null
            },
            onDismiss = { deletingNote = null }
        )
    }
}

@Composable
private fun NoteFormDialog(
    initial: StudentNoteEntity?,
    students: List<StudentEntity>,
    onDismiss: () -> Unit,
    onSave: (StudentNoteEntity) -> Unit
) {
    var date by remember { mutableStateOf(initial?.date ?: DateUtilsId.todayIso()) }
    var studentName by remember { mutableStateOf(initial?.studentName ?: "") }
    var studentId by remember { mutableStateOf(initial?.studentId ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: "Pembinaan") }
    var urgency by remember { mutableStateOf(initial?.urgency ?: "Sedang") }
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var detail by remember { mutableStateOf(initial?.detail ?: "") }
    var followUp by remember { mutableStateOf(initial?.followUp ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Catatan / Prestasi" else "Edit Catatan") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (errorMsg != null) {
                    Text(errorMsg!!, color = AccentRed, style = MaterialTheme.typography.bodySmall)
                }
                Text("Kategori", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NOTE_CATEGORIES.filter { it != "Semua" }.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                Text("Tingkat Urgensi", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Rendah", "Sedang", "Tinggi").forEach { u ->
                        FilterChip(selected = urgency == u, onClick = { urgency = u }, label = { Text(u) })
                    }
                }
                OutlinedTextField(
                    value = studentName,
                    onValueChange = { studentName = it },
                    label = { Text("Nama Siswa *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (students.isNotEmpty()) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        students.take(8).forEach { st ->
                            Surface(
                                color = BrandMintPale,
                                shape = RoundedCornerShape(999.dp),
                                onClick = {
                                    studentName = st.name
                                    studentId = st.id
                                }
                            ) {
                                Text(
                                    st.name.split(" ").first(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BrandEmeraldDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Tanggal (YYYY-MM-DD) *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Judul Catatan / Prestasi *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = detail,
                    onValueChange = { detail = it },
                    label = { Text("Deskripsi / Kronologi *") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = followUp,
                    onValueChange = { followUp = it },
                    label = { Text("Rencana Tindak Lanjut") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                onClick = {
                    when {
                        studentName.isBlank() -> errorMsg = "Nama siswa wajib diisi."
                        !DateUtilsId.isValidIsoDate(date) -> errorMsg = "Format tanggal harus YYYY-MM-DD."
                        title.isBlank() -> errorMsg = "Judul catatan wajib diisi."
                        detail.isBlank() -> errorMsg = "Deskripsi catatan wajib diisi."
                        else -> onSave(
                            StudentNoteEntity(
                                id = initial?.id ?: "",
                                date = date.trim(),
                                studentId = studentId,
                                studentName = studentName.trim(),
                                category = category,
                                urgency = urgency,
                                title = title.trim(),
                                detail = detail.trim(),
                                followUp = followUp.trim(),
                                isResolved = initial?.isResolved ?: false
                            )
                        )
                    }
                }
            ) { Text("Simpan") }
        }
    )
}
