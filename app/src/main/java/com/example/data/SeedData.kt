package com.example.data

object SeedData {

    fun defaultSettings(): ClassSettingsEntity = ClassSettingsEntity(
        id = "VII-9",
        schoolName = "SMP Negeri 1",
        className = "VII 9",
        academicYear = "2026/2027",
        semester = "Ganjil",
        homeroomTeacher = "Muhammad Syakir, S.Pd.",
        teacherNip = "19890412 201903 1 008",
        roomNumber = "Ruang 09 • Gedung B Lt. 2",
        weeklyFeeAmount = 5000L
    )

    fun students(): List<StudentEntity> {
        val bday1 = DateUtilsId.shortDateFromTodayOffset(2013, 2)
        val bday2 = DateUtilsId.shortDateFromTodayOffset(2013, 9)
        val bday3 = DateUtilsId.shortDateFromTodayOffset(2013, 18)
        return listOf(
            StudentEntity("s-01", "VII-9", "260701", "0134821901", "Aditya Pratama Putra", "L", "2013-03-14", "Jl. Merpati No. 12, Sukajadi", "081234560101", "Budi Pratama", "081298760101", "Aktif"),
            StudentEntity("s-02", "VII-9", "260702", "0134821902", "Aisyah Nur Ramadhani", "P", bday1, "Jl. Kenanga Raya No. 7", "081234560102", "Hendra Wijaya", "081298760102", "Aktif"),
            StudentEntity("s-03", "VII-9", "260703", "0134821903", "Bagas Saputra", "L", "2013-05-21", "Perum Griya Asri Blok C3", "081234560103", "Slamet Riyadi", "081298760103", "Aktif"),
            StudentEntity("s-04", "VII-9", "260704", "0134821904", "Citra Kirana Dewi", "P", "2013-08-09", "Jl. Ahmad Yani Gg. Melati 4", "081234560104", "Siti Aminah", "081298760104", "Aktif"),
            StudentEntity("s-05", "VII-9", "260705", "0134821905", "Dimas Arya Nugroho", "L", "2013-01-27", "Jl. Sudirman No. 88", "081234560105", "Agus Nugroho", "081298760105", "Aktif"),
            StudentEntity("s-06", "VII-9", "260706", "0134821906", "Fathiya Zahra Maulida", "P", bday2, "Jl. Cendana No. 23", "081234560106", "Rahmat Hidayat", "081298760106", "Aktif"),
            StudentEntity("s-07", "VII-9", "260707", "0134821907", "Galih Permana", "L", "2013-07-03", "Jl. Diponegoro No. 45", "081234560107", "Dedi Permana", "081298760107", "Aktif"),
            StudentEntity("s-08", "VII-9", "260708", "0134821908", "Hana Salsabila", "P", "2013-11-16", "Perum Taman Indah Blok A9", "081234560108", "Yusuf Mansur", "081298760108", "Aktif"),
            StudentEntity("s-09", "VII-9", "260709", "0134821909", "Ilham Kurniawan", "L", "2013-04-30", "Jl. Kartini No. 19", "081234560109", "Taufik Kurniawan", "081298760109", "Aktif"),
            StudentEntity("s-10", "VII-9", "260710", "0134821910", "Keysha Aurelia", "P", "2013-09-12", "Jl. Flamboyan No. 5", "081234560110", "Rina Marlina", "081298760110", "Aktif"),
            StudentEntity("s-11", "VII-9", "260711", "0134821911", "Muhammad Fajar Siddiq", "L", bday3, "Jl. Mawar Timur No. 31", "081234560111", "Abdul Karim", "081298760111", "Aktif"),
            StudentEntity("s-12", "VII-9", "260712", "0134821912", "Nadia Putri Larasati", "P", "2013-02-18", "Jl. Dahlia No. 14", "081234560112", "Eko Santoso", "081298760112", "Aktif"),
            StudentEntity("s-13", "VII-9", "260713", "0134821913", "Rafi Alfarizi", "L", "2013-06-25", "Jl. Gatot Subroto No. 60", "081234560113", "Irwan Setiawan", "081298760113", "Aktif"),
            StudentEntity("s-14", "VII-9", "260714", "0134821914", "Salma Khairunnisa", "P", "2013-10-08", "Perum Bumi Sejahtera B12", "081234560114", "Zainal Abidin", "081298760114", "Aktif"),
            StudentEntity("s-15", "VII-9", "260715", "0134821915", "Tegar Mahendra", "L", "2013-05-05", "Jl. Pahlawan No. 33", "081234560115", "Wahyu Mahendra", "081298760115", "Pindah"),
            StudentEntity("s-16", "VII-9", "260716", "0134821916", "Zahira Aulia Putri", "P", "2013-08-29", "Jl. Anggrek No. 11", "081234560116", "Ferry Gunawan", "081298760116", "Aktif")
        )
    }

