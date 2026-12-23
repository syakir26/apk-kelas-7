package com.example.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface ClassAdminDao {
    // Settings
    @Query("SELECT * FROM class_settings WHERE id = 'VII-9' LIMIT 1")
    fun observeSettings(): Flow<ClassSettingsEntity?>

    @Query("SELECT * FROM class_settings WHERE id = 'VII-9' LIMIT 1")
    suspend fun getSettings(): ClassSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: ClassSettingsEntity)

    // Students
    @Query("SELECT * FROM students ORDER BY name ASC")
    fun observeStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students ORDER BY name ASC")
    suspend fun getAllStudents(): List<StudentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudent(student: StudentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudents(students: List<StudentEntity>)

    @Delete
    suspend fun deleteStudent(student: StudentEntity)

    @Query("DELETE FROM students")
    suspend fun clearStudents()

    // Officers
    @Query("SELECT * FROM class_officers ORDER BY sortOrder ASC")
    fun observeOfficers(): Flow<List<ClassOfficerEntity>>

    @Query("SELECT * FROM class_officers ORDER BY sortOrder ASC")
    suspend fun getAllOfficers(): List<ClassOfficerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOfficer(officer: ClassOfficerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOfficers(officers: List<ClassOfficerEntity>)

    @Delete
    suspend fun deleteOfficer(officer: ClassOfficerEntity)

    @Query("DELETE FROM class_officers")
    suspend fun clearOfficers()

    // Attendance
    @Query("SELECT * FROM attendance ORDER BY date DESC")
    fun observeAllAttendance(): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance ORDER BY date DESC")
    suspend fun getAllAttendance(): List<AttendanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendance(record: AttendanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAttendanceList(records: List<AttendanceEntity>)

    @Query("DELETE FROM attendance")
    suspend fun clearAttendance()

    // Schedule
    @Query("SELECT * FROM schedule_slots ORDER BY dayOfWeek ASC, periodOrder ASC")
    fun observeSchedules(): Flow<List<ScheduleSlotEntity>>

    @Query("SELECT * FROM schedule_slots ORDER BY dayOfWeek ASC, periodOrder ASC")
    suspend fun getAllSchedules(): List<ScheduleSlotEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedule(slot: ScheduleSlotEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedules(slots: List<ScheduleSlotEntity>)

    @Delete
    suspend fun deleteSchedule(slot: ScheduleSlotEntity)

    @Query("DELETE FROM schedule_slots")
    suspend fun clearSchedules()

    // Picket
    @Query("SELECT * FROM picket_schedules ORDER BY dayOfWeek ASC")
    fun observePickets(): Flow<List<PicketEntity>>

    @Query("SELECT * FROM picket_schedules ORDER BY dayOfWeek ASC")
    suspend fun getAllPickets(): List<PicketEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPicket(picket: PicketEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPickets(pickets: List<PicketEntity>)

    @Query("DELETE FROM picket_schedules")
    suspend fun clearPickets()

    // Cash
    @Query("SELECT * FROM cash_transactions ORDER BY date DESC, updatedAt DESC")
    fun observeCashTransactions(): Flow<List<CashTransactionEntity>>

    @Query("SELECT * FROM cash_transactions ORDER BY date DESC, updatedAt DESC")
    suspend fun getAllCashTransactions(): List<CashTransactionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCashTransaction(tx: CashTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCashTransactions(txs: List<CashTransactionEntity>)

    @Delete
    suspend fun deleteCashTransaction(tx: CashTransactionEntity)

    @Query("DELETE FROM cash_transactions")
    suspend fun clearCashTransactions()

    // Student Notes
    @Query("SELECT * FROM student_notes ORDER BY date DESC, updatedAt DESC")
    fun observeStudentNotes(): Flow<List<StudentNoteEntity>>

    @Query("SELECT * FROM student_notes ORDER BY date DESC, updatedAt DESC")
    suspend fun getAllStudentNotes(): List<StudentNoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudentNote(note: StudentNoteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStudentNotes(notes: List<StudentNoteEntity>)

    @Delete
    suspend fun deleteStudentNote(note: StudentNoteEntity)

    @Query("DELETE FROM student_notes")
    suspend fun clearStudentNotes()

    // Journal Entries
    @Query("SELECT * FROM journal_entries ORDER BY date DESC, updatedAt DESC")
    fun observeJournalEntries(): Flow<List<JournalEntryEntity>>

    @Query("SELECT * FROM journal_entries ORDER BY date DESC, updatedAt DESC")
    suspend fun getAllJournalEntries(): List<JournalEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJournalEntry(entry: JournalEntryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJournalEntries(entries: List<JournalEntryEntity>)

    @Delete
    suspend fun deleteJournalEntry(entry: JournalEntryEntity)

    @Query("DELETE FROM journal_entries")
    suspend fun clearJournalEntries()
}

@Database(
    entities = [
        ClassSettingsEntity::class,
        StudentEntity::class,
        ClassOfficerEntity::class,
        AttendanceEntity::class,
        ScheduleSlotEntity::class,
        PicketEntity::class,
        CashTransactionEntity::class,
        StudentNoteEntity::class,
        JournalEntryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dao(): ClassAdminDao
}
