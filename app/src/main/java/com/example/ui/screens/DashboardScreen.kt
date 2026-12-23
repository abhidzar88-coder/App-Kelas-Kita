package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.*
import com.example.ui.KelasKitaUiState
import com.example.ui.MainTab
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientAccentCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.util.ExportHelpers

@Composable
fun DashboardScreen(
    state: KelasKitaUiState,
    onNavigateTab: (MainTab) -> Unit,
    onSyncNow: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val today = DateUtils.todayIso()
    val todayName = DateUtils.dayNameId(today)
    val todayRecords = state.absensiList.filter { it.tanggal == today }
    val countH = todayRecords.count { it.status == AttendanceStatus.HADIR }
    val countS = todayRecords.count { it.status == AttendanceStatus.SAKIT }
    val countI = todayRecords.count { it.status == AttendanceStatus.IZIN }
    val countA = todayRecords.count { it.status == AttendanceStatus.ALFA }

    val kasStatuses = state.kasSiswaStatuses
    val menunggakList = kasStatuses.filter { it.jumlahHariTertunggak > 0 }
        .sortedByDescending { it.totalTertunggakRp }
    val todaySchedule = state.jadwalPiketList.find { it.hari.equals(todayName, ignoreCase = true) }
    val topAnnouncement = state.pengumumanList.firstOrNull()

    // Student personal stats if logged in as Siswa
    val myNisn = state.currentUser?.nisn.orEmpty()
    val myKas = kasStatuses.find { it.siswa.nisn == myNisn }
    val myRekap = state.rekapList.find { it.nisn == myNisn && it.bulanTahun == DateUtils.currentMonth() }
    val myDisiplin = state.disiplinRekapSiswa.find { it.siswa.nisn == myNisn }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, Cyan500.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.banner_kelas_bg_1797996481803),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Slate950.copy(alpha = 0.9f),
                                    Slate950.copy(alpha = 0.55f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            text = UserRole.label(state.currentUser?.role ?: UserRole.SISWA).uppercase(),
                            color = if (state.isWaliKelas) Cyan400 else if (state.canEdit) Indigo400 else Emerald400,
                            leadingDot = true
                        )
                        Text(
                            text = DateUtils.formatPretty(today),
                            style = MaterialTheme.typography.labelMedium,
                            color = Slate300
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = state.currentUser?.nama ?: "Kelas ${state.namaKelas}",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Slate100,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Kelas ${state.namaKelas} · ${state.siswaList.size} Siswa · TA ${state.tahunAjaran}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Cyan400
                    )
                    if (state.holidayMap.containsKey(today)) {
                        Spacer(modifier = Modifier.height(8.dp))
                        StatusBadge(
                            text = "LIBUR: ${state.holidayMap[today]}",
                            color = Amber400
                        )
                    } else if (!DateUtils.isSchoolWeekday(today)) {
                        Spacer(modifier = Modifier.height(8.dp))
                        StatusBadge(
                            text = "Akhir Pekan · Bebas Tagihan Kas",
                            color = Sky400
                        )
                    }
                }
            }
        }

        // Personal summary for Siswa role OR Class KPI Grid for Wali Kelas/Pengurus
        if (state.isSiswa && myKas != null) {
            item {
                SectionHeader(title = "Ringkasan Pribadi Saya", subtitle = "Akses baca-saja khusus profil siswa")
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiStatCard(
                        title = "Kehadiran Bulan Ini",
                        value = "${myRekap?.persentaseHadir?.toInt() ?: 100}%",
                        subtitle = "H:${myRekap?.totalHadir ?: 0} S:${myRekap?.totalSakit ?: 0} I:${myRekap?.totalIzin ?: 0} A:${myRekap?.totalAlfa ?: 0}",
                        icon = Icons.Filled.HowToReg,
                        accent = Emerald400,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(MainTab.ABSENSI) }
                    )
                    KpiStatCard(
                        title = "Status Kas",
                        value = if (myKas.jumlahHariTertunggak == 0) "LUNAS" else DateUtils.formatRupiah(myKas.totalTertunggakRp),
                        subtitle = if (myKas.jumlahHariTertunggak == 0) "Tidak ada tunggakan" else "Tunggak ${myKas.jumlahHariTertunggak} hari",
                        icon = Icons.Filled.AccountBalanceWallet,
                        accent = if (myKas.jumlahHariTertunggak == 0) Cyan400 else Amber400,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(MainTab.KAS) }
                    )
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiStatCard(
                        title = "Skor Perilaku",
                        value = "${myDisiplin?.skorAkhir ?: 0}",
                        subtitle = "+${myDisiplin?.totalPlus ?: 0} / -${myDisiplin?.totalMinus ?: 0} poin",
                        icon = Icons.Filled.Star,
                        accent = Indigo400,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(MainTab.DISIPLIN) }
                    )
                    KpiStatCard(
                        title = "Posisi Bangku",
                        value = myKas.siswa.posisiKursi,
                        subtitle = "No. Absen ${myKas.siswa.noAbsen}",
                        icon = Icons.Filled.GridView,
                        accent = Sky400,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(MainTab.KELAS) }
                    )
                }
            }
        } else {
            // Wali Kelas & Pengurus Real-time Bento KPIs
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiStatCard(
                        title = "Total Saldo Kas",
                        value = DateUtils.formatRupiah(state.totalSaldoKas),
                        subtitle = "Tarif ${DateUtils.formatRupiah(state.nominalKasHarian)}/hari (Sen-Jum)",
                        icon = Icons.Filled.AccountBalanceWallet,
                        accent = Cyan400,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(MainTab.KAS) }
                    )
                    KpiStatCard(
                        title = "Siswa Menunggak",
                        value = "${menunggakList.size} Siswa",
                        subtitle = DateUtils.formatRupiah(menunggakList.sumOf { it.totalTertunggakRp }),
                        icon = Icons.Filled.WarningAmber,
                        accent = if (menunggakList.isEmpty()) Emerald400 else Rose400,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateTab(MainTab.KAS) }
                    )
                }
            }

            // Attendance Summary Card
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onNavigateTab(MainTab.ABSENSI) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Kehadiran Hari Ini",
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate100
                            )
                            Text(
                                text = if (todayRecords.isEmpty()) "Belum diabsen — ketuk untuk input" else "${todayRecords.size}/${state.siswaList.size} siswa tercatat",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate400
                            )
                        }
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Buka Absensi",
                            tint = Cyan400,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniAttendancePill("Hadir", countH, Emerald400, Modifier.weight(1f))
                        MiniAttendancePill("Sakit", countS, Amber400, Modifier.weight(1f))
                        MiniAttendancePill("Izin", countI, Sky400, Modifier.weight(1f))
                        MiniAttendancePill("Alfa", countA, Rose400, Modifier.weight(1f))
                    }
                }
            }
        }

        // Announcement Banner
        if (topAnnouncement != null) {
            item {
                val catColor = when (topAnnouncement.kategori) {
                    PengumumanKategori.PENTING -> Rose400
                    PengumumanKategori.TUGAS -> Amber400
                    else -> Cyan400
                }
                GradientAccentCard(
                    modifier = Modifier.fillMaxWidth(),
                    colors = listOf(catColor.copy(alpha = 0.16f), Indigo500.copy(alpha = 0.12f)),
                    borderColor = catColor.copy(alpha = 0.35f),
                    onClick = { onNavigateTab(MainTab.KELAS) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(
                            text = "PENGUMUMAN · ${topAnnouncement.kategori.uppercase()}",
                            color = catColor
                        )
                        Text(
                            text = DateUtils.formatPretty(topAnnouncement.tanggal),
                            style = MaterialTheme.typography.labelSmall,
                            color = Slate400
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = topAnnouncement.judul,
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate100
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = topAnnouncement.isiPengumuman,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate300,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Quick Actions
        item {
            SectionHeader(title = "Aksi Cepat")
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionButton(
                    icon = Icons.Filled.Share,
                    label = "Kirim WA",
                    color = Emerald400,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_wa_button"),
                    onClick = {
                        ExportHelpers.openWhatsAppReport(
                            context = context,
                            tanggalIso = today,
                            namaKelas = state.namaKelas,
                            records = todayRecords,
                            totalSiswa = state.siswaList.size
                        )
                    }
                )
                QuickActionButton(
                    icon = Icons.Filled.CloudSync,
                    label = if (state.pendingSyncCount > 0) "Sync (${state.pendingSyncCount})" else "Sync Cloud",
                    color = Cyan400,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_sync_button"),
                    onClick = if (state.gasUrl.isBlank()) onOpenSettings else onSyncNow
                )
                QuickActionButton(
                    icon = Icons.Filled.GridView,
                    label = "Denah",
                    color = Indigo400,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTab(MainTab.KELAS) }
                )
                QuickActionButton(
                    icon = Icons.Filled.Tune,
                    label = "Atur",
                    color = Sky400,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenSettings
                )
            }
        }

        // Today's Schedule & Piket
        if (todaySchedule != null) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onNavigateTab(MainTab.KELAS) }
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
                            Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = Indigo400, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Jadwal & Piket Hari $todayName",
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate100
                            )
                        }
                        StatusBadge(text = "HARI INI", color = Indigo400)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = todaySchedule.daftarMapel,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate100
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Petugas Piket: ${todaySchedule.petugasPiket}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Cyan400
                    )
                }
            }
        }

        // Top Kas Arrears reminder for Wali Kelas/Pengurus
        if (!state.isSiswa && menunggakList.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Perlu Tindak Lanjut Kas",
                    subtitle = "${menunggakList.size} siswa belum lunas hingga hari ini"
                )
            }
            items(minOf(3, menunggakList.size)) { idx ->
                val item = menunggakList[idx]
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onNavigateTab(MainTab.KAS) },
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Rose500.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${item.siswa.noAbsen}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Rose400
                                )
                            }
                            Column {
                                Text(
                                    text = item.siswa.namaLengkap,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Slate100,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Tertunggak ${item.jumlahHariTertunggak} hari efektif",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate400
                                )
                            }
                        }
                        Text(
                            text = DateUtils.formatRupiah(item.totalTertunggakRp),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Rose400
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiStatCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = modifier,
        borderColor = accent.copy(alpha = 0.28f),
        contentPadding = PaddingValues(14.dp),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = Slate100,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = Slate300,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun MiniAttendancePill(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.12f))
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "$count",
            style = MaterialTheme.typography.titleLarge,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Slate300
        )
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .background(Slate900Glass)
            .border(1.dp, Slate800, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Slate300,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