    fun officers(): List<ClassOfficerEntity> = listOf(
        ClassOfficerEntity("of-01", "VII-9", "Wali Kelas", "Muhammad Syakir, S.Pd.", null, "081234500001", 1, "Pembina & Penanggung Jawab Kelas VII 9"),
        ClassOfficerEntity("of-02", "VII-9", "Ketua Kelas", "Aditya Pratama Putra", "s-01", "081234560101", 2, "Koordinator kelas & penghubung guru"),
        ClassOfficerEntity("of-03", "VII-9", "Wakil Ketua", "Aisyah Nur Ramadhani", "s-02", "081234560102", 3, "Mendampingi ketua & presensi harian"),
        ClassOfficerEntity("of-04", "VII-9", "Sekretaris 1", "Citra Kirana Dewi", "s-04", "081234560104", 4, "Buku absen, jurnal & notulen kelas"),
        ClassOfficerEntity("of-05", "VII-9", "Sekretaris 2", "Nadia Putri Larasati", "s-12", "081234560112", 5, "Arsip surat izin & papan informasi"),
        ClassOfficerEntity("of-06", "VII-9", "Bendahara 1", "Fathiya Zahra Maulida", "s-06", "081234560106", 6, "Pencatatan iuran & kas masuk"),
        ClassOfficerEntity("of-07", "VII-9", "Bendahara 2", "Salma Khairunnisa", "s-14", "081234560114", 7, "Nota pengeluaran & laporan bulanan"),
        ClassOfficerEntity("of-08", "VII-9", "Koord. Kebersihan", "Hana Salsabila", "s-08", "081234560108", 8, "Monitoring piket & Jumat Bersih"),
        ClassOfficerEntity("of-09", "VII-9", "Koord. Keamanan", "Bagas Saputra", "s-03", "081234560103", 9, "Ketertiban & keamanan barang kelas"),
        ClassOfficerEntity("of-10", "VII-9", "Koord. Olahraga & Literasi", "Muhammad Fajar Siddiq", "s-11", "081234560111", 10, "Peralatan PJOK & pojok baca kelas")
    )

