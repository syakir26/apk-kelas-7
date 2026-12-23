package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.DateUtilsId
import com.example.ui.AppModule
import com.example.ui.ClassAdminUiState
import com.example.ui.components.AdminCard
import com.example.ui.components.InitialAvatar
import com.example.ui.components.KpiCard
import com.example.ui.components.SectionHeader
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
fun DashboardScreen(
    state: ClassAdminUiState,
    onNavigate: (AppModule) -> Unit,
    modifier: Modifier = Modifier
) {
    val today = DateUtilsId.todayIso()
    val todayRecords = remember(state.attendance, today) {
        state.attendance.filter { it.date == today }
    }
    val activeCount = state.activeStudents.size
    val hadirToday = todayRecords.count { it.status == "H" }
    val sakitToday = todayRecords.count { it.status == "S" }
    val izinToday = todayRecords.count { it.status == "I" }
    val alpaToday = todayRecords.count { it.status == "A" }
    val pctToday = if (todayRecords.isNotEmpty()) (hadirToday * 100 / todayRecords.size) else 0

    // Upcoming birthdays within 30 days
    val upcomingBirthdays = remember(state.activeStudents) {
        state.activeStudents.mapNotNull { st ->
            val days = DateUtilsId.daysUntilBirthday(st.birthDate)
            if (days != null && days <= 30) st to days else null
        }.sortedBy { it.second }.take(5)
    }

    // Recent 5 attendance days chart data
    val recentDaysChart = remember(state.attendance) {
        val days = state.attendance.map { it.date }.distinct().sorted().takeLast(6)
        days.map { d ->
            val list = state.attendance.filter { it.date == d }
            val h = list.count { it.status == "H" }
            val total = list.size.coerceAtLeast(1)
            d.takeLast(2) to (h.toFloat() / total.toFloat())
        }
    }

    // Recent 3 months cash flow chart data
    val cashMonthsChart = remember(state.cashTransactions) {
        val months = state.cashTransactions.map { it.date.take(7) }.distinct().sorted().takeLast(4)
        months.map { mk ->
            val inc = state.cashTransactions.filter { it.date.startsWith(mk) && it.type == "MASUK" }.sumOf { it.amount }
            val out = state.cashTransactions.filter { it.date.startsWith(mk) && it.type == "KELUAR" }.sumOf { it.amount }
            Triple(DateUtilsId.formatMonthLabel(mk).take(3), inc, out)
        }
    }

    val recentNotes = remember(state.studentNotes) {
        state.studentNotes.take(3)
    }

    val maleCount = state.activeStudents.count { it.gender == "L" }
    val femaleCount = state.activeStudents.count { it.gender == "P" }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFFF0F9F7))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_classroom_banner_1797995643777),
                    contentDescription = "Ilustrasi Administrasi Kelas VII 9",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xF5FFFFFF),
                                    Color(0xE8EEF7F5),
                                    Color(0x88EEF7F5)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    StatusPill(
                        text = "Semester ${state.settings.semester} • TA ${state.settings.academicYear}",
                        textColor = BrandEmeraldDark,
                        bgColor = BrandMintSoft
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Kelas ${state.settings.className}",
                        style = MaterialTheme.typography.displaySmall,
                        color = BrandEmeraldDark
                    )
                    Text(
                        text = "${state.settings.schoolName} • ${state.settings.roomNumber}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Wali Kelas: ${state.settings.homeroomTeacher}",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onNavigate(AppModule.ATTENDANCE) },
                            colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                            modifier = Modifier.testTag("quick_attendance_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.FactCheck,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Isi Absensi")
                        }
                        OutlinedButton(
                            onClick = { onNavigate(AppModule.REPORTS) },
                            modifier = Modifier.testTag("quick_print_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Print,
                                contentDescription = null,
                                tint = BrandEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cetak / WA", color = BrandEmerald)
                        }
                    }
                }
            }
        }

        // KPI Grid 2x2
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(
                        title = "Kehadiran Hari Ini",
                        value = if (todayRecords.isEmpty()) "Belum" else "$pctToday%",
                        subtitle = "H:$hadirToday • S:$sakitToday • I:$izinToday • A:$alpaToday",
                        icon = Icons.Outlined.CheckCircle,
                        tint = AccentTeal,
                        tintBg = AccentTealSoft,
                        monoValue = todayRecords.isNotEmpty(),
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppModule.ATTENDANCE) }
                    )
                    KpiCard(
                        title = "Siswa Aktif",
                        value = "$activeCount Siswa",
                        subtitle = "L: $maleCount • P: $femaleCount (${state.students.size} total)",
                        icon = Icons.Outlined.Groups,
                        tint = BrandEmerald,
                        tintBg = BrandMintSoft,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppModule.STUDENTS) }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiCard(
                        title = "Saldo Kas Kelas",
                        value = DateUtilsId.formatRupiahCompact(state.cashBalance),
                        subtitle = DateUtilsId.formatRupiah(state.cashBalance),
                        icon = Icons.Outlined.AccountBalanceWallet,
                        tint = AccentBlue,
                        tintBg = AccentBlueSoft,
                        monoValue = true,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppModule.CASH) }
                    )
                    KpiCard(
                        title = "Perlu Tindak Lanjut",
                        value = "${state.openAlertCount} Catatan",
                        subtitle = "${state.studentNotes.count { it.category == "Prestasi" }} prestasi tercatat",
                        icon = Icons.Outlined.WarningAmber,
                        tint = if (state.openAlertCount > 0) AccentRed else AccentAmber,
                        tintBg = if (state.openAlertCount > 0) AccentRedSoft else AccentAmberSoft,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppModule.NOTES) }
                    )
                }
            }
        }

        // Attendance Mini Bar Chart
        item {
            AdminCard {
                SectionHeader(
                    title = "Tren Kehadiran Harian",
                    subtitle = "Persentase siswa hadir per tanggal terakhir",
                    actionLabel = "Lihat",
                    onAction = { onNavigate(AppModule.ATTENDANCE) }
                )
                Spacer(modifier = Modifier.height(14.dp))
                if (recentDaysChart.isEmpty()) {
                    Text(
                        "Belum ada data absensi untuk ditampilkan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        recentDaysChart.forEach { (label, ratio) ->
                            val pct = (ratio * 100).toInt()
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "$pct%",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = JetBrainsMono,
                                        fontSize = 10.sp
                                    ),
                                    color = BrandEmeraldDark
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(26.dp)
                                        .height((74f * ratio.coerceIn(0.08f, 1f)).dp)
                                        .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                                        .background(
                                            if (pct >= 90) BrandEmerald
                                            else if (pct >= 75) AccentAmber
                                            else AccentRed
                                        )
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Tgl $label",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // Cash Flow Mini Chart
        item {
            AdminCard {
                SectionHeader(
                    title = "Ringkasan Arus Kas",
                    subtitle = "Perbandingan pemasukan & pengeluaran bulanan",
                    actionLabel = "Kelola",
                    onAction = { onNavigate(AppModule.CASH) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    LegendDot(color = AccentTeal, label = "Pemasukan (${DateUtilsId.formatRupiahCompact(state.totalCashIn)})")
                    LegendDot(color = AccentRed, label = "Pengeluaran (${DateUtilsId.formatRupiahCompact(state.totalCashOut)})")
                }
                Spacer(modifier = Modifier.height(12.dp))
                if (cashMonthsChart.isEmpty()) {
                    Text(
                        "Belum ada transaksi kas tercatat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                } else {
                    val maxVal = cashMonthsChart.maxOf { maxOf(it.second, it.third) }.coerceAtLeast(1L)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                    ) {
                        val groupW = size.width / cashMonthsChart.size.toFloat()
                        val barW = (groupW * 0.28f).coerceAtMost(36f)
                        val gap = 8f
                        val chartH = size.height - 8f

                        // baseline
                        drawLine(
                            color = Color(0xFFE2EAE7),
                            start = Offset(0f, chartH),
                            end = Offset(size.width, chartH),
                            strokeWidth = 2f
                        )

                        cashMonthsChart.forEachIndexed { idx, (_, inc, out) ->
                            val cx = groupW * idx + groupW / 2f
                            val hIn = (inc.toFloat() / maxVal.toFloat()) * (chartH - 12f)
                            val hOut = (out.toFloat() / maxVal.toFloat()) * (chartH - 12f)
                            drawRoundRect(
                                color = AccentTeal,
                                topLeft = Offset(cx - barW - gap / 2f, chartH - hIn),
                                size = Size(barW, hIn.coerceAtLeast(4f)),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                            drawRoundRect(
                                color = AccentRed,
                                topLeft = Offset(cx + gap / 2f, chartH - hOut),
                                size = Size(barW, hOut.coerceAtLeast(4f)),
                                cornerRadius = CornerRadius(6f, 6f)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth()) {
                        cashMonthsChart.forEach { (month, _, _) ->
                            Text(
                                text = month,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                modifier = Modifier.weight(1f),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Birthday Reminders
        item {
            AdminCard {
                SectionHeader(
                    title = "Pengingat Ulang Tahun",
                    subtitle = "Siswa berulang tahun dalam 30 hari ke depan",
                    actionLabel = "Data Siswa",
                    onAction = { onNavigate(AppModule.STUDENTS) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (upcomingBirthdays.isEmpty()) {
                    Text(
                        "Tidak ada ulang tahun siswa dalam 30 hari ke depan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        upcomingBirthdays.forEach { (student, daysLeft) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(AccentAmberSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Cake,
                                        contentDescription = "Ulang tahun",
                                        tint = AccentAmber,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = student.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = DateUtilsId.formatShortDate(student.birthDate),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }
                                StatusPill(
                                    text = if (daysLeft == 0) "Hari Ini!" else "$daysLeft hari lagi",
                                    textColor = if (daysLeft <= 3) AccentAmber else BrandEmeraldDark,
                                    bgColor = if (daysLeft <= 3) AccentAmberSoft else BrandMintSoft
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Notes & Achievements
        item {
            AdminCard {
                SectionHeader(
                    title = "Catatan & Prestasi Terbaru",
                    subtitle = "Log wali kelas, BK, dan capaian peserta didik",
                    actionLabel = "Semua",
                    onAction = { onNavigate(AppModule.NOTES) }
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (recentNotes.isEmpty()) {
                    Text(
                        "Belum ada catatan terbaru.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        recentNotes.forEach { note ->
                            val isAchievement = note.category == "Prestasi"
                            Surface(
                                color = if (isAchievement) BrandMintPale else Color(0xFFFAFBFB),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (isAchievement) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(BrandMintSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.EmojiEvents,
                                                contentDescription = "Prestasi",
                                                tint = BrandEmerald,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    } else {
                                        InitialAvatar(name = note.studentName, sizeDp = 36)
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = note.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "${note.studentName} • ${DateUtilsId.formatShortDate(note.date)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextMuted
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusPill(
                                        text = note.category,
                                        textColor = when (note.category) {
                                            "Prestasi" -> BrandEmeraldDark
                                            "Pelanggaran" -> AccentRed
                                            else -> AccentAmber
                                        },
                                        bgColor = when (note.category) {
                                            "Prestasi" -> BrandMintSoft
                                            "Pelanggaran" -> AccentRedSoft
                                            else -> AccentAmberSoft
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick Module Shortcuts
        item {
            AdminCard {
                Text(
                    text = "Akses Cepat Modul",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onNavigate(AppModule.SCHEDULE) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.CalendarMonth, null, Modifier.size(16.dp), tint = BrandEmerald)
                        Spacer(Modifier.width(4.dp))
                        Text("Jadwal", color = BrandEmerald, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onNavigate(AppModule.JOURNAL) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.FactCheck, null, Modifier.size(16.dp), tint = BrandEmerald)
                        Spacer(Modifier.width(4.dp))
                        Text("Jurnal", color = BrandEmerald, maxLines = 1)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}
