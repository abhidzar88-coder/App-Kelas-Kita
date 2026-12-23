package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.DateUtils
import com.example.data.UserRole
import com.example.ui.KelasKitaUiState
import com.example.ui.components.GlassCard
import com.example.ui.components.GradientAccentCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*
import com.example.util.ExportHelpers

@Composable
fun SettingsScreen(
    state: KelasKitaUiState,
    onBack: () -> Unit,
    onSaveGasUrl: (String) -> Unit,
    onTestConnection: (String) -> Unit,
    onPushSync: () -> Unit,
    onPullSync: () -> Unit,
    onSaveNominalKas: (Int) -> Unit,
    onAddHoliday: (String, String) -> Unit,
    onDeleteHoliday: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    var gasUrlInput by remember(state.gasUrl) { mutableStateOf(state.gasUrl) }
    var nominalInput by remember(state.nominalKasHarian) { mutableStateOf(state.nominalKasHarian.toString()) }
    var newHolidayDate by remember { mutableStateOf(DateUtils.todayIso()) }
    var newHolidayNote by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali", tint = Cyan400)
            }
            Column {
                Text("Pengaturan & Cloud Sync", style = MaterialTheme.typography.titleLarge, color = Slate100)
                Text("Koneksi Google Sheets, Kas & Kalender Libur", style = MaterialTheme.typography.bodySmall, color = Slate400)
            }
        }

        // Sync Status Hero Card
        GradientAccentCard(
            colors = listOf(
                if (state.isOnlineConnected) Emerald500.copy(alpha = 0.2f) else Cyan500.copy(alpha = 0.18f),
                Indigo500.copy(alpha = 0.18f)
            ),
            borderColor = if (state.isOnlineConnected) Emerald400.copy(alpha = 0.4f) else Cyan500.copy(alpha = 0.35f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(
                    text = if (state.isOnlineConnected) "ONLINE · TERHUBUNG" else "OFFLINE / LOKAL AKTIF",
                    color = if (state.isOnlineConnected) Emerald400 else Amber400,
                    leadingDot = true
                )
                if (state.pendingSyncCount > 0) {
                    StatusBadge("${state.pendingSyncCount} belum sync", Rose400)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Sinkronisasi terakhir: ${state.lastSyncTime}",
                style = MaterialTheme.typography.bodySmall,
                color = Slate300
            )
            if (state.isSyncing) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = Cyan400, trackColor = Slate800)
            }
        }

        // Google Apps Script API Connection
        GlassCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.CloudSync, contentDescription = null, tint = Cyan400, modifier = Modifier.size(20.dp))
                Text("URL API Google Apps Script", style = MaterialTheme.typography.titleMedium, color = Slate100)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Tempel URL Web App deployment dari Code.gs untuk menghubungkan 10 sheet database Kelas VII-9.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate400
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = gasUrlInput,
                onValueChange = { gasUrlInput = it },
                label = { Text("https://script.google.com/macros/s/.../exec") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("gas_url_input"),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { onSaveGasUrl(gasUrlInput) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Simpan URL", color = Slate100, maxLines = 1) }
                Button(
                    onClick = { onTestConnection(gasUrlInput) },
                    enabled = !state.isSyncing,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("test_gas_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Indigo500, contentColor = Slate100)
                ) { Text("Tes Koneksi", maxLines = 1) }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onPushSync,
                    enabled = !state.isSyncing,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("push_sheets_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan500, contentColor = Slate950)
                ) {
                    Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Kirim ke Sheets", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onPullSync,
                    enabled = !state.isSyncing,
                    modifier = Modifier.weight(1f).height(48.dp).testTag("pull_sheets_button")
                ) {
                    Icon(Icons.Filled.CloudDownload, contentDescription = null, tint = Cyan400, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tarik Data", style = MaterialTheme.typography.labelMedium, color = Cyan400, maxLines = 1)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = {
                    val code = ExportHelpers.readBundledCodeGs(context)
                    ExportHelpers.copyToClipboard(context, "Code.gs KelasKita", code)
                    onShowMessage("Template Code.gs disalin ke clipboard! Tempel di Google Sheets -> Apps Script.")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = Indigo400, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Salin Kode Backend Code.gs", color = Indigo400)
            }
        }

        // Dynamic Kas Nominal Setting (Wali Kelas & Bendahara/Pengurus)
        if (state.canEdit) {
            GlassCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Payments, contentDescription = null, tint = Emerald400, modifier = Modifier.size(20.dp))
                    Text("Nominal Kas Harian (Dinamis)", style = MaterialTheme.typography.titleMedium, color = Slate100)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Mengubah tarif hanya berlaku untuk tagihan baru — nominal transaksi lama tidak berubah.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate400
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = nominalInput,
                        onValueChange = { if (it.all(Char::isDigit)) nominalInput = it },
                        label = { Text("Rp / Hari Sekolah") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val amt = nominalInput.toIntOrNull() ?: 1000
                            onSaveNominalKas(amt)
                        },
                        modifier = Modifier.height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Emerald500, contentColor = Slate950)
                    ) { Text("Simpan", fontWeight = FontWeight.Bold) }
                }
            }
        }

        // Kalender Hari Libur (Wali Kelas full CRUD, others read-only)
        GlassCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.EventBusy, contentDescription = null, tint = Amber400, modifier = Modifier.size(20.dp))
                Text("Kalender Hari Libur (${state.hariLiburList.size})", style = MaterialTheme.typography.titleMedium, color = Slate100)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tanggal yang terdaftar di sini otomatis bebas dari tagihan dan tunggakan kas siswa.",
                style = MaterialTheme.typography.bodySmall,
                color = Slate400
            )
            Spacer(modifier = Modifier.height(10.dp))

            state.hariLiburList.forEach { libur ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(DateUtils.formatPretty(libur.tanggal), style = MaterialTheme.typography.labelLarge, color = Amber400)
                        Text(libur.keteranganLibur, style = MaterialTheme.typography.bodySmall, color = Slate300)
                    }
                    if (state.isWaliKelas) {
                        IconButton(onClick = { onDeleteHoliday(libur.tanggal) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Hapus libur", tint = Rose400, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                HorizontalDivider(color = Slate800)
            }

            if (state.isWaliKelas) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = newHolidayDate,
                    onValueChange = { newHolidayDate = it },
                    label = { Text("Tanggal Libur (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = newHolidayNote,
                        onValueChange = { newHolidayNote = it },
                        label = { Text("Keterangan Libur") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            onAddHoliday(newHolidayDate, newHolidayNote)
                            newHolidayNote = ""
                        },
                        modifier = Modifier.height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Amber500, contentColor = Slate950)
                    ) { Text("Tambah") }
                }
            }
        }

        // Account & Logout Card
        GlassCard(borderColor = Rose500.copy(alpha = 0.25f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(state.currentUser?.nama.orEmpty(), style = MaterialTheme.typography.titleMedium, color = Slate100)
                    Text(
                        "${UserRole.label(state.currentUser?.role ?: UserRole.SISWA)} · ${state.currentUser?.nisn.orEmpty()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate400
                    )
                }
                Button(
                    onClick = onLogout,
                    colors = ButtonDefaults.buttonColors(containerColor = Rose500, contentColor = Slate100),
                    modifier = Modifier.height(48.dp).testTag("logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Keluar")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}
