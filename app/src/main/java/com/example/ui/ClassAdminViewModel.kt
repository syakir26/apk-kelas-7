package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceEntity
import com.example.data.CashTransactionEntity
import com.example.data.ClassAdminRepository
import com.example.data.ClassOfficerEntity
import com.example.data.ClassSettingsEntity
import com.example.data.DateUtilsId
import com.example.data.JournalEntryEntity
import com.example.data.PicketEntity
import com.example.data.ScheduleSlotEntity
import com.example.data.SeedData
import com.example.data.StudentEntity
import com.example.data.StudentNoteEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class AppModule(val label: String, val shortLabel: String) {
    DASHBOARD("Beranda", "Beranda"),
    STUDENTS("Data Siswa & Pengurus", "Siswa"),
    ATTENDANCE("Absensi Harian", "Absensi"),
    SCHEDULE("Jadwal & Piket", "Jadwal"),
    CASH("Kas Kelas & Keuangan", "Kas"),
    NOTES("Catatan BK & Prestasi", "Catatan"),
    JOURNAL("Jurnal & Program Kerja", "Jurnal"),
    REPORTS("Cetak & Kelola Data", "Cetak")
}

data class ClassAdminUiState(
    val isLoading: Boolean = true,
    val settings: ClassSettingsEntity = SeedData.defaultSettings(),
    val students: List<StudentEntity> = emptyList(),
    val officers: List<ClassOfficerEntity> = emptyList(),
    val attendance: List<AttendanceEntity> = emptyList(),
    val schedules: List<ScheduleSlotEntity> = emptyList(),
    val pickets: List<PicketEntity> = emptyList(),
    val cashTransactions: List<CashTransactionEntity> = emptyList(),
    val studentNotes: List<StudentNoteEntity> = emptyList(),
    val journalEntries: List<JournalEntryEntity> = emptyList(),
    val selectedAttendanceDate: String = DateUtilsId.todayIso(),
    val selectedMonthKey: String = DateUtilsId.currentMonthKey()
) {
    val activeStudents: List<StudentEntity>
        get() = students.filter { it.status == "Aktif" }

    val totalCashIn: Long
        get() = cashTransactions.filter { it.type == "MASUK" }.sumOf { it.amount }

    val totalCashOut: Long
        get() = cashTransactions.filter { it.type == "KELUAR" }.sumOf { it.amount }

    val cashBalance: Long
        get() = totalCashIn - totalCashOut

    val openAlertCount: Int
        get() = studentNotes.count { !it.isResolved && it.category != "Prestasi" }
}

class ClassAdminViewModel(private val repo: ClassAdminRepository) : ViewModel() {

    private val _selectedDate = MutableStateFlow(DateUtilsId.todayIso())
    private val _selectedMonth = MutableStateFlow(DateUtilsId.currentMonthKey())

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private val baseDataA = combine(
        repo.settingsFlow,
        repo.studentsFlow,
        repo.officersFlow,
        repo.attendanceFlow
    ) { settings, students, officers, attendance ->
        QuadA(settings, students, officers, attendance)
    }

    private val baseDataB = combine(
        repo.schedulesFlow,
        repo.picketsFlow,
        repo.cashFlow,
        repo.notesFlow,
        repo.journalFlow
    ) { schedules, pickets, cash, notes, journal ->
        QuintB(schedules, pickets, cash, notes, journal)
    }

