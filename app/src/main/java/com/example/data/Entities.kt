package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

/**
 * Skema data lokal (Room) yang dirancang ramah sinkronisasi cloud (Supabase/PostgreSQL).
 * Seluruh entitas memakai String UUID/Key, field classId, dan timestamp updatedAt.
 */

@JsonClass(generateAdapter = true)
@Entity(tableName = "class_settings")
data class ClassSettingsEntity(
    @PrimaryKey val id: String = "VII-9",
    val schoolName: String = "SMP Negeri 1",
    val className: String = "VII 9",
    val academicYear: String = "2026/2027",
    val semester: String = "Ganjil",
    val homeroomTeacher: String = "Muhammad Syakir, S.Pd.",
    val teacherNip: String = "19890412 201903 1 008",
    val roomNumber: String = "Ruang 09 / Gedung B",
    val weeklyFeeAmount: Long = 5000L,
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val id: String,
    val classId: String = "VII-9",
    val nis: String,
    val nisn: String,
    val name: String,
    val gender: String, // "L" atau "P"
    val birthDate: String, // YYYY-MM-DD
    val address: String,
    val studentPhone: String,
    val parentName: String,
    val parentPhone: String,
    val status: String = "Aktif", // "Aktif", "Pindah", "Cuti"
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "class_officers")
data class ClassOfficerEntity(
    @PrimaryKey val id: String,
    val classId: String = "VII-9",
    val roleTitle: String,
    val personName: String,
    val studentId: String? = null,
    val phone: String = "",
    val sortOrder: Int = 0,
    val description: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "attendance")
data class AttendanceEntity(
    @PrimaryKey val id: String, // "${date}_${studentId}"
    val classId: String = "VII-9",
    val date: String, // YYYY-MM-DD
    val studentId: String,
    val status: String, // "H", "S", "I", "A"
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "schedule_slots")
data class ScheduleSlotEntity(
    @PrimaryKey val id: String,
    val classId: String = "VII-9",
    val dayOfWeek: Int, // 1=Senin .. 5=Jumat
    val periodOrder: Int,
    val timeRange: String,
    val subject: String,
    val teacherName: String = "",
    val isBreak: Boolean = false,
    val breakLabel: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "picket_schedules")
data class PicketEntity(
    @PrimaryKey val id: String,
    val classId: String = "VII-9",
    val dayOfWeek: Int, // 1=Senin .. 5=Jumat
    val membersText: String,
    val coordinator: String,
    val tasks: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "cash_transactions")
data class CashTransactionEntity(
    @PrimaryKey val id: String,
    val classId: String = "VII-9",
    val date: String, // YYYY-MM-DD
    val type: String, // "MASUK" atau "KELUAR"
    val category: String,
    val amount: Long,
    val description: String,
    val studentName: String = "",
    val receiptRef: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "student_notes")
data class StudentNoteEntity(
    @PrimaryKey val id: String,
    val classId: String = "VII-9",
    val date: String, // YYYY-MM-DD
    val studentId: String,
    val studentName: String,
    val category: String, // "Pembinaan", "Home Visit", "Panggilan Ortu", "Pelanggaran", "Prestasi"
    val urgency: String, // "Rendah", "Sedang", "Tinggi"
    val title: String,
    val detail: String,
    val followUp: String = "",
    val isResolved: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey val id: String,
    val classId: String = "VII-9",
    val entryType: String, // "RAPAT", "PROKER", "CHECKLIST"
    val date: String,
    val title: String,
    val summary: String,
    val pic: String = "",
    val status: String = "Terjadwal", // "Selesai", "Berjalan", "Terjadwal"
    val isDone: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class ClassBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAt: String,
    val targetCloudHint: String = "supabase_ready",
    val settings: ClassSettingsEntity,
    val students: List<StudentEntity>,
    val officers: List<ClassOfficerEntity>,
    val attendance: List<AttendanceEntity>,
    val schedules: List<ScheduleSlotEntity>,
    val pickets: List<PicketEntity>,
    val cashTransactions: List<CashTransactionEntity>,
    val studentNotes: List<StudentNoteEntity>,
    val journalEntries: List<JournalEntryEntity>
)
