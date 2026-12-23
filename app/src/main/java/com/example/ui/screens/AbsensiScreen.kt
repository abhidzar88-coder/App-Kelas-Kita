package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
fun AbsensiScreen(
    state: KelasKitaUiState,
    onShiftDate: (Int) -> Unit,
    onShiftMonth: (Int) -> Unit,
    onSetStatus: (SiswaEntity, String, String) -> Unit,
    onSetAllPresent: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var subTab by remember { mutableIntStateOf(0) } // 0 = Harian, 1 = Rekap Bulanan
    val selectedDate = state.selectedAbsensiDate
    val recordsForDate = state.absensiList.filter { it.tanggal == selectedDate }
    val recordMap = recordsForDate.associateBy { it.nisn }
    val holidayNote = state.holidayMap[selectedDate]
    val isWeekend = !DateUtils.isSchoolWeekday(selectedDate)

    val displayedSiswa = if (state.isSiswa) {
        state.siswaList.filter { it.nisn == state.currentUser?.nisn }
    } else {
        state.siswaList
    }

    val rekapForMonth = state.rekapList
        .filter { it.bulanTahun == state.selectedRekapMonth }
        .let { list ->
            if (state.isSiswa) list.filter { it.nisn == state.currentUser?.nisn } else list
        }
        .sortedBy { it.nama }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))
        // Sub-tab switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Slate900)
                .border(1.dp, Slate800, RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TouchChip(
                label = "Absensi Harian",
                selected = subTab == 0,
                onClick = { subTab = 0 },
                modifier = Modifier.weight(1f),
                height = 38.dp
            )
            TouchChip(
                label = "Rekap Bulanan",
                selected = subTab == 1,
                onClick = { subTab = 1 },
                modifier = Modifier.weight(1f),
                selectedColor = Indigo400,
                height = 38.dp
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (subTab == 0) {
            // Date Selector Card
            GlassCard(contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { onShiftDate(-1) }) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Hari sebelumnya",
                            tint = Cyan400
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            text = DateUtils.formatFullPretty(selectedDate),
                            style = MaterialTheme.typography.titleSmall,
                            color = Slate100,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (holidayNote != null) {
                                StatusBadge(text = "LIBUR: $holidayNote", color = Amber400)
                            } else if (isWeekend) {
                                StatusBadge(text = "Akhir Pekan", color = Sky400)
                            } else {
                                Text(
                                    text = "H:${recordsForDate.count { it.status == "Hadir" }}  S:${recordsForDate.count { it.status == "Sakit" }}  I:${recordsForDate.count { it.status == "Izin" }}  A:${recordsForDate.count { it.status == "Alfa" }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Cyan400
                                )
                            }
                        }
                    }
                    IconButton(onClick = { onShiftDate(1) }) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Hari berikutnya",
                            tint = Cyan400
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick Actions (Set Semua Hadir + WA Report)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (state.canEdit) {
                    Button(
                        onClick = onSetAllPresent,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("set_all_hadir_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Cyan500,
                            contentColor = Slate950
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Semua Hadir", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                    }
                }
                OutlinedButton(
                    onClick = {
                        ExportHelpers.openWhatsAppReport(
                            context = context,
                            tanggalIso = selectedDate,
                            namaKelas = state.namaKelas,
                            records = recordsForDate,
                            totalSiswa = state.siswaList.size
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("send_wa_attendance_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = ButtonDefaults.outlinedButtonBorder(true).copy(
                        brush = androidx.compose.ui.graphics.SolidColor(Emerald400.copy(alpha = 0.6f))
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Emerald400),
                    contentPadding = PaddingValues(horizontal = 10.dp)
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Kirim WA", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(displayedSiswa, key = { it.nisn }) { siswa ->
                    val current = recordMap[siswa.nisn]
                    val currentStatus = current?.status
                    GlassCard(contentPadding = PaddingValues(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Indigo500.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${siswa.noAbsen}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Indigo400
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = siswa.namaLengkap,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Slate100,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "NISN: ${siswa.nisn} · Kursi ${siswa.posisiKursi}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Slate400
                                )
                            }
                            if (!state.canEdit) {
                                val badgeColor = statusColor(currentStatus)
                                StatusBadge(
                                    text = currentStatus ?: "Belum Diabsen",
                                    color = badgeColor
                                )
                            }
                        }

                        if (state.canEdit) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AttendanceStatus.ALL.forEach { st ->
                                    val selected = currentStatus == st
                                    val col = statusColor(st)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (selected) col.copy(alpha = 0.24f) else Slate950.copy(alpha = 0.5f))
                                            .border(1.dp, if (selected) col else Slate700, RoundedCornerShape(10.dp))
                                            .clickable { onSetStatus(siswa, st, "") },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = st,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) col else Slate400,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Rekap Bulanan Sub-Tab
            GlassCard(contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { onShiftMonth(-1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Bulan sebelumnya", tint = Indigo400)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = DateUtils.formatMonthPretty(state.selectedRekapMonth),
                            style = MaterialTheme.typography.titleMedium,
                            color = Slate100
                        )
                        Text(
                            text = "Rekap otomatis dari Absensi_Harian",
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate400
                        )
                    }
                    IconButton(onClick = { onShiftMonth(1) }) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Bulan berikutnya", tint = Indigo400)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (rekapForMonth.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.CheckCircle,
                            title = "Belum Ada Rekap Bulan Ini",
                            description = "Simpan absensi harian untuk menghitung otomatis persentase kehadiran."
                        )
                    }
                } else {
                    items(rekapForMonth, key = { it.id }) { rekap ->
                        val pctColor = when {
                            rekap.persentaseHadir >= 90f -> Emerald400
                            rekap.persentaseHadir >= 75f -> Amber400
                            else -> Rose400
                        }
                        GlassCard(contentPadding = PaddingValues(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = rekap.nama,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Slate100,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                StatusBadge(
                                    text = "${rekap.persentaseHadir.toInt()}%",
                                    color = pctColor
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { (rekap.persentaseHadir / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = pctColor,
                                trackColor = Slate800
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Hadir: ${rekap.totalHadir}", style = MaterialTheme.typography.labelSmall, color = Emerald400)
                                Text("Sakit: ${rekap.totalSakit}", style = MaterialTheme.typography.labelSmall, color = Amber400)
                                Text("Izin: ${rekap.totalIzin}", style = MaterialTheme.typography.labelSmall, color = Sky400)
                                Text("Alfa: ${rekap.totalAlfa}", style = MaterialTheme.typography.labelSmall, color = Rose400)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun statusColor(status: String?): Color = when (status) {
    AttendanceStatus.HADIR -> Emerald400
    AttendanceStatus.SAKIT -> Amber400
    AttendanceStatus.IZIN -> Sky400
    AttendanceStatus.ALFA -> Rose400
    else -> Slate400
}