    fun attendance(students: List<StudentEntity>): List<AttendanceEntity> {
        val activeStudents = students.filter { it.status == "Aktif" }
        val dates = DateUtilsId.currentWeekdays(10)
        val records = mutableListOf<AttendanceEntity>()
        dates.forEachIndexed { dayIdx, date ->
            activeStudents.forEachIndexed { stuIdx, student ->
                val (status, note) = when {
                    dayIdx == 0 && stuIdx == 2 -> "S" to "Demam (surat ortu)"
                    dayIdx == 0 && stuIdx == 7 -> "I" to "Acara keluarga"
                    dayIdx == 1 && stuIdx == 2 -> "S" to "Istirahat di rumah"
                    dayIdx == 1 && stuIdx == 11 -> "A" to "Belum ada keterangan"
                    dayIdx == 2 && stuIdx == 4 -> "I" to "Kontrol gigi"
                    dayIdx == 3 && stuIdx == 9 -> "S" to "Flu"
                    dayIdx == 4 && stuIdx == 12 -> "A" to "Terlambat konfirmasi"
                    dayIdx == 5 && stuIdx == 6 -> "I" to "Lomba futsal antar sekolah"
                    dayIdx == 6 && stuIdx == 0 -> "S" to "Sakit perut"
                    dayIdx == 7 && stuIdx == 13 -> "I" to "Urusan keluarga"
                    dayIdx == 8 && stuIdx == 4 -> "S" to "Batuk pilek"
                    dayIdx == 9 && stuIdx == 8 -> "A" to "Tanpa keterangan"
                    else -> "H" to ""
                }
                records.add(
                    AttendanceEntity(
                        id = "${date}_${student.id}",
                        classId = "VII-9",
                        date = date,
                        studentId = student.id,
                        status = status,
                        note = note
                    )
                )
            }
        }
        return records
    }