    val uiState: StateFlow<ClassAdminUiState> = combine(
        baseDataA,
        baseDataB,
        _selectedDate,
        _selectedMonth
    ) { a, b, selDate, selMonth ->
        ClassAdminUiState(
            isLoading = false,
            settings = a.settings,
            students = a.students,
            officers = a.officers,
            attendance = a.attendance,
            schedules = b.schedules,
            pickets = b.pickets,
            cashTransactions = b.cash,
            studentNotes = b.notes,
            journalEntries = b.journal,
            selectedAttendanceDate = selDate,
            selectedMonthKey = selMonth
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ClassAdminUiState(isLoading = true)
    )

    init {
        viewModelScope.launch {
            repo.ensureSeededIfEmpty()
        }
    }

    fun emitToast(message: String) {
        _toastEvents.tryEmit(message)
    }

    fun setAttendanceDate(date: String) {
        _selectedDate.value = date
    }

    fun setSelectedMonth(monthKey: String) {
        _selectedMonth.value = monthKey
    }

    // Settings
    fun saveSettings(settings: ClassSettingsEntity) = viewModelScope.launch {
        repo.saveSettings(settings)
        emitToast("Identitas kelas VII 9 diperbarui")
    }

    // Students
    fun saveStudent(student: StudentEntity) = viewModelScope.launch {
        val final = if (student.id.isBlank()) student.copy(id = "s-${UUID.randomUUID().toString().take(8)}") else student
        repo.saveStudent(final)
        emitToast("Data siswa ${final.name} disimpan")
    }

    fun deleteStudent(student: StudentEntity) = viewModelScope.launch {
        repo.deleteStudent(student)
        emitToast("Siswa ${student.name} dihapus")
    }

    // Officers
    fun saveOfficer(officer: ClassOfficerEntity) = viewModelScope.launch {
        val final = if (officer.id.isBlank()) officer.copy(id = "of-${UUID.randomUUID().toString().take(8)}") else officer
        repo.saveOfficer(final)
        emitToast("Pengurus ${final.roleTitle} disimpan")
    }

    fun deleteOfficer(officer: ClassOfficerEntity) = viewModelScope.launch {
        repo.deleteOfficer(officer)
        emitToast("Jabatan ${officer.roleTitle} dihapus")
    }

    // Attendance
    fun setStudentAttendance(date: String, studentId: String, status: String, note: String = "") = viewModelScope.launch {
        repo.saveAttendance(
            AttendanceEntity(
                id = "${date}_${studentId}",
                date = date,
                studentId = studentId,
                status = status,
                note = note
            )
        )
    }

    fun markAllPresent(date: String) = viewModelScope.launch {
        val actives = uiState.value.activeStudents
        if (actives.isEmpty()) {
            emitToast("Belum ada siswa aktif untuk ditandai")
            return@launch
        }
        repo.markAllPresent(date, actives)
        emitToast("${actives.size} siswa ditandai Hadir")
    }

    // Schedule & Picket
    fun saveScheduleSlot(slot: ScheduleSlotEntity) = viewModelScope.launch {
        val final = if (slot.id.isBlank()) slot.copy(id = "sc-${UUID.randomUUID().toString().take(8)}") else slot
        repo.saveScheduleSlot(final)
        emitToast("Jadwal ${final.subject} disimpan")
    }

    fun deleteScheduleSlot(slot: ScheduleSlotEntity) = viewModelScope.launch {
        repo.deleteScheduleSlot(slot)
        emitToast("Slot jadwal dihapus")
    }

    fun savePicket(picket: PicketEntity) = viewModelScope.launch {
        repo.savePicket(picket)
        emitToast("Jadwal piket ${DateUtilsId.dayName(picket.dayOfWeek)} diperbarui")
    }

    // Cash
    fun saveCashTransaction(tx: CashTransactionEntity) = viewModelScope.launch {
        val final = if (tx.id.isBlank()) tx.copy(id = "tx-${UUID.randomUUID().toString().take(8)}") else tx
        repo.saveCashTransaction(final)
        emitToast("Transaksi kas berhasil disimpan")
    }

    fun deleteCashTransaction(tx: CashTransactionEntity) = viewModelScope.launch {
        repo.deleteCashTransaction(tx)
        emitToast("Transaksi kas dihapus")
    }

    // Notes
    fun saveStudentNote(note: StudentNoteEntity) = viewModelScope.launch {
        val final = if (note.id.isBlank()) note.copy(id = "nt-${UUID.randomUUID().toString().take(8)}") else note
        repo.saveStudentNote(final)
        emitToast("Catatan ${final.category} disimpan")
    }

    fun toggleNoteResolved(note: StudentNoteEntity) = viewModelScope.launch {
        repo.saveStudentNote(note.copy(isResolved = !note.isResolved))
        emitToast(if (!note.isResolved) "Catatan ditandai selesai" else "Catatan dibuka kembali")
    }

    fun deleteStudentNote(note: StudentNoteEntity) = viewModelScope.launch {
        repo.deleteStudentNote(note)
        emitToast("Catatan dihapus")
    }

    // Journal
    fun saveJournalEntry(entry: JournalEntryEntity) = viewModelScope.launch {
        val final = if (entry.id.isBlank()) entry.copy(id = "jr-${UUID.randomUUID().toString().take(8)}") else entry
        repo.saveJournalEntry(final)
        emitToast("Data ${final.entryType.lowercase()} disimpan")
    }

    fun toggleJournalDone(entry: JournalEntryEntity) = viewModelScope.launch {
        val nextDone = !entry.isDone
        val nextStatus = if (nextDone) "Selesai" else "Berjalan"
        repo.saveJournalEntry(entry.copy(isDone = nextDone, status = nextStatus))
    }

    fun deleteJournalEntry(entry: JournalEntryEntity) = viewModelScope.launch {
        repo.deleteJournalEntry(entry)
        emitToast("Agenda / catatan dihapus")
    }

    // Reset / Clear
    fun resetToSeedData() = viewModelScope.launch {
        repo.resetToSeedData()
        emitToast("Berhasil reset ke data contoh kelas VII 9")
    }

    fun clearAllData() = viewModelScope.launch {
        repo.clearAllData()
        emitToast("Seluruh data berhasil dikosongkan")
    }

    // Export / Import
    suspend fun getBackupJson(): String = repo.exportBackupJson()

    fun restoreFromJson(json: String) = viewModelScope.launch {
        val res = repo.importBackupJson(json)
        res.onSuccess { count ->
            emitToast("Restore berhasil ($count siswa dipulihkan)")
        }.onFailure { err ->
            emitToast("Restore gagal: ${err.message ?: "format tidak valid"}")
        }
    }

    suspend fun getStudentsCsv(): String = repo.exportStudentsCsv()
    suspend fun getAttendanceCsv(): String = repo.exportAttendanceCsv(_selectedMonth.value)
    suspend fun getCashCsv(): String = repo.exportCashCsv()

    private data class QuadA(
        val settings: ClassSettingsEntity,
        val students: List<StudentEntity>,
        val officers: List<ClassOfficerEntity>,
        val attendance: List<AttendanceEntity>
    )

    private data class QuintB(
        val schedules: List<ScheduleSlotEntity>,
        val pickets: List<PicketEntity>,
        val cash: List<CashTransactionEntity>,
        val notes: List<StudentNoteEntity>,
        val journal: List<JournalEntryEntity>
    )

    class Factory(private val repo: ClassAdminRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ClassAdminViewModel(repo) as T
        }
    }
}
