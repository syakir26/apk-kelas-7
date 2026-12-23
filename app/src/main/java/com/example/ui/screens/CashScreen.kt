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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowDownward
import androidx.compose.material.icons.outlined.ArrowUpward
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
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
import com.example.data.CashTransactionEntity
import com.example.data.DateUtilsId
import com.example.ui.ClassAdminUiState
import com.example.ui.components.AdminCard
import com.example.ui.components.ConfirmDangerDialog
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.AccentRed
import com.example.ui.theme.AccentRedSoft
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentTealSoft
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.BrandEmerald
import com.example.ui.theme.BrandEmeraldDark
import com.example.ui.theme.BrandMintPale
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CashScreen(
    state: ClassAdminUiState,
    onSaveTransaction: (CashTransactionEntity) -> Unit,
    onDeleteTransaction: (CashTransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var typeFilter by remember { mutableStateOf("Semua") }
    var editingTx by remember { mutableStateOf<CashTransactionEntity?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    var deletingTx by remember { mutableStateOf<CashTransactionEntity?>(null) }

    val filteredTx = remember(state.cashTransactions, typeFilter) {
        if (typeFilter == "Semua") state.cashTransactions
        else state.cashTransactions.filter { it.type == typeFilter }
    }

    val monthlyRecap = remember(state.cashTransactions) {
        state.cashTransactions
            .groupBy { it.date.take(7) }
            .entries
            .sortedByDescending { it.key }
            .map { (monthKey, items) ->
                val inc = items.filter { it.type == "MASUK" }.sumOf { it.amount }
                val out = items.filter { it.type == "KELUAR" }.sumOf { it.amount }
                Triple(monthKey, inc, out)
            }
    }

    Box(modifier = modifier.fillMaxSize().testTag("cash_screen")) {
        Column(modifier = Modifier.fillMaxSize()) {
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = BrandEmerald
            ) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Transaksi") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Rekap Bulanan") })
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Balance Summary Header
                item {
                    AdminCard(containerColor = BrandEmerald) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Saldo Kas Kelas ${state.settings.className}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFFD9EFEA)
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = DateUtilsId.formatRupiah(state.cashBalance),
                                    style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMono),
                                    color = Color.White
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x28FFFFFF)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.AccountBalanceWallet, "Saldo kas", tint = Color.White)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        HorizontalDivider(color = Color(0x33FFFFFF))
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Total Pemasukan", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD9EFEA))
                                Text(
                                    DateUtilsId.formatRupiah(state.totalCashIn),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono),
                                    color = Color(0xFF99F6E4)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Total Pengeluaran", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD9EFEA))
                                Text(
                                    DateUtilsId.formatRupiah(state.totalCashOut),
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono),
                                    color = Color(0xFFFECACA)
                                )
                            }
                        }
                    }
                }

                if (selectedTab == 0) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Semua" to "Semua", "MASUK" to "Pemasukan", "KELUAR" to "Pengeluaran").forEach { (key, label) ->
                                FilterChip(
                                    selected = typeFilter == key,
                                    onClick = { typeFilter = key },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = BrandMintPale,
                                        selectedLabelColor = BrandEmeraldDark
                                    )
                                )
                            }
                        }
                    }

                    if (filteredTx.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "Belum ada transaksi",
                                message = "Catat pemasukan iuran/donasi atau pengeluaran kebutuhan kelas.",
                                icon = Icons.Outlined.ReceiptLong,
                                actionText = "Catat Transaksi",
                                onAction = {
                                    editingTx = null
                                    showDialog = true
                                }
                            )
                        }
                    } else {
                        items(filteredTx, key = { it.id }) { tx ->
                            val isIn = tx.type == "MASUK"
                            AdminCard(contentPadding = PaddingValues(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(if (isIn) AccentTealSoft else AccentRedSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isIn) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward,
                                            contentDescription = tx.type,
                                            tint = if (isIn) AccentTeal else AccentRed,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tx.description, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Spacer(Modifier.height(2.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            StatusPill(
                                                text = tx.category,
                                                textColor = if (isIn) AccentTeal else AccentRed,
                                                bgColor = if (isIn) AccentTealSoft else AccentRedSoft
                                            )
                                            Text(
                                                text = DateUtilsId.formatShortDate(tx.date),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                        if (tx.receiptRef.isNotBlank() || tx.studentName.isNotBlank()) {
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = listOfNotNull(
                                                    tx.studentName.takeIf { it.isNotBlank() }?.let { "Dari: $it" },
                                                    tx.receiptRef.takeIf { it.isNotBlank() }?.let { "Bukti: $it" }
                                                ).joinToString(" • "),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = (if (isIn) "+" else "-") + DateUtilsId.formatRupiah(tx.amount),
                                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono, fontWeight = FontWeight.Bold),
                                            color = if (isIn) AccentTeal else AccentRed
                                        )
                                        Row {
                                            IconButton(onClick = {
                                                editingTx = tx
                                                showDialog = true
                                            }) {
                                                Icon(Icons.Outlined.Edit, "Ubah transaksi", tint = BrandEmerald, modifier = Modifier.size(18.dp))
                                            }
                                            IconButton(onClick = { deletingTx = tx }) {
                                                Icon(Icons.Outlined.Delete, "Hapus transaksi", tint = AccentRed, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Monthly recap tab
                    if (monthlyRecap.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "Belum ada rekap bulanan",
                                message = "Tambahkan transaksi untuk melihat rekap otomatis per bulan.",
                                icon = Icons.Outlined.ReceiptLong
                            )
                        }
                    } else {
                        items(monthlyRecap, key = { it.first }) { (mk, inc, out) ->
                            val net = inc - out
                            AdminCard {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = DateUtilsId.formatMonthLabel(mk),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = BrandEmeraldDark
                                    )
                                    StatusPill(
                                        text = (if (net >= 0) "+" else "") + DateUtilsId.formatRupiahCompact(net),
                                        textColor = if (net >= 0) AccentTeal else AccentRed,
                                        bgColor = if (net >= 0) AccentTealSoft else AccentRedSoft
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                HorizontalDivider(color = BorderHairline)
                                Spacer(Modifier.height(10.dp))
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Pemasukan", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        Text(DateUtilsId.formatRupiah(inc), style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono), color = AccentTeal)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Pengeluaran", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        Text(DateUtilsId.formatRupiah(out), style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono), color = AccentRed)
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
                editingTx = null
                showDialog = true
            },
            containerColor = BrandEmerald,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("add_cash_fab")
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Tambah transaksi kas")
        }
    }

    if (showDialog) {
        CashFormDialog(
            initial = editingTx,
            onDismiss = { showDialog = false },
            onSave = {
                onSaveTransaction(it)
                showDialog = false
            }
        )
    }

    deletingTx?.let { tx ->
        ConfirmDangerDialog(
            title = "Hapus Transaksi Kas?",
            message = "${tx.description} (${DateUtilsId.formatRupiah(tx.amount)}) akan dihapus.",
            confirmText = "Hapus",
            onConfirm = {
                onDeleteTransaction(tx)
                deletingTx = null
            },
            onDismiss = { deletingTx = null }
        )
    }
}

@Composable
private fun CashFormDialog(
    initial: CashTransactionEntity?,
    onDismiss: () -> Unit,
    onSave: (CashTransactionEntity) -> Unit
) {
    var type by remember { mutableStateOf(initial?.type ?: "MASUK") }
    var date by remember { mutableStateOf(initial?.date ?: DateUtilsId.todayIso()) }
    var category by remember { mutableStateOf(initial?.category ?: if (type == "MASUK") "Iuran Mingguan" else "Kebersihan") }
    var amountText by remember { mutableStateOf(initial?.amount?.toString() ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var studentName by remember { mutableStateOf(initial?.studentName ?: "") }
    var receiptRef by remember { mutableStateOf(initial?.receiptRef ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val cats = if (type == "MASUK") listOf("Iuran Mingguan", "Donasi", "Lainnya")
    else listOf("Kebersihan", "Lomba", "Konsumsi", "Perlengkapan", "Lainnya")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Catat Transaksi Kas" else "Edit Transaksi Kas") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (errorMsg != null) {
                    Text(errorMsg!!, color = AccentRed, style = MaterialTheme.typography.bodySmall)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = type == "MASUK",
                        onClick = { type = "MASUK"; category = "Iuran Mingguan" },
                        label = { Text("Pemasukan") }
                    )
                    FilterChip(
                        selected = type == "KELUAR",
                        onClick = { type = "KELUAR"; category = "Kebersihan" },
                        label = { Text("Pengeluaran") }
                    )
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    cats.forEach { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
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
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Nominal (Rp) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Keterangan *") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = studentName,
                    onValueChange = { studentName = it },
                    label = { Text("Sumber / Nama Siswa (opsional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = receiptRef,
                    onValueChange = { receiptRef = it },
                    label = { Text("No. Bukti / Kwitansi / Catatan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } },
        confirmButton = {
            Button(
                colors = ButtonDefaults.buttonColors(containerColor = BrandEmerald),
                onClick = {
                    val amt = amountText.toLongOrNull() ?: 0L
                    when {
                        !DateUtilsId.isValidIsoDate(date) -> errorMsg = "Format tanggal harus YYYY-MM-DD."
                        amt <= 0L -> errorMsg = "Nominal harus lebih dari 0."
                        description.isBlank() -> errorMsg = "Keterangan wajib diisi."
                        else -> onSave(
                            CashTransactionEntity(
                                id = initial?.id ?: "",
                                date = date.trim(),
                                type = type,
                                category = category,
                                amount = amt,
                                description = description.trim(),
                                studentName = studentName.trim(),
                                receiptRef = receiptRef.trim()
                            )
                        )
                    }
                }
            ) { Text("Simpan") }
        }
    )
}