    fun schedules(): List<ScheduleSlotEntity> = listOf(
        // Senin (1)
        ScheduleSlotEntity("sc-1-1", "VII-9", 1, 1, "07:00 - 07:40", "Upacara Bendera", "Pembina Upacara", true, "Kegiatan Khusus"),
        ScheduleSlotEntity("sc-1-2", "VII-9", 1, 2, "07:40 - 09:00", "Bahasa Indonesia", "Muhammad Syakir, S.Pd.", false, ""),
        ScheduleSlotEntity("sc-1-3", "VII-9", 1, 3, "09:00 - 09:40", "Matematika", "Dra. Rina Kusuma", false, ""),
        ScheduleSlotEntity("sc-1-4", "VII-9", 1, 4, "09:40 - 10:00", "Istirahat Pertama", "", true, "Istirahat"),
        ScheduleSlotEntity("sc-1-5", "VII-9", 1, 5, "10:00 - 11:20", "IPA Terpadu", "Drs. Hendro Wibowo", false, ""),
        ScheduleSlotEntity("sc-1-6", "VII-9", 1, 6, "11:20 - 12:00", "IPS", "Sri Wahyuni, S.Pd.", false, ""),
        ScheduleSlotEntity("sc-1-7", "VII-9", 1, 7, "12:00 - 12:30", "Ishoma / Istirahat Kedua", "", true, "Istirahat"),
        ScheduleSlotEntity("sc-1-8", "VII-9", 1, 8, "12:30 - 13:50", "Bahasa Inggris", "Lia Maharani, S.Pd.", false, ""),

        // Selasa (2)
        ScheduleSlotEntity("sc-2-1", "VII-9", 2, 1, "07:00 - 07:20", "Literasi & Doa Pagi", "Wali Kelas VII 9", true, "Kegiatan Khusus"),
        ScheduleSlotEntity("sc-2-2", "VII-9", 2, 2, "07:20 - 08:40", "Matematika", "Dra. Rina Kusuma", false, ""),
        ScheduleSlotEntity("sc-2-3", "VII-9", 2, 3, "08:40 - 09:40", "PAI & Budi Pekerti", "Ust. H. Ahmad Fauzi, S.Ag.", false, ""),
        ScheduleSlotEntity("sc-2-4", "VII-9", 2, 4, "09:40 - 10:00", "Istirahat Pertama", "", true, "Istirahat"),
        ScheduleSlotEntity("sc-2-5", "VII-9", 2, 5, "10:00 - 11:20", "Bahasa Indonesia", "Muhammad Syakir, S.Pd.", false, ""),
        ScheduleSlotEntity("sc-2-6", "VII-9", 2, 6, "11:20 - 12:00", "Pendidikan Pancasila", "Bambang Sutrisno, S.Pd.", false, ""),
        ScheduleSlotEntity("sc-2-7", "VII-9", 2, 7, "12:00 - 12:30", "Ishoma / Istirahat Kedua", "", true, "Istirahat"),
        ScheduleSlotEntity("sc-2-8", "VII-9", 2, 8, "12:30 - 13:50", "Informatika", "Rizky Ramadhan, S.Kom.", false, ""),

        // Rabu (3)
        ScheduleSlotEntity("sc-3-1", "VII-9", 3, 1, "07:00 - 08:20", "PJOK", "Dian Permadi, S.Pd.", false, ""),
        ScheduleSlotEntity("sc-3-2", "VII-9", 3, 2, "08:20 - 09:40", "IPA Terpadu", "Drs. Hendro Wibowo", false, ""),
        ScheduleSlotEntity("sc-3-3", "VII-9", 3, 3, "09:40 - 10:00", "Istirahat Pertama", "", true, "Istirahat"),
        ScheduleSlotEntity("sc-3-4", "VII-9", 3, 4, "10:00 - 11:20", "Bahasa Inggris", "Lia Maharani, S.Pd.", false, ""),
        ScheduleSlotEntity("sc-3-5", "VII-9", 3, 5, "11:20 - 12:00", "Seni Budaya / Prakarya", "Dewi Kartika, S.Sn.", false, ""),
        ScheduleSlotEntity("sc-3-6", "VII-9", 3, 6, "12:00 - 12:30", "Ishoma / Istirahat Kedua", "", true, "Istirahat"),
        ScheduleSlotEntity("sc-3-7", "VII-9", 3, 7, "12:30 - 13:50", "Bimbingan Konseling", "Nurlaila, S.Psi.", false, ""),

        // Kamis (4)
        ScheduleSlotEntity("sc-4-1", "VII-9", 4, 1, "07:00 - 07:20", "Pembiasaan Karakter", "Wali Kelas VII 9", true, "Kegiatan Khusus"),
        ScheduleSlotEntity("sc-4-2", "VII-9", 4, 2, "07:20 - 08:40", "Bahasa Indonesia", "Muhammad Syakir, S.Pd.", false, ""),
        ScheduleSlotEntity("sc-4-3", "VII-9", 4, 3, "08:40 - 09:40", "IPS", "Sri Wahyuni, S.Pd.", false, ""),
        ScheduleSlotEntity("sc-4-4", "VII-9", 4, 4, "09:40 - 10:00", "Istirahat Pertama", "", true, "Istirahat"),
        ScheduleSlotEntity("sc-4-5", "VII-9", 4, 5, "10:00 - 11:20", "Pendidikan Pancasila", "Bambang Sutrisno, S.Pd.", false, ""),
        ScheduleSlotEntity("sc-4-6", "VII-9", 4, 6, "11:20 - 12:00", "Bahasa Daerah", "Siti Rohmah, S.Pd.", false, ""),
        ScheduleSlotEntity("sc-4-7", "VII-9", 4, 7, "12:00 - 12:30", "Ishoma / Istirahat Kedua", "", true, "Istirahat"),
        ScheduleSlotEntity("sc-4-8", "VII-9", 4, 8, "12:30 - 13:50", "Kokurikuler / P5", "Tim Fasilitator P5", true, "Kegiatan Khusus"),

        // Jumat (5)
        ScheduleSlotEntity("sc-5-1", "VII-9", 5, 1, "07:00 - 07:45", "Jumat Bersih / Rohani", "Wali Kelas VII 9", true, "Kegiatan Khusus"),
        ScheduleSlotEntity("sc-5-2", "VII-9", 5, 2, "07:45 - 09:05", "Seni Budaya / Prakarya", "Dewi Kartika, S.Sn.", false, ""),
        ScheduleSlotEntity("sc-5-3", "VII-9", 5, 3, "09:05 - 09:25", "Istirahat", "", true, "Istirahat"),
        ScheduleSlotEntity("sc-5-4", "VII-9", 5, 4, "09:25 - 10:45", "Matematika", "Dra. Rina Kusuma", false, ""),
        ScheduleSlotEntity("sc-5-5", "VII-9", 5, 5, "10:45 - 11:25", "Perwalian & Evaluasi Kelas", "Muhammad Syakir, S.Pd.", true, "Kegiatan Khusus")
    )

