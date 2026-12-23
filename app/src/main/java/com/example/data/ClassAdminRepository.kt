package com.example.data

import com.squareup.moshi.Moshi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ClassAdminRepository(private val dao: ClassAdminDao) {

    private val moshi: Moshi = Moshi.Builder().build()
    private val backupAdapter = moshi.adapter(ClassBackupPayload::class.java).indent("  ")

    val settingsFlow: Flow<ClassSettingsEntity> = dao.observeSettings().map {
        it ?: SeedData.defaultSettings()
    }
    val studentsFlow: Flow<List<StudentEntity>> = dao.observeStudents()
    val officersFlow: Flow<List<ClassOfficerEntity>> = dao.observeOfficers()
    val attendanceFlow: Flow<List<AttendanceEntity>> = dao.observeAllAttendance()
    val schedulesFlow: Flow<List<ScheduleSlotEntity>> = dao.observeSchedules()
    val picketsFlow: Flow<List<PicketEntity>> = dao.observePickets()
    val cashFlow: Flow<List<CashTransactionEntity>> = dao.observeCashTransactions()
    val notesFlow: Flow<List<StudentNoteEntity>> = dao.observeStudentNotes()
    val journalFlow: Flow<List<JournalEntryEntity>> = dao.observeJournalEntries()

    suspend fun ensureSeededIfEmpty() = withContext(Dispatchers.IO) {
        val existingSettings = dao.getSettings()
        if (existingSettings == null) {
            resetToSeedData()
        }
    }

    suspend fun resetToSeedData() = withContext(Dispatchers.IO) {
        clearAllData()
        val students = SeedData.students()
        dao.upsertSettings(SeedData.defaultSettings())
        dao.upsertStudents(students)
        dao.upsertOfficers(SeedData.officers())
        dao.upsertAttendanceList(SeedData.attendance(students))
        dao.upsertSchedules(SeedData.schedules())
        dao.upsertPickets(SeedData.pickets())
        dao.upsertCashTransactions(SeedData.cashTransactions())
        dao.upsertStudentNotes(SeedData.studentNotes())
        dao.upsertJournalEntries(SeedData.journalEntries())
    }

    suspend fun clearAllData() = withContext(Dispatchers.IO) {
        dao.clearStudents()
        dao.clearOfficers()
        dao.clearAttendance()
        dao.clearSchedules()
        dao.clearPickets()
        dao.clearCashTransactions()
        dao.clearStudentNotes()
        dao.clearJournalEntries()
        // Simpan identitas dasar kelas agar tampilan tetap rapi
        dao.upsertSettings(SeedData.defaultSettings())
    }

    // Settings
    suspend fun saveSettings(settings: ClassSettingsEntity) = dao.upsertSettings(
        settings.copy(updatedAt = System.currentTimeMillis())
    )

    // Students
    suspend fun saveStudent(student: StudentEntity) = dao.upsertStudent(
        student.copy(updatedAt = System.currentTimeMillis())
    )

    suspend fun deleteStudent(student: StudentEntity) = dao.deleteStudent(student)

    // Officers
    suspend fun saveOfficer(officer: ClassOfficerEntity) = dao.upsertOfficer(
        officer.copy(updatedAt = System.currentTimeMillis())
    )

    suspend fun deleteOfficer(officer: ClassOfficerEntity) = dao.deleteOfficer(officer)

    // Attendance
    suspend fun saveAttendance(record: AttendanceEntity) = dao.upsertAttendance(
        record.copy(updatedAt = System.currentTimeMillis())
    )

    suspend fun markAllPresent(date: String, activeStudents: List<StudentEntity>) {
        val now = System.currentTimeMillis()
        val list = activeStudents.map { student ->
            AttendanceEntity(
                id = "${date}_${student.id}",
                classId = "VII-9",
                date = date,
                studentId = student.id,
                status = "H",
                note = "",
                updatedAt = now
            )
        }
        dao.upsertAttendanceList(list)
    }

    // Schedule & Picket
    suspend fun saveScheduleSlot(slot: ScheduleSlotEntity) = dao.upsertSchedule(
        slot.copy(updatedAt = System.currentTimeMillis())
    )

    suspend fun deleteScheduleSlot(slot: ScheduleSlotEntity) = dao.deleteSchedule(slot)

    suspend fun savePicket(picket: PicketEntity) = dao.upsertPicket(
        picket.copy(updatedAt = System.currentTimeMillis())
    )

    // Cash
    suspend fun saveCashTransaction(tx: CashTransactionEntity) = dao.upsertCashTransaction(
        tx.copy(updatedAt = System.currentTimeMillis())
    )

    suspend fun deleteCashTransaction(tx: CashTransactionEntity) = dao.deleteCashTransaction(tx)

    // Notes
    suspend fun saveStudentNote(note: StudentNoteEntity) = dao.upsertStudentNote(
        note.copy(updatedAt = System.currentTimeMillis())
    )

    suspend fun deleteStudentNote(note: StudentNoteEntity) = dao.deleteStudentNote(note)

    // Journal
    suspend fun saveJournalEntry(entry: JournalEntryEntity) = dao.upsertJournalEntry(
        entry.copy(updatedAt = System.currentTimeMillis())
    )

    suspend fun deleteJournalEntry(entry: JournalEntryEntity) = dao.deleteJournalEntry(entry)

    // Backup / Restore JSON (Supabase-ready schema)
    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val payload = ClassBackupPayload(
            schemaVersion = 1,
            exportedAt = DateUtilsId.todayIso(),
            targetCloudHint = "supabase_ready",
            settings = dao.getSettings() ?: SeedData.defaultSettings(),
            students = dao.getAllStudents(),
            officers = dao.getAllOfficers(),
            attendance = dao.getAllAttendance(),
            schedules = dao.getAllSchedules(),
            pickets = dao.getAllPickets(),
            cashTransactions = dao.getAllCashTransactions(),
            studentNotes = dao.getAllStudentNotes(),
            journalEntries = dao.getAllJournalEntries()
        )
        backupAdapter.toJson(payload)
    }

    suspend fun importBackupJson(json: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val payload = backupAdapter.fromJson(json)
                ?: throw IllegalArgumentException("Format file JSON tidak valid")
            dao.clearStudents()
            dao.clearOfficers()
            dao.clearAttendance()
            dao.clearSchedules()
            dao.clearPickets()
            dao.clearCashTransactions()
            dao.clearStudentNotes()
            dao.clearJournalEntries()
            dao.upsertSettings(payload.settings)
            dao.upsertStudents(payload.students)
            dao.upsertOfficers(payload.officers)
            dao.upsertAttendanceList(payload.attendance)
            dao.upsertSchedules(payload.schedules)
            dao.upsertPickets(payload.pickets)
            dao.upsertCashTransactions(payload.cashTransactions)
            dao.upsertStudentNotes(payload.studentNotes)
            dao.upsertJournalEntries(payload.journalEntries)
            payload.students.size
        }
    }

    // CSV Export (UTF-8 BOM so Microsoft Excel opens Indonesian characters cleanly)
    suspend fun exportStudentsCsv(): String = withContext(Dispatchers.IO) {
        val rows = dao.getAllStudents()
        buildString {
            append("\uFEFF")
            appendLine("NIS,NISN,Nama Lengkap,L/P,Tanggal Lahir,Alamat,HP Siswa,Nama Orang Tua,HP Orang Tua,Status")
            rows.forEach { s ->
                appendLine(
                    listOf(
                        s.nis, s.nisn, s.name, s.gender, s.birthDate,
                        s.address, s.studentPhone, s.parentName, s.parentPhone, s.status
                    ).joinToString(",") { DateUtilsId.sanitizeCsv(it) }
                )
            }
        }
    }

    suspend fun exportAttendanceCsv(monthKey: String): String = withContext(Dispatchers.IO) {
        val students = dao.getAllStudents()
        val records = dao.getAllAttendance().filter { it.date.startsWith(monthKey) }
        buildString {
            append("\uFEFF")
            appendLine("Bulan,NIS,Nama Lengkap,Hadir (H),Sakit (S),Izin (I),Alpa (A),Persentase Hadir (%)")
            students.forEach { s ->
                val sr = records.filter { it.studentId == s.id }
                val h = sr.count { it.status == "H" }
                val sk = sr.count { it.status == "S" }
                val iz = sr.count { it.status == "I" }
                val al = sr.count { it.status == "A" }
                val total = h + sk + iz + al
                val pct = if (total > 0) (h * 100 / total) else 0
                appendLine(
                    listOf(monthKey, s.nis, s.name, h.toString(), sk.toString(), iz.toString(), al.toString(), "$pct%")
                        .joinToString(",") { DateUtilsId.sanitizeCsv(it) }
                )
            }
        }
    }

    suspend fun exportCashCsv(): String = withContext(Dispatchers.IO) {
        val txs = dao.getAllCashTransactions()
        buildString {
            append("\uFEFF")
            appendLine("Tanggal,Jenis,Kategori,Nominal (Rp),Keterangan,Nama/Sumber,Bukti/Referensi")
            txs.forEach { tx ->
                appendLine(
                    listOf(
                        tx.date, tx.type, tx.category, tx.amount.toString(),
                        tx.description, tx.studentName, tx.receiptRef
                    ).joinToString(",") { DateUtilsId.sanitizeCsv(it) }
                )
            }
        }
    }
}
