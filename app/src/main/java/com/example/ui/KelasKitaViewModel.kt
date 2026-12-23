package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class MainTab(val label: String) {
    DASHBOARD("Beranda"),
    ABSENSI("Absensi"),
    KAS("Kas"),
    KELAS("Kelas"),
    DISIPLIN("Disiplin")
}

data class KelasKitaUiState(
    val isReady: Boolean = false,
    val currentUser: UserEntity? = null,
    val loginError: String? = null,
    val activeTab: MainTab = MainTab.DASHBOARD,
    val showSettings: Boolean = false,

    // Raw DB flows
    val siswaList: List<SiswaEntity> = emptyList(),
    val usersList: List<UserEntity> = emptyList(),
    val settings: Map<String, String> = emptyMap(),
    val hariLiburList: List<HariLiburEntity> = emptyList(),
    val absensiList: List<AbsensiEntity> = emptyList(),
    val rekapList: List<RekapAbsensiEntity> = emptyList(),
    val kasList: List<KasTransaksiEntity> = emptyList(),
    val jadwalPiketList: List<JadwalPiketEntity> = emptyList(),
    val pengumumanList: List<PengumumanEntity> = emptyList(),
    val disiplinList: List<DisiplinEntity> = emptyList(),

    // Screen filters
    val selectedAbsensiDate: String = DateUtils.todayIso(),
    val selectedRekapMonth: String = DateUtils.currentMonth(),

    // Sync & feedback
    val pendingSyncCount: Int = 0,
    val isSyncing: Boolean = false,
    val isOnlineConnected: Boolean = false,
    val snackbarMessage: String? = null
) {
    val namaKelas: String get() = settings[SettingKey.NAMA_KELAS] ?: "VII-9"
    val tahunAjaran: String get() = settings[SettingKey.TAHUN_AJARAN] ?: "2026/2027"
    val nominalKasHarian: Int get() = settings[SettingKey.NOMINAL_KAS_HARIAN]?.toIntOrNull() ?: 1000
    val tanggalMulaiKas: String get() = settings[SettingKey.TANGGAL_MULAI_KAS] ?: DateUtils.shiftDays(DateUtils.todayIso(), -14)
    val gasUrl: String get() = settings[SettingKey.GAS_URL].orEmpty()
    val lastSyncTime: String get() = settings[SettingKey.LAST_SYNC] ?: "Belum pernah"

    val canEdit: Boolean
        get() = currentUser?.role == UserRole.WALI_KELAS || currentUser?.role == UserRole.PENGURUS

    val isWaliKelas: Boolean
        get() = currentUser?.role == UserRole.WALI_KELAS

    val isSiswa: Boolean
        get() = currentUser?.role == UserRole.SISWA

    val holidayDates: Set<String>
        get() = hariLiburList.map { it.tanggal }.toSet()

    val holidayMap: Map<String, String>
        get() = hariLiburList.associate { it.tanggal to it.keteranganLibur }

    val totalSaldoKas: Int
        get() {
            val masuk = kasList.filter { it.jenis == KasJenis.SETORAN }.sumOf { it.nominal }
            val keluar = kasList.filter { it.jenis == KasJenis.PENGELUARAN }.sumOf { it.nominal }
            return masuk - keluar
        }

    val totalMasukKas: Int
        get() = kasList.filter { it.jenis == KasJenis.SETORAN }.sumOf { it.nominal }

    val totalKeluarKas: Int
        get() = kasList.filter { it.jenis == KasJenis.PENGELUARAN }.sumOf { it.nominal }

    val kasSiswaStatuses: List<KasSiswaStatus>
        get() {
            val effectiveDays = DateUtils.getEffectiveSchoolDays(
                tanggalMulaiKas,
                DateUtils.todayIso(),
                holidayDates
            )
            val setoranByNisn = kasList
                .filter { it.jenis == KasJenis.SETORAN }
                .groupBy { it.nisn }

            return siswaList.map { s ->
                val txList = setoranByNisn[s.nisn].orEmpty()
                val paidDates = txList.map { it.tanggalTagihan }.toSet()
                val unpaidDates = effectiveDays.filter { it !in paidDates }
                KasSiswaStatus(
                    siswa = s,
                    tanggalSetorTerakhir = txList.maxOfOrNull { it.tanggalBayar },
                    tanggalTagihanTerakhirLunas = txList
                        .map { it.tanggalTagihan }
                        .filter { it != "-" }
                        .maxOrNull(),
                    jumlahHariEfektif = effectiveDays.size,
                    jumlahHariLunas = effectiveDays.size - unpaidDates.size,
                    jumlahHariTertunggak = unpaidDates.size,
                    totalTertunggakRp = unpaidDates.size * nominalKasHarian,
                    totalDisetorRp = txList.sumOf { it.nominal },
                    tanggalBelumLunas = unpaidDates
                )
            }
        }

    val disiplinRekapSiswa: List<DisiplinSiswaRekap>
        get() {
            val grouped = disiplinList.groupBy { it.nisn }
            return siswaList.map { s ->
                val list = grouped[s.nisn].orEmpty()
                val plus = list.filter { it.poin > 0 }.sumOf { it.poin }
                val minus = list.filter { it.poin < 0 }.sumOf { kotlin.math.abs(it.poin) }
                DisiplinSiswaRekap(
                    siswa = s,
                    totalPlus = plus,
                    totalMinus = minus,
                    skorAkhir = plus - minus,
                    jumlahCatatan = list.size
                )
            }.sortedByDescending { it.skorAkhir }
        }
}