    fun pickets(): List<PicketEntity> = listOf(
        PicketEntity("pk-1", "VII-9", 1, "Aditya Pratama, Aisyah Nur, Bagas Saputra", "Aditya Pratama", "Menyapu lantai, menghapus papan tulis, merapikan meja guru"),
        PicketEntity("pk-2", "VII-9", 2, "Citra Kirana, Dimas Arya, Fathiya Zahra", "Citra Kirana", "Menyapu, mengepel sudut kelas, menyiram tanaman"),
        PicketEntity("pk-3", "VII-9", 3, "Galih Permana, Hana Salsabila, Ilham Kurniawan", "Hana Salsabila", "Membuang sampah terpilah, merapikan pojok baca"),
        PicketEntity("pk-4", "VII-9", 4, "Keysha Aurelia, M. Fajar Siddiq, Nadia Putri", "Nadia Putri", "Menyapu, membersihkan kaca jendela, merapikan kursi"),
        PicketEntity("pk-5", "VII-9", 5, "Rafi Alfarizi, Salma Khairunnisa, Zahira Aulia", "Salma Khairunnisa", "Koordinasi Jumat Bersih, cuci lap & isi ulang hand sanitizer")
    )

    fun cashTransactions(): List<CashTransactionEntity> = listOf(
        CashTransactionEntity("tx-01", "VII-9", DateUtilsId.daysAgoIso(2), "MASUK", "Iuran Mingguan", 75000L, "Iuran kas minggu ke-4 (15 siswa)", "Kelas VII 9", "KWT-024"),
        CashTransactionEntity("tx-02", "VII-9", DateUtilsId.daysAgoIso(4), "KELUAR", "Kebersihan", 35000L, "Beli sapu ijuk, pel, & sabun lantai", "", "NOTA-019"),
        CashTransactionEntity("tx-03", "VII-9", DateUtilsId.daysAgoIso(9), "MASUK", "Iuran Mingguan", 70000L, "Iuran kas minggu ke-3 (14 siswa)", "Kelas VII 9", "KWT-023"),
        CashTransactionEntity("tx-04", "VII-9", DateUtilsId.daysAgoIso(12), "KELUAR", "Perlengkapan", 45000L, "Spidol whiteboard 4 pcs & penghapus", "", "NOTA-018"),
        CashTransactionEntity("tx-05", "VII-9", DateUtilsId.daysAgoIso(16), "MASUK", "Donasi", 150000L, "Sumbangan paguyuban orang tua untuk pojok baca", "Paguyuban VII 9", "KWT-022"),
        CashTransactionEntity("tx-06", "VII-9", DateUtilsId.daysAgoIso(22), "KELUAR", "Konsumsi", 85000L, "Snack & air mineral rapat wali murid", "", "NOTA-017"),
        CashTransactionEntity("tx-07", "VII-9", DateUtilsId.daysAgoIso(35), "MASUK", "Iuran Mingguan", 280000L, "Rekap iuran bulan lalu (4 pekan)", "Kelas VII 9", "KWT-020"),
        CashTransactionEntity("tx-08", "VII-9", DateUtilsId.daysAgoIso(38), "KELUAR", "Lomba", 120000L, "Dekorasi mading & poster lomba kebersihan", "", "NOTA-015"),
        CashTransactionEntity("tx-09", "VII-9", DateUtilsId.daysAgoIso(65), "MASUK", "Iuran Mingguan", 260000L, "Rekap iuran 2 bulan lalu", "Kelas VII 9", "KWT-016"),
        CashTransactionEntity("tx-10", "VII-9", DateUtilsId.daysAgoIso(68), "KELUAR", "Kebersihan", 65000L, "Kotak P3K sederhana & tempat sampah", "", "NOTA-012")
    )

