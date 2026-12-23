package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.KelasKitaUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.components.TouchChip
import com.example.ui.theme.*

@Composable
fun KelasScreen(
    state: KelasKitaUiState,
    onUpdateJadwal: (JadwalPiketEntity) -> Unit,
    onAssignSeat: (SiswaEntity, String) -> Unit,
    onSavePengumuman: (String, String, String, String?) -> Unit,
    onDeletePengumuman: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var subTab by remember { mutableIntStateOf(0) } // 0 = Jadwal/Piket, 1 = Denah, 2 = Pengumuman
    var editingJadwal by remember { mutableStateOf<JadwalPiketEntity?>(null) }
    var selectedSiswaSeat by remember { mutableStateOf<SiswaEntity?>(null) }
    var showAnnouncementDialog by remember { mutableStateOf(false) }
    var infoFilter by remember { mutableStateOf("Semua") }

    val todayName = DateUtils.dayNameId(DateUtils.todayIso())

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
            TouchChip("Jadwal", subTab == 0, { subTab = 0 }, Modifier.weight(1f), height = 36.dp)
            TouchChip("Denah", subTab == 1, { subTab = 1 }, Modifier.weight(1f), selectedColor = Indigo400, height = 36.dp)
            TouchChip("Info", subTab == 2, { subTab = 2 }, Modifier.weight(1f), selectedColor = Emerald400, height = 36.dp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (subTab) {
            0 -> {
                // Jadwal Pelajaran & Piket Harian
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.jadwalPiketList, key = { it.hari }) { jadwal ->
                        val isToday = jadwal.hari.equals(todayName, ignoreCase = true)
                        GlassCard(
                            borderColor = if (isToday) Cyan500 else Slate800,
                            backgroundColor = if (isToday) Cyan950.copy(alpha = 0.45f) else Slate900Glass,
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = jadwal.hari,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = if (isToday) Cyan400 else Slate100
                                    )
                                    if (isToday) {
                                        StatusBadge("HARI INI", Cyan400, leadingDot = true)
                                    }
                                }
                                if (state.canEdit) {
                                    IconButton(onClick = { editingJadwal = jadwal }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Edit jadwal ${jadwal.hari}", tint = Slate400, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Pelajaran",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate400
                            )
                            Text(
                                text = jadwal.daftarMapel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Slate100
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Petugas Piket",
                                style = MaterialTheme.typography.labelSmall,
                                color = Slate400
                            )
                            Text(
                                text = jadwal.petugasPiket,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Indigo400
                            )
                        }
                    }
                }
            }

            1 -> {
                // Denah Tempat Duduk Interaktif 4x4
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        GlassCard(
                            borderColor = Cyan500.copy(alpha = 0.4f),
                            backgroundColor = Cyan950.copy(alpha = 0.3f),
                            contentPadding = PaddingValues(12.dp)
                        ) {
                            Text(
                                text = "PAPAN TULIS & MEJA GURU",
                                style = MaterialTheme.typography.labelMedium,
                                color = Cyan400,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                    item {
                        Text(
                            text = if (state.canEdit) "Ketuk bangku untuk melihat detail atau memindah posisi duduk siswa." else "Ketuk bangku untuk melihat detail siswa.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate400
                        )
                    }
                    items(listOf(1, 2, 3, 4)) { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            (1..4).forEach { col ->
                                val seatId = "$row-$col"
                                val occupant = state.siswaList.find { it.posisiKursi == seatId }
                                val isMe = occupant?.nisn == state.currentUser?.nisn
                                val accent = when {
                                    isMe -> Emerald400
                                    occupant?.jenisKelamin == "P" -> Indigo400
                                    else -> Cyan400
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(82.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (occupant != null) accent.copy(alpha = 0.14f) else Slate900)
                                        .border(
                                            width = if (isMe) 2.dp else 1.dp,
                                            color = if (occupant != null) accent.copy(alpha = 0.45f) else Slate800,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .clickable(enabled = occupant != null) {
                                            occupant?.let { selectedSiswaSeat = it }
                                        }
                                        .padding(6.dp),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = seatId,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = occupant?.namaLengkap?.split(" ")?.firstOrNull() ?: "Kosong",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Slate100,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                    if (occupant != null) {
                                        Text(
                                            text = "No. ${occupant.noAbsen}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Slate400
                                        )
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatusBadge("Laki-laki", Cyan400, leadingDot = true)
                            StatusBadge("Perempuan", Indigo400, leadingDot = true)
                            if (state.isSiswa) StatusBadge("Bangku Saya", Emerald400, leadingDot = true)
                        }
                    }
                }
            }

            2 -> {
                // Pengumuman Wali Kelas
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Semua", PengumumanKategori.PENTING, PengumumanKategori.TUGAS, PengumumanKategori.KEGIATAN).forEach { cat ->
                            TouchChip(
                                label = cat,
                                selected = infoFilter == cat,
                                onClick = { infoFilter = cat },
                                height = 32.dp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                if (state.canEdit) {
                    Button(
                        onClick = { showAnnouncementDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_announcement_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald500, contentColor = Slate950)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Buat Pengumuman Baru", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }

                val filtered = state.pengumumanList.filter { infoFilter == "Semua" || it.kategori == infoFilter }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.idInfo }) { info ->
                        val col = when (info.kategori) {
                            PengumumanKategori.PENTING -> Rose400
                            PengumumanKategori.TUGAS -> Amber400
                            else -> Cyan400
                        }
                        GlassCard(borderColor = col.copy(alpha = 0.35f), contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(info.kategori.uppercase(), col)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = DateUtils.formatPretty(info.tanggal),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Slate400
                                    )
                                    if (state.canEdit) {
                                        IconButton(onClick = { onDeletePengumuman(info.idInfo) }) {
                                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus", tint = Slate500, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(info.judul, style = MaterialTheme.typography.titleMedium, color = Slate100)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(info.isiPengumuman, style = MaterialTheme.typography.bodySmall, color = Slate300)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Oleh: ${info.penulis}", style = MaterialTheme.typography.labelSmall, color = col)
                        }
                    }
                }
            }
        }
    }

    // Edit Jadwal Dialog
    editingJadwal?.let { item ->
        var mapel by remember { mutableStateOf(item.daftarMapel) }
        var piket by remember { mutableStateOf(item.petugasPiket) }
        AlertDialog(
            onDismissRequest = { editingJadwal = null },
            containerColor = Slate900,
            title = { Text("Edit Jadwal ${item.hari}", color = Slate100) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = mapel, onValueChange = { mapel = it }, label = { Text("Daftar Mata Pelajaran") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = piket, onValueChange = { piket = it }, label = { Text("Petugas Piket") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateJadwal(item.copy(daftarMapel = mapel.trim(), petugasPiket = piket.trim()))
                        editingJadwal = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan500, contentColor = Slate950)
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { editingJadwal = null }) { Text("Batal", color = Slate400) }
            }
        )
    }

    // Seat Detail & Relocate Dialog
    selectedSiswaSeat?.let { siswa ->
        val kas = state.kasSiswaStatuses.find { it.siswa.nisn == siswa.nisn }
        val poin = state.disiplinRekapSiswa.find { it.siswa.nisn == siswa.nisn }
        var selectedSeat by remember { mutableStateOf(siswa.posisiKursi) }
        val allSeats = (1..4).flatMap { r -> (1..4).map { c -> "$r-$c" } }

        AlertDialog(
            onDismissRequest = { selectedSiswaSeat = null },
            containerColor = Slate900,
            title = { Text(siswa.namaLengkap, color = Slate100) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("NISN: ${siswa.nisn} · No. Absen ${siswa.noAbsen} (${siswa.jenisKelamin})", style = MaterialTheme.typography.bodySmall, color = Slate300)
                    Text("Posisi saat ini: Bangku ${siswa.posisiKursi}", style = MaterialTheme.typography.bodySmall, color = Cyan400)
                    if (kas != null) {
                        Text(
                            "Status Kas: ${if (kas.jumlahHariTertunggak == 0) "LUNAS" else "Tunggak ${kas.jumlahHariTertunggak} hr (${DateUtils.formatRupiah(kas.totalTertunggakRp)})"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (kas.jumlahHariTertunggak == 0) Emerald400 else Rose400
                        )
                    }
                    if (poin != null) {
                        Text("Skor Disiplin: ${poin.skorAkhir} (+${poin.totalPlus} / -${poin.totalMinus})", style = MaterialTheme.typography.bodySmall, color = Indigo400)
                    }
                    if (state.canEdit) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Pindah / Tukar Bangku:", style = MaterialTheme.typography.labelMedium, color = Slate100)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            allSeats.chunked(4).forEach { rowSeats ->
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    rowSeats.forEach { s ->
                                        TouchChip(
                                            label = s,
                                            selected = selectedSeat == s,
                                            onClick = { selectedSeat = s },
                                            modifier = Modifier.weight(1f),
                                            height = 30.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (state.canEdit) {
                    Button(
                        onClick = {
                            if (selectedSeat != siswa.posisiKursi) {
                                onAssignSeat(siswa, selectedSeat)
                            }
                            selectedSiswaSeat = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Indigo500, contentColor = Slate100)
                    ) { Text("Simpan Posisi") }
                } else {
                    TextButton(onClick = { selectedSiswaSeat = null }) { Text("Tutup", color = Cyan400) }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedSiswaSeat = null }) { Text("Tutup", color = Slate400) }
            }
        )
    }

    // Add Announcement Dialog
    if (showAnnouncementDialog) {
        var judul by remember { mutableStateOf("") }
        var isi by remember { mutableStateOf("") }
        var kategori by remember { mutableStateOf(PengumumanKategori.PENTING) }
        AlertDialog(
            onDismissRequest = { showAnnouncementDialog = false },
            containerColor = Slate900,
            title = { Text("Pengumuman Baru", color = Slate100) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PengumumanKategori.ALL.forEach { k ->
                            TouchChip(k, kategori == k, { kategori = k }, Modifier.weight(1f), height = 34.dp)
                        }
                    }
                    OutlinedTextField(value = judul, onValueChange = { judul = it }, label = { Text("Judul Pengumuman") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = isi, onValueChange = { isi = it }, label = { Text("Isi Pengumuman") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (judul.isNotBlank() && isi.isNotBlank()) {
                            onSavePengumuman(judul, isi, kategori, null)
                            showAnnouncementDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald500, contentColor = Slate950)
                ) { Text("Publikasikan") }
            },
            dismissButton = {
                TextButton(onClick = { showAnnouncementDialog = false }) { Text("Batal", color = Slate400) }
            }
        )
    }
}
