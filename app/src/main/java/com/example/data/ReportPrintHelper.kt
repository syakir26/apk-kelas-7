package com.example.data

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient

/**
 * Helper untuk mencetak atau menyimpan PDF rapi melalui Android PrintManager
 * menggunakan format HTML print-friendly tanpa pustaka eksternal berat.
 */
object ReportPrintHelper {

    fun printHtml(context: Context, jobName: String, html: String, onDone: (Boolean) -> Unit = {}) {
        val webView = WebView(context)
        webView.settings.javaScriptEnabled = false
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = true

            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                if (printManager != null && view != null) {
                    val printAdapter = view.createPrintDocumentAdapter(jobName)
                    val attributes = PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                        .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                        .build()
                    printManager.print(jobName, printAdapter, attributes)
                    onDone(true)
                } else {
                    onDone(false)
                }
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    private fun baseCss() = """
        <style>
          body { font-family: Arial, sans-serif; color: #0F172A; margin: 24px; font-size: 11px; line-height: 1.45; }
          .header { border-bottom: 2px solid #0F5C52; padding-bottom: 10px; margin-bottom: 16px; }
          .title { font-size: 18px; font-weight: bold; color: #0F5C52; margin: 0; }
          .subtitle { font-size: 12px; color: #475569; margin: 3px 0 0 0; }
          .meta { margin: 10px 0 14px 0; font-size: 11px; background: #F4F7F6; padding: 8px 12px; border-radius: 6px; }
          table { width: 100%; border-collapse: collapse; margin-top: 8px; }
          th { background: #0F5C52; color: #ffffff; text-align: left; padding: 6px 8px; border: 1px solid #0F5C52; font-size: 10.5px; }
          td { padding: 5px 8px; border: 1px solid #CBD5E1; vertical-align: top; }
          tr:nth-child(even) td { background: #F8FAFC; }
          .right { text-align: right; }
          .center { text-align: center; }
          .badge-in { color: #0D9488; font-weight: bold; }
          .badge-out { color: #DC2626; font-weight: bold; }
          .summary { margin-top: 14px; font-size: 12px; font-weight: bold; }
          .sign { margin-top: 28px; display: flex; justify-content: flex-end; }
          .sign-box { text-align: center; width: 220px; }
          .sign-space { height: 50px; }
        </style>
    """.trimIndent()

    private fun esc(text: String): String = text
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    fun buildAttendanceHtml(
        settings: ClassSettingsEntity,
        monthKey: String,
        students: List<StudentEntity>,
        records: List<AttendanceEntity>
    ): String {
        val monthLabel = DateUtilsId.formatMonthLabel(monthKey)
        val filtered = records.filter { it.date.startsWith(monthKey) }
        val rows = students.mapIndexed { idx, s ->
            val sr = filtered.filter { it.studentId == s.id }
            val h = sr.count { it.status == "H" }
            val sk = sr.count { it.status == "S" }
            val iz = sr.count { it.status == "I" }
            val al = sr.count { it.status == "A" }
            val total = h + sk + iz + al
            val pct = if (total > 0) (h * 100 / total) else 0
            """
            <tr>
              <td class="center">${idx + 1}</td>
              <td>${esc(s.nis)}</td>
              <td>${esc(s.name)}</td>
              <td class="center">${esc(s.gender)}</td>
              <td class="center">$h</td>
              <td class="center">$sk</td>
              <td class="center">$iz</td>
              <td class="center">$al</td>
              <td class="center"><b>$pct%</b></td>
            </tr>
            """.trimIndent()
        }.joinToString("\n")

        return """
            <!DOCTYPE html><html><head><meta charset="utf-8">${baseCss()}</head><body>
              <div class="header">
                <p class="title">REKAPITULASI ABSENSI KELAS ${esc(settings.className)}</p>
                <p class="subtitle">${esc(settings.schoolName)} • Tahun Ajaran ${esc(settings.academicYear)} (${esc(settings.semester)})</p>
              </div>
              <div class="meta">
                <b>Periode:</b> ${esc(monthLabel)} &nbsp;|&nbsp;
                <b>Wali Kelas:</b> ${esc(settings.homeroomTeacher)} &nbsp;|&nbsp;
                <b>Dicetak:</b> ${esc(DateUtilsId.formatFullDate(DateUtilsId.todayIso()))}
              </div>
              <table>
                <thead>
                  <tr>
                    <th class="center">No</th><th>NIS</th><th>Nama Peserta Didik</th>
                    <th class="center">L/P</th><th class="center">H</th><th class="center">S</th>
                    <th class="center">I</th><th class="center">A</th><th class="center">% Hadir</th>
                  </tr>
                </thead>
                <tbody>$rows</tbody>
              </table>
              <div class="sign">
                <div class="sign-box">
                  <div>Wali Kelas ${esc(settings.className)}</div>
                  <div class="sign-space"></div>
                  <div><b>${esc(settings.homeroomTeacher)}</b></div>
                  <div>NIP. ${esc(settings.teacherNip)}</div>
                </div>
              </div>
            </body></html>
        """.trimIndent()
    }

    fun buildCashHtml(
        settings: ClassSettingsEntity,
        transactions: List<CashTransactionEntity>
    ): String {
        val totalIn = transactions.filter { it.type == "MASUK" }.sumOf { it.amount }
        val totalOut = transactions.filter { it.type == "KELUAR" }.sumOf { it.amount }
        val balance = totalIn - totalOut
        val rows = transactions.mapIndexed { idx, tx ->
            val cls = if (tx.type == "MASUK") "badge-in" else "badge-out"
            val sign = if (tx.type == "MASUK") "+" else "-"
            """
            <tr>
              <td class="center">${idx + 1}</td>
              <td>${esc(DateUtilsId.formatShortDate(tx.date))}</td>
              <td class="$cls">${esc(tx.type)}</td>
              <td>${esc(tx.category)}</td>
              <td>${esc(tx.description)}</td>
              <td>${esc(tx.receiptRef.ifBlank { "-" })}</td>
              <td class="right $cls">$sign${esc(DateUtilsId.formatRupiah(tx.amount))}</td>
            </tr>
            """.trimIndent()
        }.joinToString("\n")

        return """
            <!DOCTYPE html><html><head><meta charset="utf-8">${baseCss()}</head><body>
              <div class="header">
                <p class="title">LAPORAN KAS KELAS ${esc(settings.className)}</p>
                <p class="subtitle">${esc(settings.schoolName)} • Tahun Ajaran ${esc(settings.academicYear)} (${esc(settings.semester)})</p>
              </div>
              <div class="meta">
                <b>Total Pemasukan:</b> ${esc(DateUtilsId.formatRupiah(totalIn))} &nbsp;|&nbsp;
                <b>Total Pengeluaran:</b> ${esc(DateUtilsId.formatRupiah(totalOut))} &nbsp;|&nbsp;
                <b>Saldo Akhir:</b> ${esc(DateUtilsId.formatRupiah(balance))}
              </div>
              <table>
                <thead>
                  <tr>
                    <th class="center">No</th><th>Tanggal</th><th>Jenis</th><th>Kategori</th>
                    <th>Keterangan</th><th>Bukti</th><th class="right">Nominal</th>
                  </tr>
                </thead>
                <tbody>$rows</tbody>
              </table>
              <div class="summary">Saldo Kas Kelas Saat Ini: ${esc(DateUtilsId.formatRupiah(balance))}</div>
              <div class="sign">
                <div class="sign-box">
                  <div>Wali Kelas ${esc(settings.className)}</div>
                  <div class="sign-space"></div>
                  <div><b>${esc(settings.homeroomTeacher)}</b></div>
                  <div>NIP. ${esc(settings.teacherNip)}</div>
                </div>
              </div>
            </body></html>
        """.trimIndent()
    }

    fun buildStudentsProfileHtml(
        settings: ClassSettingsEntity,
        students: List<StudentEntity>,
        officers: List<ClassOfficerEntity>
    ): String {
        val officerRows = officers.mapIndexed { idx, o ->
            "<tr><td class='center'>${idx + 1}</td><td><b>${esc(o.roleTitle)}</b></td><td>${esc(o.personName)}</td><td>${esc(o.phone.ifBlank { "-" })}</td><td>${esc(o.description)}</td></tr>"
        }.joinToString("\n")

        val stuRows = students.mapIndexed { idx, s ->
            """
            <tr>
              <td class="center">${idx + 1}</td>
              <td>${esc(s.nis)} / ${esc(s.nisn)}</td>
              <td><b>${esc(s.name)}</b></td>
              <td class="center">${esc(s.gender)}</td>
              <td>${esc(DateUtilsId.formatShortDate(s.birthDate))}</td>
              <td>${esc(s.parentName)} (${esc(s.parentPhone)})</td>
              <td class="center">${esc(s.status)}</td>
            </tr>
            """.trimIndent()
        }.joinToString("\n")

        return """
            <!DOCTYPE html><html><head><meta charset="utf-8">${baseCss()}</head><body>
              <div class="header">
                <p class="title">DATA SISWA & STRUKTUR PENGURUS KELAS ${esc(settings.className)}</p>
                <p class="subtitle">${esc(settings.schoolName)} • Tahun Ajaran ${esc(settings.academicYear)} (${esc(settings.semester)})</p>
              </div>
              <h3>A. Struktur Pengurus Kelas</h3>
              <table>
                <thead><tr><th class="center">No</th><th>Jabatan</th><th>Nama</th><th>Kontak</th><th>Tugas</th></tr></thead>
                <tbody>$officerRows</tbody>
              </table>
              <h3 style="margin-top:18px;">B. Daftar Peserta Didik (${students.size} Siswa)</h3>
              <table>
                <thead>
                  <tr><th class="center">No</th><th>NIS / NISN</th><th>Nama Lengkap</th><th class="center">L/P</th><th>Tgl Lahir</th><th>Orang Tua / HP</th><th class="center">Status</th></tr>
                </thead>
                <tbody>$stuRows</tbody>
              </table>
              <div class="sign">
                <div class="sign-box">
                  <div>Wali Kelas ${esc(settings.className)}</div>
                  <div class="sign-space"></div>
                  <div><b>${esc(settings.homeroomTeacher)}</b></div>
                  <div>NIP. ${esc(settings.teacherNip)}</div>
                </div>
              </div>
            </body></html>
        """.trimIndent()
    }

    fun buildWhatsAppSummary(
        settings: ClassSettingsEntity,
        students: List<StudentEntity>,
        attendance: List<AttendanceEntity>,
        cash: List<CashTransactionEntity>,
        notes: List<StudentNoteEntity>,
        selectedDate: String
    ): String {
        val active = students.filter { it.status == "Aktif" }
        val todayAtt = attendance.filter { it.date == selectedDate }
        val h = todayAtt.count { it.status == "H" }
        val s = todayAtt.count { it.status == "S" }
        val i = todayAtt.count { it.status == "I" }
        val a = todayAtt.count { it.status == "A" }
        val totalIn = cash.filter { it.type == "MASUK" }.sumOf { it.amount }
        val totalOut = cash.filter { it.type == "KELUAR" }.sumOf { it.amount }
        val balance = totalIn - totalOut
        val openIssues = notes.count { !it.isResolved && it.category != "Prestasi" }
        val achievements = notes.count { it.category == "Prestasi" }
        val absentNames = todayAtt.filter { it.status != "H" }.mapNotNull { rec ->
            val st = students.find { it.id == rec.studentId }?.name
            if (st != null) "- $st (${rec.status}${if (rec.note.isNotBlank()) ": ${rec.note}" else ""})" else null
        }

        return buildString {
            appendLine("*LAPORAN HARIAN WALI KELAS ${settings.className}*")
            appendLine("${settings.schoolName} • TA ${settings.academicYear}")
            appendLine("Tanggal: ${DateUtilsId.formatFullDate(selectedDate)}")
            appendLine("──────────────────")
            appendLine("*1. Kehadiran Siswa* (Aktif: ${active.size} siswa)")
            appendLine("• Hadir: $h | Sakit: $s | Izin: $i | Alpa: $a")
            if (absentNames.isNotEmpty()) {
                appendLine("Ketidakhadiran:")
                absentNames.forEach { appendLine(it) }
            }
            appendLine()
            appendLine("*2. Kas Kelas*")
            appendLine("• Pemasukan: ${DateUtilsId.formatRupiah(totalIn)}")
            appendLine("• Pengeluaran: ${DateUtilsId.formatRupiah(totalOut)}")
            appendLine("• *Saldo Akhir: ${DateUtilsId.formatRupiah(balance)}*")
            appendLine()
            appendLine("*3. Catatan & Prestasi*")
            appendLine("• Perlu tindak lanjut: $openIssues catatan")
            appendLine("• Prestasi tercatat: $achievements prestasi")
            appendLine("──────────────────")
            append("Dilaporkan oleh: ${settings.homeroomTeacher}")
        }
    }
}