    fun studentNotes(): List<StudentNoteEntity> = listOf(
        StudentNoteEntity(
            id = "nt-01",
            classId = "VII-9",
            date = DateUtilsId.daysAgoIso(1),
            studentId = "s-02",
            studentName = "Aisyah Nur Ramadhani",
            category = "Prestasi",
            urgency = "Rendah",
            title = "Juara 2 Lomba Baca Puisi Tingkat Kabupaten",
            detail = "Mewakili SMP Negeri 1 dalam Festival Literasi Pelajar dan berhasil meraih Juara 2.",
            followUp = "Diapresiasi saat upacara Senin & dicatat di portofolio rapor.",
            isResolved = true
        ),
        StudentNoteEntity(
            id = "nt-02",
            classId = "VII-9",
            date = DateUtilsId.daysAgoIso(2),
            studentId = "s-12",
            studentName = "Nadia Putri Larasati",
            category = "Pelanggaran",
            urgency = "Tinggi",
            title = "Alpa tanpa keterangan & terlambat 2 kali minggu ini",
            detail = "Tidak hadir pada hari kemarin tanpa konfirmasi dari orang tua.",
            followUp = "Hubungi Ibu/Ayah via WA untuk klarifikasi & pendampingan pagi.",
            isResolved = false
        ),
        StudentNoteEntity(
            id = "nt-03",
            classId = "VII-9",
            date = DateUtilsId.daysAgoIso(5),
            studentId = "s-09",
            studentName = "Ilham Kurniawan",
            category = "Pembinaan",
            urgency = "Sedang",
            title = "Pendampingan fokus belajar mata pelajaran Matematika",
            detail = "Nilai latihan harian menurun; siswa tampak kesulitan pada materi pecahan.",
            followUp = "Dijadwalkan tutor sebaya bersama Aditya & koordinasi guru Mapel.",
            isResolved = false
        ),
        StudentNoteEntity(
            id = "nt-04",
            classId = "VII-9",
            date = DateUtilsId.daysAgoIso(8),
            studentId = "s-05",
            studentName = "Dimas Arya Nugroho",
            category = "Home Visit",
            urgency = "Sedang",
            title = "Kunjungan rumah pasca izin berturut-turut",
            detail = "Mengunjungi kediaman bersama guru BK. Orang tua sangat kooperatif dan mendukung pemulihan belajar.",
            followUp = "Monitoring kehadiran 2 pekan ke depan.",
            isResolved = true
        ),
        StudentNoteEntity(
            id = "nt-05",
            classId = "VII-9",
            date = DateUtilsId.daysAgoIso(11),
            studentId = "s-13",
            studentName = "Rafi Alfarizi",
            category = "Panggilan Ortu",
            urgency = "Tinggi",
            title = "Konsultasi penggunaan gawai saat jam pelajaran",
            detail = "Kedapatan membuka gim saat pembelajaran IPS berlangsung. Orang tua telah hadir menandatangani komitmen.",
            followUp = "Gawai dititipkan sementara di loker kelas selama jam KBM.",
            isResolved = true
        ),
        StudentNoteEntity(
            id = "nt-06",
            classId = "VII-9",
            date = DateUtilsId.daysAgoIso(15),
            studentId = "s-07",
            studentName = "Galih Permana",
            category = "Prestasi",
            urgency = "Rendah",
            title = "Kapten Tim Futsal Putra - Semifinalis Antar SMP",
            detail = "Menunjukkan jiwa kepemimpinan dan sportivitas tinggi selama turnamen.",
            followUp = "Sertifikat disimpan di arsip kesiswaan kelas.",
            isResolved = true
        )
    )

