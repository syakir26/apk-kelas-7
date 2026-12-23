package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ClassOfficerEntity
import com.example.data.DateUtilsId
import com.example.data.StudentEntity
import com.example.ui.ClassAdminUiState
import com.example.ui.components.AdminCard
import com.example.ui.components.ConfirmDangerDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.InitialAvatar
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
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StudentsScreen(
    state: ClassAdminUiState,
    onSaveStudent: (StudentEntity) -> Unit,
    onDeleteStudent: (StudentEntity) -> Unit,
    onSaveOfficer: (ClassOfficerEntity) -> Unit,
    onDeleteOfficer: (ClassOfficerEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var genderFilter by remember { mutableStateOf("Semua") }
    var statusFilter by remember { mutableStateOf("Semua") }

    var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }
    var showStudentDialog by remember { mutableStateOf(false) }
    var deletingStudent by remember { mutableStateOf<StudentEntity?>(null) }

    var editingOfficer by remember { mutableStateOf<ClassOfficerEntity?>(null) }
    var showOfficerDialog by remember { mutableStateOf(false) }
    var deletingOfficer by remember { mutableStateOf<ClassOfficerEntity?>(null) }

    val filteredStudents = remember(state.students, searchQuery, genderFilter, statusFilter) {
        state.students.filter { s ->
            val q = searchQuery.trim().lowercase()
            val matchQ = q.isEmpty() ||
                s.name.lowercase().contains(q) ||
                s.nis.contains(q) ||
                s.nisn.contains(q) ||
                s.parentName.lowercase().contains(q)
            val matchG = genderFilter == "Semua" || s.gender == genderFilter
            val matchS = statusFilter == "Semua" || s.status == statusFilter
            matchQ && matchG && matchS
        }
    }

    Box(modifier = modifier.fillMaxSize().testTag("students_screen")) {
        Column(modifier = Modifier.fillMaxSize()) {
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = BrandEmerald
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Data Siswa (${state.students.size})") },
                    modifier = Modifier.testTag("tab_students_list")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Pengurus Kelas (${state.officers.size})") },
                    modifier = Modifier.testTag("tab_class_officers")
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Cari nama, NIS, NISN, atau nama ortu...") },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Cari") },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Outlined.Close, contentDescription = "Hapus pencarian")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("student_search_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Semua", "L", "P").forEach { g ->
                                val label = when (g) {
                                    "L" -> "Laki-laki"
                                    "P" -> "Perempuan"
                                    else -> "Semua Gender"
                                }
                                FilterChip(
                                    selected = genderFilter == g,
                                    onClick = { genderFilter = g },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrandMintSoft,
                                        selectedLabelColor = BrandEmeraldDark
                                    )
                                )
                            }
                            listOf("Semua", "Aktif", "Pindah", "Cuti").forEach { st ->
                                val label = if (st == "Semua") "Semua Status" else st
                                FilterChip(
                                    selected = statusFilter == st,
                                    onClick = { statusFilter = st },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AccentBlueSoft,
                                        selectedLabelColor = AccentBlue
                                    )
                                )
                            }
                        }
                    }

                    if (filteredStudents.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "Tidak ada siswa ditemukan",
                                message = "Coba ubah filter pencarian atau tambahkan peserta didik baru.",
                                icon = Icons.Outlined.Groups,
                                actionText = "Tambah Siswa",
                                onAction = {
                                    editingStudent = null
                                    showStudentDialog = true
                                }
                            )
                        }
                    } else {
                        items(filteredStudents, key = { it.id }) { student ->
                            StudentRowCard(
                                student = student,
                                onEdit = {
                                    editingStudent = student
                                    showStudentDialog = true
                                },
                                onDelete = { deletingStudent = student }
                            )
                        }
                    }
                }
            } else {
                // Org Chart Tab
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        AdminCard(containerColor = BrandMintPale) {
                            Text(
                                text = "Struktur Pengurus Kelas ${state.settings.className}",
                                style = MaterialTheme.typography.titleMedium,
                                color = BrandEmeraldDark
                            )
                            Text(
                                text = "Ketuk ikon edit pada kartu jabatan untuk memperbarui pengurus kelas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    if (state.officers.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "Struktur kelas masih kosong",
                                message = "Tambahkan Wali Kelas, Ketua, Sekretaris, Bendahara, dan koordinator.",
                                icon = Icons.Outlined.Badge,
                                actionText = "Tambah Pengurus",
                                onAction = {
                                    editingOfficer = null
                                    showOfficerDialog = true
                                }
                            )
                        }
                    } else {
                        items(state.officers, key = { it.id }) { officer ->
                            val isTopRole = officer.roleTitle.contains("Wali Kelas", ignoreCase = true) ||
                                officer.roleTitle.contains("Ketua Kelas", ignoreCase = true)
                            AdminCard(
                                containerColor = if (isTopRole) Color(0xFFF6FBF9) else MaterialTheme.colorScheme.surface
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    InitialAvatar(
                                        name = officer.personName,
                                        bgColor = if (isTopRole) BrandEmerald else BrandMintSoft,
                                        textColor = if (isTopRole) Color.White else BrandEmeraldDark,
                                        sizeDp = 44
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        StatusPill(
                                            text = officer.roleTitle,
                                            textColor = if (isTopRole) Color.White else BrandEmeraldDark,
                                            bgColor = if (isTopRole) BrandEmerald else BrandMintSoft
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = officer.personName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary
                                        )
                                        if (officer.description.isNotBlank()) {
                                            Text(
                                                text = officer.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                        if (officer.phone.isNotBlank()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "Kontak: ${officer.phone}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                                                color = TextMuted
                                            )
                                        }
                                    }
                                    Column {
                                        IconButton(onClick = {
                                            editingOfficer = officer
                                            showOfficerDialog = true
                                        }) {
                                            Icon(Icons.Outlined.Edit, contentDescription = "Ubah pengurus", tint = BrandEmerald)
                                        }
                                        IconButton(onClick = { deletingOfficer = officer }) {
                                            Icon(Icons.Outlined.Delete, contentDescription = "Hapus pengurus", tint = AccentRed)
                                        }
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
                if (selectedTab == 0) {
                    editingStudent = null
                    showStudentDialog = true
                } else {
                    editingOfficer = null
                    showOfficerDialog = true
                }
            },
            containerColor = BrandEmerald,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_student_or_officer_fab")
        ) {
            Icon(Icons.Outlined.Add, contentDescription = if (selectedTab == 0) "Tambah siswa" else "Tambah pengurus")
        }
    }

    if (showStudentDialog) {
        StudentFormDialog(
            initial = editingStudent,
            onDismiss = { showStudentDialog = false },
            onSave = {
                onSaveStudent(it)
                showStudentDialog = false
            }
        )
    }

    deletingStudent?.let { st ->
        ConfirmDangerDialog(
            title = "Hapus Data Siswa?",
            message = "Data ${st.name} (NIS ${st.nis}) akan dihapus permanen dari penyimpanan lokal.",
            confirmText = "Hapus",
            onConfirm = {
                onDeleteStudent(st)
                deletingStudent = null
            },
            onDismiss = { deletingStudent = null }
        )
    }

    if (showOfficerDialog) {
        OfficerFormDialog(
            initial = editingOfficer,
            students = state.students,
            onDismiss = { showOfficerDialog = false },
            onSave = {
                onSaveOfficer(it)
                showOfficerDialog = false
            }
        )
    }

    deletingOfficer?.let { of ->
        ConfirmDangerDialog(
            title = "Hapus Jabatan Pengurus?",
            message = "Jabatan ${of.roleTitle} (${of.personName}) akan dihapus dari bagan kelas.",
            confirmText = "Hapus",
            onConfirm = {
                onDeleteOfficer(of)
                deletingOfficer = null
            },
            onDismiss = { deletingOfficer = null }
        )
    }
}

@Composable
private fun StudentRowCard(
    student: StudentEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val age = DateUtilsId.ageFromBirthDate(student.birthDate)
    AdminCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            InitialAvatar(
                name = student.name,
                bgColor = if (student.gender == "L") AccentBlueSoft else Color(0xFFFCE7F3),
                textColor = if (student.gender == "L") AccentBlue else Color(0xFFBE185D),
                sizeDp = 42
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = student.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    StatusPill(
                        text = student.status,
                        textColor = when (student.status) {
                            "Aktif" -> AccentTeal
                            "Pindah" -> AccentAmber
                            else -> AccentRed
                        },
                        bgColor = when (student.status) {
                            "Aktif" -> AccentTealSoft
                            "Pindah" -> AccentAmberSoft
                            else -> AccentRedSoft
                        }
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "NIS: ${student.nis} • NISN: ${student.nisn} • ${if (student.gender == "L") "Laki-laki" else "Perempuan"}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMono),
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocationOn, null, Modifier.size(14.dp), tint = TextMuted)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = student.address.ifBlank { "-" },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Phone, null, Modifier.size(14.dp), tint = TextMuted)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Ortu: ${student.parentName} (${student.parentPhone.ifBlank { "-" }})",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Text(
                    text = "Lahir: ${DateUtilsId.formatShortDate(student.birthDate)}${if (age != null) " ($age thn)" else ""} • HP Siswa: ${student.studentPhone.ifBlank { "-" }}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            Column {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Ubah siswa", tint = BrandEmerald)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Hapus siswa", tint = AccentRed)
                }
            }
        }
    }
}

