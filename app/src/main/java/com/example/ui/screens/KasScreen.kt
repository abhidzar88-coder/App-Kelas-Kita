package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.KelasKitaUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientAccentCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TouchChip
import com.example.ui.theme.*
import com.example.util.ExportHelpers

@Composable
fun KasScreen(
    state: KelasKitaUiState,
    onBayarRapel: (SiswaEntity, List<String>, String) -> Unit,
    onCatatPengeluaran: (Int, String) -> Unit,
    onDeleteKas: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) } // 0 = Status Siswa, 1 = Riwayat Transaksi
    var rapelTarget by remember { mutableStateOf<KasSiswaStatus?>(null) }
    var showExpenseDialog by remember { mutableStateOf(false) }

    val statuses = state.kasSiswaStatuses.let { list ->
        if (state.isSiswa) list.filter { it.siswa.nisn == state.currentUser?.nisn } else list
    }
    val riwayat = state.kasList.let { list ->
        if (state.isSiswa) list.filter { it.nisn == state.currentUser?.nisn || it.jenis == KasJenis.PENGELUARAN } else list
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Saldo Hero Card
        GradientAccentCard(
            modifier = Modifier.fillMaxWidth(),
            colors = listOf(Cyan500.copy(alpha = 0.24f), Indigo500.copy(alpha = 0.2f)),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Saldo Kas Kelas ${state.namaKelas}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Slate300
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = DateUtils.formatRupiah(state.totalSaldoKas),
                        style = MaterialTheme.typography.headlineMedium,
                        color = Slate100
                    )
                }
                IconButton(
                    onClick = { ExportHelpers.shareKasCsv(context, state.kasSiswaStatuses, state.totalSaldoKas) },
                    modifier = Modifier.testTag("export_kas_csv")
                ) {
                    Icon(Icons.Filled.Download, contentDescription = "Export CSV Kas", tint = Cyan400)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusBadge(text = "Masuk ${DateUtils.formatRupiah(state.totalMasukKas)}", color = Emerald400)
                StatusBadge(text = "Keluar ${DateUtils.formatRupiah(state.totalKeluarKas)}", color = Rose400)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tarif aktif: ${DateUtils.formatRupiah(state.nominalKasHarian)}/hari · Senin–Jumat · ${state.hariLiburList.size} hari libur dikecualikan",
                style = MaterialTheme.typography.labelSmall,
                color = Slate300
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Slate900)
                    .border(1.dp, Slate800, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                TouchChip(
                    label = "Status Siswa",
                    selected = subTab == 0,
                    onClick = { subTab = 0 },
                    modifier = Modifier.weight(1f),
                    height = 36.dp
                )
                TouchChip(
                    label = "Riwayat",
                    selected = subTab == 1,
                    onClick = { subTab = 1 },
                    modifier = Modifier.weight(1f),
                    selectedColor = Indigo400,
                    height = 36.dp
                )
            }
            if (state.canEdit) {
                IconButton(
                    onClick = { showExpenseDialog = true },
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Rose500.copy(alpha = 0.16f))
                        .border(1.dp, Rose500.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                        .testTag("add_expense_button")
                ) {
                    Icon(Icons.Filled.RemoveCircleOutline, contentDescription = "Catat Pengeluaran", tint = Rose400)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (subTab == 0) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(statuses, key = { it.siswa.nisn }) { st ->
                    val isLunas = st.jumlahHariTertunggak == 0
                    GlassCard(
                        borderColor = if (isLunas) Emerald500.copy(alpha = 0.28f) else Slate800,
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isLunas) Emerald500.copy(alpha = 0.16f) else Amber500.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${st.siswa.noAbsen}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isLunas) Emerald400 else Amber400
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = st.siswa.namaLengkap,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Slate100,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Lunas s/d: ${st.tanggalTagihanTerakhirLunas?.let(DateUtils::formatPretty) ?: "Belum ada"} · Setor terakhir: ${st.tanggalSetorTerakhir?.let(DateUtils::formatPretty) ?: "-"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate400,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            StatusBadge(
                                text = if (isLunas) "LUNAS" else "-${st.jumlahHariTertunggak} hr",
                                color = if (isLunas) Emerald400 else Rose400
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Total disetor: ${DateUtils.formatRupiah(st.totalDisetorRp)} (${st.jumlahHariLunas}/${st.jumlahHariEfektif} hr)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate300
                                )
                                if (!isLunas) {
                                    Text(
                                        text = "Tunggakan: ${DateUtils.formatRupiah(st.totalTertunggakRp)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Rose400
                                    )
                                }
                            }
                            if (state.canEdit && !isLunas) {
                                Button(
                                    onClick = { rapelTarget = st },
                                    modifier = Modifier.height(48.dp).testTag("bayar_rapel_${st.siswa.noAbsen}"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Cyan500,
                                        contentColor = Slate950
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp)
                                ) {
                                    Text("Bayar Rapel", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(riwayat, key = { it.idTransaksi }) { tx ->
                    val isSetoran = tx.jenis == KasJenis.SETORAN
                    GlassCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StatusBadge(
                                        text = if (isSetoran) "SETORAN" else "KELUAR",
                                        color = if (isSetoran) Emerald400 else Rose400
                                    )
                                    Text(
                                        text = DateUtils.formatPretty(tx.tanggalBayar),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate400
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = tx.nama,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Slate100
                                )
                                Text(
                                    text = if (isSetoran) "Tagihan ${tx.tanggalTagihan} · ${tx.keterangan}" else tx.keterangan,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate400,
                                    maxLines = 2
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${if (isSetoran) "+" else "-"}${DateUtils.formatRupiah(tx.nominal)}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSetoran) Emerald400 else Rose400
                                )
                                if (state.isWaliKelas) {
                                    IconButton(onClick = { onDeleteKas(tx.idTransaksi) }) {
                                        Icon(
                                            Icons.Filled.DeleteOutline,
                                            contentDescription = "Hapus Transaksi",
                                            tint = Slate500,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Bayar Rapel Dialog
    rapelTarget?.let { target ->
        var daysToPay by remember { mutableIntStateOf(target.tanggalBelumLunas.size) }
        var note by remember { mutableStateOf("Setoran rapel kas VII-9") }
        val maxDays = target.tanggalBelumLunas.size
        val selectedDates = target.tanggalBelumLunas.take(daysToPay)

        AlertDialog(
            onDismissRequest = { rapelTarget = null },
            containerColor = Slate900,
            title = { Text("Bayar Rapel Kas", color = Slate100) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = target.siswa.namaLengkap,
                        style = MaterialTheme.typography.titleMedium,
                        color = Cyan400
                    )
                    Text(
                        text = "Tunggakan aktif: $maxDays hari sekolah (${DateUtils.formatRupiah(target.totalTertunggakRp)}). Hari Sabtu, Minggu & libur otomatis dilewati.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate300
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Jumlah Hari:", style = MaterialTheme.typography.bodyMedium, color = Slate100)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { if (daysToPay > 1) daysToPay-- }) {
                                Icon(Icons.Filled.RemoveCircleOutline, contentDescription = "Kurangi", tint = Cyan400)
                            }
                            Text(
                                text = "$daysToPay hr",
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate100
                            )
                            IconButton(onClick = { if (daysToPay < maxDays) daysToPay++ }) {
                                Icon(Icons.Filled.AddCircleOutline, contentDescription = "Tambah", tint = Cyan400)
                            }
                        }
                    }
                    Text(
                        text = "Total bayar: ${DateUtils.formatRupiah(daysToPay * state.nominalKasHarian)}",
                        style = MaterialTheme.typography.titleLarge,
                        color = Emerald400
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Keterangan") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onBayarRapel(target.siswa, selectedDates, note)
                        rapelTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan500, contentColor = Slate950)
                ) { Text("Simpan Setoran") }
            },
            dismissButton = {
                TextButton(onClick = { rapelTarget = null }) { Text("Batal", color = Slate400) }
            }
        )
    }

    // Expense Dialog
    if (showExpenseDialog) {
        var nominalStr by remember { mutableStateOf("") }
        var ket by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showExpenseDialog = false },
            containerColor = Slate900,
            title = { Text("Catat Pengeluaran Kas", color = Slate100) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = nominalStr,
                        onValueChange = { if (it.all(Char::isDigit)) nominalStr = it },
                        label = { Text("Nominal (Rp)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = ket,
                        onValueChange = { ket = it },
                        label = { Text("Keperluan / Keterangan") },
                        placeholder = { Text("Misal: Beli spidol & penghapus") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = nominalStr.toIntOrNull() ?: 0
                        if (amt > 0 && ket.isNotBlank()) {
                            onCatatPengeluaran(amt, ket)
                            showExpenseDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Rose500, contentColor = Slate100)
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showExpenseDialog = false }) { Text("Batal", color = Slate400) }
            }
        )
    }
}