    fun journalEntries(): List<JournalEntryEntity> = listOf(
        // RAPAT
        JournalEntryEntity("jr-01", "VII-9", "RAPAT", DateUtilsId.daysAgoIso(3), "Rapat Paguyuban Wali Murid Persiapan SAS", "Membahas jadwal Sumatif Akhir Semester, pendampingan belajar di rumah, dan transparansi saldo kas kelas.", "Wali Kelas & Bendahara", "Selesai", true),
        JournalEntryEntity("jr-02", "VII-9", "RAPAT", DateUtilsId.daysAgoIso(14), "Koordinasi Wali Kelas & Tim BK", "Pemetaan siswa yang membutuhkan pendampingan intensif kehadiran dan hasil belajar semester ganjil.", "Wali Kelas & Guru BK", "Selesai", true),
        JournalEntryEntity("jr-03", "VII-9", "RAPAT", DateUtilsId.daysFromNowIso(7), "Evaluasi Pengurus Kelas Bulanan", "Meninjau pelaksanaan piket kebersihan, pojok baca, serta persiapan pembagian rapor.", "Pengurus Kelas VII 9", "Terjadwal", false),

        // PROKER
        JournalEntryEntity("pr-01", "VII-9", "PROKER", "Juli - Agustus 2026", "Pembentukan Struktur & Kesepakatan Kelas", "Pemilihan pengurus secara demokratis serta penyusunan keyakinan kelas bersama siswa.", "Wali Kelas", "Selesai", true),
        JournalEntryEntity("pr-02", "VII-9", "PROKER", "September - Oktober 2026", "Revitalisasi Pojok Baca & Mading Literasi", "Pengadaan rak buku mini dan jadwal rotasi karya siswa tiap dua pekan.", "Koord. Literasi", "Berjalan", false),
        JournalEntryEntity("pr-03", "VII-9", "PROKER", "November - Desember 2026", "Persiapan SAS & Class Meeting", "Monitoring ketuntasan tugas lintas mapel serta pemilihan perwakilan lomba class meeting.", "Ketua Kelas", "Berjalan", false),
        JournalEntryEntity("pr-04", "VII-9", "PROKER", "Desember 2026", "Pembagian Rapor Semester Ganjil", "Penataan ruang pameran karya siswa dan jadwal sesi konsultasi orang tua bergilir.", "Wali Kelas", "Terjadwal", false),

        // CHECKLIST
        JournalEntryEntity("ck-01", "VII-9", "CHECKLIST", "Desember 2026", "Input & Validasi Leger Nilai Semua Mapel", "Pastikan seluruh nilai formatif & sumatif telah masuk e-Rapor.", "Wali Kelas", "Berjalan", false),
        JournalEntryEntity("ck-02", "VII-9", "CHECKLIST", "Desember 2026", "Rekapitulasi Kehadiran Semester (S/I/A)", "Cocokkan buku absen fisik dengan rekap aplikasi.", "Sekretaris 1", "Selesai", true),
        JournalEntryEntity("ck-03", "VII-9", "CHECKLIST", "Desember 2026", "Arsip Surat Izin & Keterangan Dokter", "Bundel rapi dalam map ordner administrasi kelas VII 9.", "Sekretaris 2", "Selesai", true),
        JournalEntryEntity("ck-04", "VII-9", "CHECKLIST", "Desember 2026", "Cetak Draft Rapor & Catatan Wali Kelas", "Tulis umpan balik positif & membangun untuk setiap peserta didik.", "Wali Kelas", "Terjadwal", false),
        JournalEntryEntity("ck-05", "VII-9", "CHECKLIST", "Desember 2026", "Laporan Pertanggungjawaban Kas Kelas", "Sertakan bukti kuitansi dan bagikan ringkasan ke grup paguyuban.", "Bendahara 1 & 2", "Berjalan", false)
    )
}
