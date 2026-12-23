package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KelasKitaDao {
    // Users
    @Query("SELECT * FROM users ORDER BY role, nama")
    fun observeUsers(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users")
    suspend fun getAllUsers(): List<UserEntity>

    @Query("SELECT * FROM users WHERE (LOWER(nisn) = LOWER(:identity) OR LOWER(userId) = LOWER(:identity)) AND pin = :pin LIMIT 1")
    suspend fun login(identity: String, pin: String): UserEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUsers(items: List<UserEntity>)

    // Siswa
    @Query("SELECT * FROM siswa ORDER BY noAbsen ASC")
    fun observeSiswa(): Flow<List<SiswaEntity>>

    @Query("SELECT * FROM siswa ORDER BY noAbsen ASC")
    suspend fun getAllSiswa(): List<SiswaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSiswa(items: List<SiswaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSingleSiswa(item: SiswaEntity)

    // Pengaturan
    @Query("SELECT * FROM pengaturan")
    fun observePengaturan(): Flow<List<PengaturanEntity>>

    @Query("SELECT * FROM pengaturan")
    suspend fun getAllPengaturan(): List<PengaturanEntity>

    @Query("SELECT value FROM pengaturan WHERE key = :key LIMIT 1")
    suspend fun getSetting(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPengaturan(item: PengaturanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPengaturanList(items: List<PengaturanEntity>)

    // Hari Libur
    @Query("SELECT * FROM hari_libur ORDER BY tanggal ASC")
    fun observeHariLibur(): Flow<List<HariLiburEntity>>

    @Query("SELECT * FROM hari_libur ORDER BY tanggal ASC")
    suspend fun getAllHariLibur(): List<HariLiburEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHariLibur(item: HariLiburEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHariLiburList(items: List<HariLiburEntity>)

    @Query("DELETE FROM hari_libur WHERE tanggal = :tanggal")
    suspend fun deleteHariLibur(tanggal: String)

    // Absensi Harian
    @Query("SELECT * FROM absensi_harian ORDER BY tanggal DESC, nisn ASC")
    fun observeAbsensi(): Flow<List<AbsensiEntity>>

    @Query("SELECT * FROM absensi_harian")
    suspend fun getAllAbsensi(): List<AbsensiEntity>

    @Query("SELECT * FROM absensi_harian WHERE bulanTahun = :bulanTahun")
    suspend fun getAbsensiByMonth(bulanTahun: String): List<AbsensiEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAbsensi(item: AbsensiEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAbsensiList(items: List<AbsensiEntity>)

    @Query("DELETE FROM absensi_harian WHERE idAbsen = :id")
    suspend fun deleteAbsensi(id: String)

    // Rekap Absensi Bulanan
    @Query("SELECT * FROM rekap_absensi_bulanan ORDER BY bulanTahun DESC, nama ASC")
    fun observeRekapAbsensi(): Flow<List<RekapAbsensiEntity>>

    @Query("SELECT * FROM rekap_absensi_bulanan")
    suspend fun getAllRekapAbsensi(): List<RekapAbsensiEntity>

    @Query("DELETE FROM rekap_absensi_bulanan WHERE bulanTahun = :bulanTahun")
    suspend fun clearRekapForMonth(bulanTahun: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRekapList(items: List<RekapAbsensiEntity>)

    // Kas Transaksi
    @Query("SELECT * FROM kas_transaksi ORDER BY tanggalBayar DESC, idTransaksi DESC")
    fun observeKas(): Flow<List<KasTransaksiEntity>>

    @Query("SELECT * FROM kas_transaksi ORDER BY tanggalBayar DESC, idTransaksi DESC")
    suspend fun getAllKas(): List<KasTransaksiEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKasList(items: List<KasTransaksiEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertKas(item: KasTransaksiEntity)

    @Query("DELETE FROM kas_transaksi WHERE idTransaksi = :id")
    suspend fun deleteKas(id: String)

    // Jadwal & Piket
    @Query("SELECT * FROM jadwal_piket")
    fun observeJadwalPiket(): Flow<List<JadwalPiketEntity>>

    @Query("SELECT * FROM jadwal_piket")
    suspend fun getAllJadwalPiket(): List<JadwalPiketEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJadwalPiket(item: JadwalPiketEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJadwalPiketList(items: List<JadwalPiketEntity>)

    // Pengumuman
    @Query("SELECT * FROM pengumuman ORDER BY tanggal DESC, idInfo DESC")
    fun observePengumuman(): Flow<List<PengumumanEntity>>

    @Query("SELECT * FROM pengumuman ORDER BY tanggal DESC, idInfo DESC")
    suspend fun getAllPengumuman(): List<PengumumanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPengumuman(item: PengumumanEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPengumumanList(items: List<PengumumanEntity>)

    @Query("DELETE FROM pengumuman WHERE idInfo = :id")
    suspend fun deletePengumuman(id: String)

    // Disiplin Poin
    @Query("SELECT * FROM disiplin_poin ORDER BY tanggal DESC, idCatatan DESC")
    fun observeDisiplin(): Flow<List<DisiplinEntity>>

    @Query("SELECT * FROM disiplin_poin ORDER BY tanggal DESC, idCatatan DESC")
    suspend fun getAllDisiplin(): List<DisiplinEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDisiplin(item: DisiplinEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDisiplinList(items: List<DisiplinEntity>)

    @Query("DELETE FROM disiplin_poin WHERE idCatatan = :id")
    suspend fun deleteDisiplin(id: String)

    // Clear all for full cloud pull replace
    @Query("DELETE FROM users") suspend fun clearUsers()
    @Query("DELETE FROM siswa") suspend fun clearSiswa()
    @Query("DELETE FROM hari_libur") suspend fun clearHariLibur()
    @Query("DELETE FROM absensi_harian") suspend fun clearAbsensi()
    @Query("DELETE FROM rekap_absensi_bulanan") suspend fun clearRekap()
    @Query("DELETE FROM kas_transaksi") suspend fun clearKas()
    @Query("DELETE FROM jadwal_piket") suspend fun clearJadwalPiket()
    @Query("DELETE FROM pengumuman") suspend fun clearPengumuman()
    @Query("DELETE FROM disiplin_poin") suspend fun clearDisiplin()
}