class KelasKitaViewModel(application: Application) : AndroidViewModel(application) {
    private val db = KelasKitaDatabase.getInstance(application)
    private val prefs = SessionPrefs(application)
    private val repo = KelasKitaRepository(db.dao(), prefs)

    private val _uiState = MutableStateFlow(KelasKitaUiState())
    val uiState: StateFlow<KelasKitaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repo.ensureSeeded()
            val remembered = repo.restoreRememberedUser()
            _uiState.update {
                it.copy(
                    isReady = true,
                    currentUser = remembered,
                    pendingSyncCount = repo.getPendingSyncCount()
                )
            }
        }

        // Observe all 10 tables reactively
        observeTable(repo.siswaFlow) { list -> copy(siswaList = list) }
        observeTable(repo.usersFlow) { list -> copy(usersList = list) }
        observeTable(repo.pengaturanFlow) { list ->
            copy(settings = list.associate { it.key to it.value })
        }
        observeTable(repo.hariLiburFlow) { list -> copy(hariLiburList = list) }
        observeTable(repo.absensiFlow) { list -> copy(absensiList = list) }
        observeTable(repo.rekapAbsensiFlow) { list -> copy(rekapList = list) }
        observeTable(repo.kasFlow) { list -> copy(kasList = list) }
        observeTable(repo.jadwalPiketFlow) { list ->
            val order = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat")
            copy(jadwalPiketList = list.sortedBy { order.indexOf(it.hari).let { i -> if (i == -1) 99 else i } })
        }
        observeTable(repo.pengumumanFlow) { list -> copy(pengumumanList = list) }
        observeTable(repo.disiplinFlow) { list -> copy(disiplinList = list) }
    }

    private fun <T> observeTable(
        flow: Flow<List<T>>,
        reducer: KelasKitaUiState.(List<T>) -> KelasKitaUiState
    ) {
        viewModelScope.launch {
            flow.collect { list ->
                _uiState.update { it.reducer(list) }
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(activeTab = tab, showSettings = false) }
    }

    fun setSettingsVisible(visible: Boolean) {
        _uiState.update { it.copy(showSettings = visible) }
    }

    // --- Auth ---
    fun login(identity: String, pin: String, remember: Boolean) {
        viewModelScope.launch {
            val user = repo.login(identity, pin, remember)
            if (user != null) {
                _uiState.update {
                    it.copy(
                        currentUser = user,
                        loginError = null,
                        activeTab = MainTab.DASHBOARD,
                        snackbarMessage = "Selamat datang, ${user.nama}!"
                    )
                }
            } else {
                _uiState.update {
                    it.copy(loginError = "NISN/Username atau PIN tidak cocok.")
                }
            }
        }
    }

    fun logout() {
        repo.logout()
        _uiState.update {
            it.copy(currentUser = null, showSettings = false, loginError = null)
        }
    }

    // --- Absensi ---
    fun shiftAbsensiDate(deltaDays: Int) {
        val next = DateUtils.shiftDays(_uiState.value.selectedAbsensiDate, deltaDays)
        _uiState.update { it.copy(selectedAbsensiDate = next, selectedRekapMonth = DateUtils.monthFromDate(next)) }
    }

    fun setAbsensiDate(iso: String) {
        _uiState.update { it.copy(selectedAbsensiDate = iso, selectedRekapMonth = DateUtils.monthFromDate(iso)) }
    }

    fun shiftRekapMonth(deltaMonths: Int) {
        val next = DateUtils.shiftMonths(_uiState.value.selectedRekapMonth, deltaMonths)
        _uiState.update { it.copy(selectedRekapMonth = next) }
    }

    fun setAttendanceStatus(siswa: SiswaEntity, status: String, keterangan: String = "") {
        val state = _uiState.value
        if (!state.canEdit) return
        viewModelScope.launch {
            repo.setAttendance(
                tanggal = state.selectedAbsensiDate,
                siswa = siswa,
                status = status,
                keterangan = keterangan,
                penginput = state.currentUser?.nama ?: "Pengurus"
            )
            _uiState.update { it.copy(pendingSyncCount = repo.getPendingSyncCount()) }
        }
    }

    fun setAllPresent() {
        val state = _uiState.value
        if (!state.canEdit) return
        viewModelScope.launch {
            repo.setAllPresent(
                tanggal = state.selectedAbsensiDate,
                penginput = state.currentUser?.nama ?: "Pengurus"
            )
            _uiState.update {
                it.copy(
                    pendingSyncCount = repo.getPendingSyncCount(),
                    snackbarMessage = "Semua siswa ditandai Hadir!"
                )
            }
        }
    }

    // --- Kas ---
    fun bayarRapel(siswa: SiswaEntity, tanggalList: List<String>, keterangan: String) {
        val state = _uiState.value
        if (!state.canEdit || tanggalList.isEmpty()) return
        viewModelScope.launch {
            repo.bayarRapelKas(
                siswa = siswa,
                tanggalTagihanList = tanggalList,
                nominalPerHari = state.nominalKasHarian,
                keterangan = keterangan,
                penginput = state.currentUser?.nama ?: "Bendahara"
            )
            _uiState.update {
                it.copy(
                    pendingSyncCount = repo.getPendingSyncCount(),
                    snackbarMessage = "Setoran ${tanggalList.size} hari (${DateUtils.formatRupiah(tanggalList.size * state.nominalKasHarian)}) disimpan!"
                )
            }
        }
    }

    fun catatPengeluaran(nominal: Int, keterangan: String) {
        val state = _uiState.value
        if (!state.canEdit || nominal <= 0) return
        viewModelScope.launch {
            repo.catatPengeluaranKas(
                tanggal = DateUtils.todayIso(),
                nominal = nominal,
                keterangan = keterangan.trim(),
                penginput = state.currentUser?.nama ?: "Bendahara"
            )
            _uiState.update {
                it.copy(
                    pendingSyncCount = repo.getPendingSyncCount(),
                    snackbarMessage = "Pengeluaran ${DateUtils.formatRupiah(nominal)} dicatat."
                )
            }
        }
    }

    fun deleteKas(id: String) {
        if (!_uiState.value.isWaliKelas) return
        viewModelScope.launch {
            repo.deleteKas(id)
            _uiState.update {
                it.copy(pendingSyncCount = repo.getPendingSyncCount(), snackbarMessage = "Transaksi kas dihapus.")
            }
        }
    }

    // --- Jadwal & Denah ---
    fun updateJadwalPiket(item: JadwalPiketEntity) {
        if (!_uiState.value.canEdit) return
        viewModelScope.launch {
            repo.updateJadwalPiket(item)
            _uiState.update {
                it.copy(pendingSyncCount = repo.getPendingSyncCount(), snackbarMessage = "Jadwal ${item.hari} diperbarui.")
            }
        }
    }

    fun assignSeat(siswa: SiswaEntity, newSeat: String) {
        if (!_uiState.value.canEdit) return
        viewModelScope.launch {
            repo.updateSiswaSeat(siswa, newSeat)
            _uiState.update {
                it.copy(pendingSyncCount = repo.getPendingSyncCount(), snackbarMessage = "Posisi bangku ${siswa.namaLengkap} dipindah ke $newSeat.")
            }
        }
    }

    // --- Pengumuman ---
    fun savePengumuman(judul: String, isi: String, kategori: String, existingId: String? = null) {
        val state = _uiState.value
        if (!state.canEdit || judul.isBlank() || isi.isBlank()) return
        viewModelScope.launch {
            repo.savePengumuman(judul, isi, kategori, state.currentUser?.nama ?: "Wali Kelas", existingId)
            _uiState.update {
                it.copy(pendingSyncCount = repo.getPendingSyncCount(), snackbarMessage = "Pengumuman dipublikasikan!")
            }
        }
    }

    fun deletePengumuman(id: String) {
        if (!_uiState.value.canEdit) return
        viewModelScope.launch {
            repo.deletePengumuman(id)
            _uiState.update {
                it.copy(pendingSyncCount = repo.getPendingSyncCount(), snackbarMessage = "Pengumuman dihapus.")
            }
        }
    }

    // --- Disiplin ---
    fun saveDisiplin(
        siswa: SiswaEntity,
        tipe: String,
        kategori: String,
        deskripsi: String,
        poin: Int
    ) {
        val state = _uiState.value
        if (!state.canEdit) return
        viewModelScope.launch {
            repo.saveDisiplin(
                siswa = siswa,
                tanggal = DateUtils.todayIso(),
                tipe = tipe,
                kategori = kategori,
                deskripsi = deskripsi,
                poin = poin,
                pelapor = state.currentUser?.nama ?: "Wali Kelas"
            )
            _uiState.update {
                it.copy(pendingSyncCount = repo.getPendingSyncCount(), snackbarMessage = "Catatan disiplin tersimpan!")
            }
        }
    }

    fun deleteDisiplin(id: String) {
        if (!_uiState.value.isWaliKelas) return
        viewModelScope.launch {
            repo.deleteDisiplin(id)
            _uiState.update {
                it.copy(pendingSyncCount = repo.getPendingSyncCount(), snackbarMessage = "Catatan disiplin dihapus.")
            }
        }
    }

    // --- Settings & Holidays ---
    fun saveNominalKas(nominal: Int) {
        if (!_uiState.value.canEdit || nominal < 500) return
        viewModelScope.launch {
            repo.saveSetting(SettingKey.NOMINAL_KAS_HARIAN, nominal.toString())
            _uiState.update {
                it.copy(
                    pendingSyncCount = repo.getPendingSyncCount(),
                    snackbarMessage = "Nominal kas harian diubah ke ${DateUtils.formatRupiah(nominal)} (transaksi lama tetap utuh)."
                )
            }
        }
    }

    fun saveTanggalMulaiKas(tanggalIso: String) {
        if (!_uiState.value.isWaliKelas) return
        viewModelScope.launch {
            repo.saveSetting(SettingKey.TANGGAL_MULAI_KAS, tanggalIso)
            _uiState.update {
                it.copy(pendingSyncCount = repo.getPendingSyncCount(), snackbarMessage = "Tanggal mulai tagihan kas diperbarui.")
            }
        }
    }

    fun addHoliday(tanggalIso: String, keterangan: String) {
        if (!_uiState.value.isWaliKelas) return
        if (DateUtils.parseIso(tanggalIso) == null || keterangan.isBlank()) {
            showMessage("Gunakan format tanggal YYYY-MM-DD dan isi keterangan libur.")
            return
        }
        viewModelScope.launch {
            repo.addHoliday(tanggalIso, keterangan)
            _uiState.update {
                it.copy(
                    pendingSyncCount = repo.getPendingSyncCount(),
                    snackbarMessage = "Hari libur ditambahkan — otomatis bebas tagihan kas!"
                )
            }
        }
    }

    fun deleteHoliday(tanggalIso: String) {
        if (!_uiState.value.isWaliKelas) return
        viewModelScope.launch {
            repo.deleteHoliday(tanggalIso)
            _uiState.update {
                it.copy(pendingSyncCount = repo.getPendingSyncCount(), snackbarMessage = "Hari libur dihapus.")
            }
        }
    }

    // --- Google Sheets Sync ---
    fun saveGasUrl(url: String) {
        viewModelScope.launch {
            repo.saveSetting(SettingKey.GAS_URL, url)
            _uiState.update { it.copy(snackbarMessage = "URL API Google Apps Script disimpan.") }
        }
    }

    fun testGasConnection(url: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            val result = repo.testConnection(url)
            when (result) {
                is SyncResult.Success -> {
                    repo.saveSetting(SettingKey.GAS_URL, url)
                    _uiState.update {
                        it.copy(isSyncing = false, isOnlineConnected = true, snackbarMessage = result.message)
                    }
                }
                is SyncResult.Error -> {
                    _uiState.update {
                        it.copy(isSyncing = false, isOnlineConnected = false, snackbarMessage = result.message)
                    }
                }
            }
        }
    }

    fun pushToGoogleSheets() {
        val url = _uiState.value.gasUrl
        if (url.isBlank()) {
            showMessage("Mode Lokal Aktif: Atur URL Google Apps Script di Pengaturan untuk sinkronisasi cloud.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            val result = repo.pushToSheets(url)
            when (result) {
                is SyncResult.Success -> _uiState.update {
                    it.copy(
                        isSyncing = false,
                        isOnlineConnected = true,
                        pendingSyncCount = 0,
                        snackbarMessage = result.message
                    )
                }
                is SyncResult.Error -> _uiState.update {
                    it.copy(
                        isSyncing = false,
                        isOnlineConnected = false,
                        snackbarMessage = result.message
                    )
                }
            }
        }
    }

    fun pullFromGoogleSheets() {
        val url = _uiState.value.gasUrl
        if (url.isBlank()) {
            showMessage("Atur URL Google Apps Script terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true) }
            val result = repo.pullFromSheets(url)
            when (result) {
                is SyncResult.Success -> _uiState.update {
                    it.copy(
                        isSyncing = false,
                        isOnlineConnected = true,
                        pendingSyncCount = 0,
                        snackbarMessage = result.message
                    )
                }
                is SyncResult.Error -> _uiState.update {
                    it.copy(
                        isSyncing = false,
                        isOnlineConnected = false,
                        snackbarMessage = result.message
                    )
                }
            }
        }
    }
}