@Composable
private fun StudentFormDialog(
    initial: StudentEntity?,
    onDismiss: () -> Unit,
    onSave: (StudentEntity) -> Unit
) {
    var nis by remember { mutableStateOf(initial?.nis ?: "") }
    var nisn by remember { mutableStateOf(initial?.nisn ?: "") }
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var gender by remember { mutableStateOf(initial?.gender ?: "L") }
    var birthDate by remember { mutableStateOf(initial?.birthDate ?: "2013-05-15") }
    var address by remember { mutableStateOf(initial?.address ?: "") }
    var studentPhone by remember { mutableStateOf(initial?.studentPhone ?: "") }
    var parentName by remember { mutableStateOf(initial?.parentName ?: "") }
    var parentPhone by remember { mutableStateOf(initial?.parentPhone ?: "") }
    var status by remember { mutableStateOf(initial?.status ?: "Aktif") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Tambah Siswa Baru" else "Edit Data Siswa",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (errorMsg != null) {
                    Surface(color = AccentRedSoft, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = errorMsg!!,
                            color = AccentRed,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(8.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Lengkap *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nis,
                        onValueChange = { nis = it },
                        label = { Text("NIS *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = nisn,
                        onValueChange = { nisn = it },
                        label = { Text("NISN") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                }
                Text("Jenis Kelamin", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = gender == "L", onClick = { gender = "L" }, label = { Text("Laki-laki (L)") })
                    FilterChip(selected = gender == "P", onClick = { gender = "P" }, label = { Text("Perempuan (P)") })
                }
                OutlinedTextField(
                    value = birthDate,
                    onValueChange = { birthDate = it },
                    label = { Text("Tanggal Lahir (YYYY-MM-DD) *") },
                    placeholder = { Text("2013-05-15") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Alamat") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = studentPhone,
                    onValueChange = { studentPhone = it },
                    label = { Text("Kontak HP Siswa") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = parentName,
                    onValueChange = { parentName = it },
                    label = { Text("Nama Orang Tua / Wali *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = parentPhone,
                    onValueChange = { parentPhone = it },
                    label = { Text("Kontak HP Orang Tua *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Status Siswa", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Aktif", "Pindah", "Cuti").forEach { st ->
                        FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                onClick = {
                    when {
                        name.isBlank() -> errorMsg = "Nama lengkap wajib diisi."
                        nis.isBlank() -> errorMsg = "NIS wajib diisi."
                        !DateUtilsId.isValidIsoDate(birthDate) -> errorMsg = "Format tanggal lahir harus YYYY-MM-DD."
                        parentName.isBlank() -> errorMsg = "Nama orang tua/wali wajib diisi."
                        else -> onSave(
                            StudentEntity(
                                id = initial?.id ?: "",
                                nis = nis.trim(),
                                nisn = nisn.trim(),
                                name = name.trim(),
                                gender = gender,
                                birthDate = birthDate.trim(),
                                address = address.trim(),
                                studentPhone = studentPhone.trim(),
                                parentName = parentName.trim(),
                                parentPhone = parentPhone.trim(),
                                status = status
                            )
                        )
                    }
                }
            ) { Text("Simpan") }
        }
    )
}

@Composable
private fun OfficerFormDialog(
    initial: ClassOfficerEntity?,
    students: List<StudentEntity>,
    onDismiss: () -> Unit,
    onSave: (ClassOfficerEntity) -> Unit
) {
    var roleTitle by remember { mutableStateOf(initial?.roleTitle ?: "") }
    var personName by remember { mutableStateOf(initial?.personName ?: "") }
    var phone by remember { mutableStateOf(initial?.phone ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var sortOrder by remember { mutableStateOf((initial?.sortOrder ?: 11).toString()) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val quickRoles = listOf("Ketua Kelas", "Wakil Ketua", "Sekretaris 1", "Bendahara 1", "Koord. Kebersihan", "Koord. Keamanan")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Tambah Pengurus Kelas" else "Ubah Pengurus Kelas",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (errorMsg != null) {
                    Text(errorMsg!!, color = AccentRed, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = roleTitle,
                    onValueChange = { roleTitle = it },
                    label = { Text("Jabatan *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickRoles.forEach { role ->
                        FilterChip(
                            selected = roleTitle == role,
                            onClick = { roleTitle = role },
                            label = { Text(role, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = personName,
                    onValueChange = { personName = it },
                    label = { Text("Nama Pengurus / Guru *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (students.isNotEmpty()) {
                    Text("Pilih cepat dari siswa:", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        students.take(8).forEach { st ->
                            Surface(
                                color = BrandMintPale,
                                shape = RoundedCornerShape(999.dp),
                                onClick = {
                                    personName = st.name
                                    if (phone.isBlank()) phone = st.studentPhone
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
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("No. Kontak / WA") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Tugas / Tanggung Jawab") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = sortOrder,
                    onValueChange = { sortOrder = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Urutan Tampil (1-99)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                onClick = {
                    if (roleTitle.isBlank() || personName.isBlank()) {
                        errorMsg = "Jabatan dan nama wajib diisi."
                    } else {
                        onSave(
                            ClassOfficerEntity(
                                id = initial?.id ?: "",
                                roleTitle = roleTitle.trim(),
                                personName = personName.trim(),
                                phone = phone.trim(),
                                description = description.trim(),
                                sortOrder = sortOrder.toIntOrNull() ?: 10
                            )
                        )
                    }
                }
            ) { Text("Simpan") }
        }
    )
}
