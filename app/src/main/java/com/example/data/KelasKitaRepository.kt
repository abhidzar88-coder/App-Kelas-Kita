package com.example.data

import kotlinx.coroutines.flow.Flow
import java.util.UUID

class KelasKitaRepository(
    private val dao: KelasKitaDao,
    private val prefs: SessionPrefs,
    private val syncClient: GoogleSheetsSyncClient = GoogleSheetsSyncClient()
) {
    val usersFlow: Flow<List<UserEntity>> = dao.observeUsers()
    val siswaFlow: Flow<List<SiswaEntity>> = dao.observeSiswa()
    val pengaturanFlow: Flow<List<PengaturanEntity>> = dao.observePengaturan()
    val hariLiburFlow: Flow<List<HariLiburEntity>> = dao.observeHariLibur()
    val absensiFlow: Flow<List<AbsensiEntity>> = dao.observeAbsensi()
    val rekapAbsensiFlow: Flow<List<RekapAbsensiEntity>> = dao.observeRekapAbsensi()
    val kasFlow: Flow<List<KasTransaksiEntity>> = dao.observeKas()
    val jadwalPiketFlow: Flow<List<JadwalPiketEntity>> = dao.observeJadwalPiket()
    val pengumumanFlow: Flow<List<PengumumanEntity>> = dao.observePengumuman()
    val disiplinFlow: Flow<List<DisiplinEntity>> = dao.observeDisiplin()

    suspend fun ensureSeeded() {
        if (dao.getAllSiswa().isEmpty()) {
            val holidays = SeedData.defaultHolidays()
            dao.upsertUsers(SeedData.usersList)
            dao.upsertSiswa(SeedData.siswaList)
            dao.upsertPengaturanList(SeedData.defaultSettings())
            dao.upsertHariLiburList(holidays)
            dao.upsertJadwalPiketList(SeedData.jadwalPiketList)
            dao.upsertPengumumanList(SeedData.defaultPengumuman())
            dao.upsertAbsensiList(SeedData.defaultAbsensi())
            dao.upsertKasList(SeedData.defaultKas(holidays.map { it.tanggal }.toSet()))
            dao.upsertDisiplinList(SeedData.defaultDisiplin())
            recomputeRekapForMonth(DateUtils.currentMonth())
            // Also recompute any other month present in seed attendance
            dao.getAllAbsensi().map { it.bulanTahun }.distinct().forEach { month ->
                recomputeRekapForMonth(month)
            }
        }
    }

    suspend fun login(identity: String, pin: String, remember: Boolean): UserEntity? {
        val user = dao.login(identity.trim(), pin.trim())
        if (user != null) {
            prefs.saveSession(user.userId, remember)
        }
        return user
    }

    suspend fun restoreRememberedUser(): UserEntity? {
        val id = prefs.getRememberedUserId() ?: return null
        return dao.getAllUsers().find { it.userId == id }
    }

    fun logout() = prefs.clearSession()

    fun getPendingSyncCount(): Int = prefs.getPendingSyncCount()

    // --- Absensi ---
    suspend fun setAttendance(
        tanggal: String,
        siswa: SiswaEntity,
        status: String,
        keterangan: String,
        penginput: String
    ) {
        val bulan = DateUtils.monthFromDate(tanggal)
        dao.upsertAbsensi(
            AbsensiEntity(
                idAbsen = "$tanggal|${siswa.nisn}",
                tanggal = tanggal,
                bulanTahun = bulan,
                nisn = siswa.nisn,
                nama = siswa.namaLengkap,
                status = status,
                keterangan = keterangan,
                penginput = penginput
            )
        )
        recomputeRekapForMonth(bulan)
        prefs.incrementPendingSync()
    }

    suspend fun setAllPresent(tanggal: String, penginput: String) {
        val siswaList = dao.getAllSiswa()
        val bulan = DateUtils.monthFromDate(tanggal)
        val batch = siswaList.map { s ->
            AbsensiEntity(
                idAbsen = "$tanggal|${s.nisn}",
                tanggal = tanggal,
                bulanTahun = bulan,
                nisn = s.nisn,
                nama = s.namaLengkap,
                status = AttendanceStatus.HADIR,
                keterangan = "",
                penginput = penginput
            )
        }
        dao.upsertAbsensiList(batch)
        recomputeRekapForMonth(bulan)
        prefs.incrementPendingSync()
    }

    suspend fun recomputeRekapForMonth(bulanTahun: String) {
        val siswaList = dao.getAllSiswa()
        val records = dao.getAbsensiByMonth(bulanTahun)
        val grouped = records.groupBy { it.nisn }
        val rekaps = siswaList.map { s ->
            val list = grouped[s.nisn].orEmpty()
            val h = list.count { it.status == AttendanceStatus.HADIR }
            val sk = list.count { it.status == AttendanceStatus.SAKIT }
            val iz = list.count { it.status == AttendanceStatus.IZIN }
            val al = list.count { it.status == AttendanceStatus.ALFA }
            val total = h + sk + iz + al
            val pct = if (total > 0) (h.toFloat() / total.toFloat()) * 100f else 0f
            RekapAbsensiEntity(
                id = "$bulanTahun|${s.nisn}",
                bulanTahun = bulanTahun,
                nisn = s.nisn,
                nama = s.namaLengkap,
                totalHadir = h,
                totalSakit = sk,
                totalIzin = iz,
                totalAlfa = al,
                persentaseHadir = pct
            )
        }
        dao.clearRekapForMonth(bulanTahun)
        dao.upsertRekapList(rekaps)
    }

    // --- Kas ---
    suspend fun bayarRapelKas(
        siswa: SiswaEntity,
        tanggalTagihanList: List<String>,
        nominalPerHari: Int,
        keterangan: String,
        penginput: String
    ) {
        val today = DateUtils.todayIso()
        val items = tanggalTagihanList.map { tglTagihan ->
            KasTransaksiEntity(
                idTransaksi = "KAS-${UUID.randomUUID().toString().take(8).uppercase()}",
                tanggalBayar = today,
                tanggalTagihan = tglTagihan,
                nisn = siswa.nisn,
                nama = siswa.namaLengkap,
                jenis = KasJenis.SETORAN,
                nominal = nominalPerHari,
                keterangan = keterangan.ifBlank { "Setoran kas (${DateUtils.formatPretty(tglTagihan)})" },
                penginput = penginput
            )
        }
        dao.upsertKasList(items)
        prefs.incrementPendingSync()
    }

    suspend fun catatPengeluaranKas(
        tanggal: String,
        nominal: Int,
        keterangan: String,
        penginput: String
    ) {
        dao.upsertKas(
            KasTransaksiEntity(
                idTransaksi = "OUT-${UUID.randomUUID().toString().take(8).uppercase()}",
                tanggalBayar = tanggal,
                tanggalTagihan = "-",
                nisn = "-",
                nama = "Pengeluaran Kelas",
                jenis = KasJenis.PENGELUARAN,
                nominal = nominal,
                keterangan = keterangan,
                penginput = penginput
            )
        )
        prefs.incrementPendingSync()
    }

    suspend fun deleteKas(id: String) {
        dao.deleteKas(id)
        prefs.incrementPendingSync()
    }

    // --- Jadwal & Denah ---
    suspend fun updateJadwalPiket(item: JadwalPiketEntity) {
        dao.upsertJadwalPiket(item)
        prefs.incrementPendingSync()
    }

    suspend fun swapSeats(first: SiswaEntity, second: SiswaEntity) {
        dao.upsertSingleSiswa(first.copy(posisiKursi = second.posisiKursi))
        dao.upsertSingleSiswa(second.copy(posisiKursi = first.posisiKursi))
        prefs.incrementPendingSync()
    }

    suspend fun updateSiswaSeat(siswa: SiswaEntity, newSeat: String) {
        val all = dao.getAllSiswa()
        val occupant = all.find { it.posisiKursi == newSeat && it.nisn != siswa.nisn }
        if (occupant != null) {
            swapSeats(siswa, occupant)
        } else {
            dao.upsertSingleSiswa(siswa.copy(posisiKursi = newSeat))
            prefs.incrementPendingSync()
        }
    }

    // --- Pengumuman ---
    suspend fun savePengumuman(
        judul: String,
        isi: String,
        kategori: String,
        penulis: String,
        existingId: String? = null
    ) {
        val id = existingId ?: "INF-${UUID.randomUUID().toString().take(6).uppercase()}"
        dao.upsertPengumuman(
            PengumumanEntity(
                idInfo = id,
                tanggal = DateUtils.todayIso(),
                judul = judul.trim(),
                isiPengumuman = isi.trim(),
                kategori = kategori,
                penulis = penulis
            )
        )
        prefs.incrementPendingSync()
    }

    suspend fun deletePengumuman(id: String) {
        dao.deletePengumuman(id)
        prefs.incrementPendingSync()
    }

    // --- Disiplin ---
    suspend fun saveDisiplin(
        siswa: SiswaEntity,
        tanggal: String,
        tipe: String,
        kategori: String,
        deskripsi: String,
        poin: Int,
        pelapor: String
    ) {
        val signedPoin = if (tipe == DisiplinTipe.PELANGGARAN) -kotlin.math.abs(poin) else kotlin.math.abs(poin)
        dao.upsertDisiplin(
            DisiplinEntity(
                idCatatan = "DSP-${UUID.randomUUID().toString().take(6).uppercase()}",
                tanggal = tanggal,
                nisn = siswa.nisn,
                nama = siswa.namaLengkap,
                tipe = tipe,
                kategori = kategori,
                deskripsiOtomatis = deskripsi.trim(),
                poin = signedPoin,
                pelapor = pelapor
            )
        )
        prefs.incrementPendingSync()
    }

    suspend fun deleteDisiplin(id: String) {
        dao.deleteDisiplin(id)
        prefs.incrementPendingSync()
    }

    // --- Pengaturan & Hari Libur ---
    suspend fun saveSetting(key: String, value: String) {
        dao.upsertPengaturan(PengaturanEntity(key, value.trim()))
        if (key != SettingKey.LAST_SYNC && key != SettingKey.GAS_URL) {
            prefs.incrementPendingSync()
        }
    }

    suspend fun addHoliday(tanggal: String, keterangan: String) {
        dao.upsertHariLibur(HariLiburEntity(tanggal.trim(), keterangan.trim()))
        prefs.incrementPendingSync()
    }

    suspend fun deleteHoliday(tanggal: String) {
        dao.deleteHariLibur(tanggal)
        prefs.incrementPendingSync()
    }

    // --- Sync ---
    suspend fun testConnection(url: String): SyncResult = syncClient.ping(url)

    suspend fun pushToSheets(url: String): SyncResult {
        val payload = SyncPayload(
            users = dao.getAllUsers(),
            siswa = dao.getAllSiswa(),
            pengaturan = dao.getAllPengaturan(),
            hariLibur = dao.getAllHariLibur(),
            absensi = dao.getAllAbsensi(),
            rekapAbsensi = dao.getAllRekapAbsensi(),
            kas = dao.getAllKas(),
            jadwalPiket = dao.getAllJadwalPiket(),
            pengumuman = dao.getAllPengumuman(),
            disiplin = dao.getAllDisiplin()
        )
        val result = syncClient.pushAll(url, payload)
        if (result is SyncResult.Success) {
            prefs.resetPendingSync()
            dao.upsertPengaturan(PengaturanEntity(SettingKey.LAST_SYNC, DateUtils.currentTimestamp()))
        }
        return result
    }

    suspend fun pullFromSheets(url: String): SyncResult {
        val result = syncClient.pullAll(url)
        if (result is SyncResult.Success && result.payload != null) {
            val p = result.payload
            if (p.siswa.isNotEmpty()) {
                dao.clearSiswa(); dao.upsertSiswa(p.siswa)
            }
            if (p.users.isNotEmpty()) {
                dao.clearUsers(); dao.upsertUsers(p.users)
            }
            if (p.pengaturan.isNotEmpty()) {
                // Keep local GAS URL so it never accidentally wipes itself
                val merged = p.pengaturan.filterNot { it.key == SettingKey.GAS_URL || it.key == SettingKey.LAST_SYNC }
                dao.upsertPengaturanList(merged)
            }
            if (p.hariLibur.isNotEmpty()) {
                dao.clearHariLibur(); dao.upsertHariLiburList(p.hariLibur)
            }
            if (p.absensi.isNotEmpty()) {
                dao.clearAbsensi(); dao.upsertAbsensiList(p.absensi)
            }
            if (p.rekapAbsensi.isNotEmpty()) {
                dao.clearRekap(); dao.upsertRekapList(p.rekapAbsensi)
            }
            if (p.kas.isNotEmpty()) {
                dao.clearKas(); dao.upsertKasList(p.kas)
            }
            if (p.jadwalPiket.isNotEmpty()) {
                dao.clearJadwalPiket(); dao.upsertJadwalPiketList(p.jadwalPiket)
            }
            if (p.pengumuman.isNotEmpty()) {
                dao.clearPengumuman(); dao.upsertPengumumanList(p.pengumuman)
            }
            if (p.disiplin.isNotEmpty()) {
                dao.clearDisiplin(); dao.upsertDisiplinList(p.disiplin)
            }
            prefs.resetPendingSync()
            dao.upsertPengaturan(PengaturanEntity(SettingKey.LAST_SYNC, DateUtils.currentTimestamp()))
        }
        return result
    }
}
