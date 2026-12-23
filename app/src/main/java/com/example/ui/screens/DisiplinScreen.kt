package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.KelasKitaUiState
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TouchChip
import com.example.ui.theme.*
import com.example.util.ExportHelpers

@Composable
fun DisiplinScreen(
    state: KelasKitaUiState,
    onSaveDisiplin: (SiswaEntity, String, String, String, Int) -> Unit,
    onDeleteDisiplin: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) } // 0 = Catatan, 1 = Rekap Siswa
    var showAddDialog by remember { mutableStateOf(false) }

    val displayedRecords = if (state.isSiswa) {
        state.disiplinList.filter { it.nisn == state.currentUser?.nisn }
    } else {
        state.disiplinList
    }
    val displayedRekap = if (state.isSiswa) {
        state.disiplinRekapSiswa.filter { it.siswa.nisn == state.currentUser?.nisn }
    } else {
        state.disiplinRekapSiswa
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Slate900)
                .border(1.dp, Slate800, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TouchChip("Riwayat Poin", subTab == 0, { subTab = 0 }, Modifier.weight(1f), height = 36.dp)
            TouchChip("Rekap Siswa", subTab == 1, { subTab = 1 }, Modifier.weight(1f), selectedColor = Indigo400, height = 36.dp)
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Export & Print Bar + Add Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (state.canEdit) {
                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("add_disiplin_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan500, contentColor = Slate950),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Catat Poin", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            OutlinedButton(
                onClick = {
                    ExportHelpers.shareDisiplinCsv(context, state.disiplinRekapSiswa, state.disiplinList)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("download_disiplin_csv"),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Icon(Icons.Filled.Download, contentDescription = "Unduh CSV", tint = Emerald400, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("CSV", style = MaterialTheme.typography.labelLarge, color = Emerald400)
            }
            OutlinedButton(
                onClick = {
                    val html = ExportHelpers.buildDisiplinPrintHtml(state.namaKelas, state.disiplinRekapSiswa, state.disiplinList)
                    ExportHelpers.printHtmlReport(context, "Laporan Disiplin VII-9", html)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("print_disiplin_button"),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 8.dp)
            ) {
                Icon(Icons.Filled.Print, contentDescription = "Cetak Laporan", tint = Indigo400, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Cetak", style = MaterialTheme.typography.labelLarge, color = Indigo400)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (subTab == 0) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (displayedRecords.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Star,
                            title = "Belum Ada Catatan Poin",
                            description = "Catatan pelanggaran maupun apresiasi perilaku baik siswa akan tampil di sini."
                        )
                    }
                } else {
                    items(displayedRecords, key = { it.idCatatan }) { d ->
                        val isGood = d.tipe == DisiplinTipe.PERILAKU_BAIK
                        val col = if (isGood) Emerald400 else Rose400
                        GlassCard(borderColor = col.copy(alpha = 0.3f), contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    StatusBadge(
                                        text = if (isGood) "+${d.poin} POIN" else "${d.poin} POIN",
                                        color = col
                                    )
                                    Text(
                                        text = DateUtils.formatPretty(d.tanggal),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate400
                                    )
                                }
                                if (state.isWaliKelas) {
                                    IconButton(onClick = { onDeleteDisiplin(d.idCatatan) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus Catatan", tint = Slate500, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(d.nama, style = MaterialTheme.typography.titleSmall, color = Slate100)
                            Text(d.kategori, style = MaterialTheme.typography.labelMedium, color = col)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(d.deskripsiOtomatis, style = MaterialTheme.typography.bodySmall, color = Slate300)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Pelapor: ${d.pelapor}", style = MaterialTheme.typography.labelSmall, color = Slate500)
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
                items(displayedRekap, key = { it.siswa.nisn }) { r ->
                    val scoreColor = when {
                        r.skorAkhir > 0 -> Emerald400
                        r.skorAkhir < 0 -> Rose400
                        else -> Slate400
                    }
                    GlassCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${r.siswa.noAbsen}. ${r.siswa.namaLengkap}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Slate100,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Plus: +${r.totalPlus} · Minus: -${r.totalMinus} (${r.jumlahCatatan} catatan)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate400
                                )
                            }
                            StatusBadge(
                                text = "Skor ${if (r.skorAkhir > 0) "+${r.skorAkhir}" else "${r.skorAkhir}"}",
                                color = scoreColor
                            )
                        }
                    }
                }
            }
        }
    }

    // Add Disiplin Dialog with Auto-Description Generator
    if (showAddDialog && state.siswaList.isNotEmpty()) {
        var tipe by remember { mutableStateOf(DisiplinTipe.PERILAKU_BAIK) }
        var selectedSiswa by remember { mutableStateOf(state.siswaList.first()) }
        var siswaExpanded by remember { mutableStateOf(false) }

        val categoriesForType = remember(tipe) {
            SeedData.masterKategoriDisiplin.filter { it.tipe == tipe }
        }
        var selectedKat by remember(tipe) { mutableStateOf(categoriesForType.first()) }
        var poinVal by remember(selectedKat) { mutableIntStateOf(kotlin.math.abs(selectedKat.defaultPoin)) }
        var deskripsi by remember(selectedSiswa, tipe, selectedKat, poinVal) {
            mutableStateOf(
                SeedData.buildAutoDescription(
                    nama = selectedSiswa.namaLengkap,
                    tanggalIso = DateUtils.todayIso(),
                    tipe = tipe,
                    kategori = selectedKat.nama,
                    poin = poinVal
                )
            )
        }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = Slate900,
            title = { Text("Catat Disiplin / Apresiasi", color = Slate100) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TouchChip(
                            label = "Perilaku Baik (+)",
                            selected = tipe == DisiplinTipe.PERILAKU_BAIK,
                            onClick = { tipe = DisiplinTipe.PERILAKU_BAIK },
                            selectedColor = Emerald400,
                            modifier = Modifier.weight(1f),
                            height = 38.dp
                        )
                        TouchChip(
                            label = "Pelanggaran (-)",
                            selected = tipe == DisiplinTipe.PELANGGARAN,
                            onClick = { tipe = DisiplinTipe.PELANGGARAN },
                            selectedColor = Rose400,
                            modifier = Modifier.weight(1f),
                            height = 38.dp
                        )
                    }

                    // Siswa dropdown selector
                    Box {
                        OutlinedTextField(
                            value = "${selectedSiswa.noAbsen}. ${selectedSiswa.namaLengkap}",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Pilih Siswa") },
                            trailingIcon = {
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { siswaExpanded = true },
                            enabled = false,
                            colors = OutlinedTextFieldDefaults.colors(
                                disabledTextColor = Slate100,
                                disabledBorderColor = Slate700,
                                disabledLabelColor = Cyan400
                            )
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clickable { siswaExpanded = true }
                        )
                        DropdownMenu(
                            expanded = siswaExpanded,
                            onDismissRequest = { siswaExpanded = false },
                            modifier = Modifier.background(Slate900)
                        ) {
                            state.siswaList.forEach { s ->
                                DropdownMenuItem(
                                    text = { Text("${s.noAbsen}. ${s.namaLengkap}", color = Slate100) },
                                    onClick = {
                                        selectedSiswa = s
                                        siswaExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    Text("Kategori Master:", style = MaterialTheme.typography.labelMedium, color = Slate300)
                    categoriesForType.forEach { kat ->
                        TouchChip(
                            label = "${kat.nama} (${if (kat.defaultPoin > 0) "+${kat.defaultPoin}" else "${kat.defaultPoin}"})",
                            selected = selectedKat == kat,
                            onClick = { selectedKat = kat },
                            selectedColor = if (tipe == DisiplinTipe.PERILAKU_BAIK) Emerald400 else Rose400,
                            modifier = Modifier.fillMaxWidth(),
                            height = 34.dp
                        )
                    }

                    OutlinedTextField(
                        value = deskripsi,
                        onValueChange = { deskripsi = it },
                        label = { Text("Deskripsi Otomatis (dapat diedit)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveDisiplin(selectedSiswa, tipe, selectedKat.nama, deskripsi, poinVal)
                        showAddDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (tipe == DisiplinTipe.PERILAKU_BAIK) Emerald500 else Rose500,
                        contentColor = Slate950
                    )
                ) { Text("Simpan Catatan") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Batal", color = Slate400) }
            }
        )
    }
}
