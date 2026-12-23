package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object UserRole {
    const val WALI_KELAS = "WaliKelas"
    const val PENGURUS = "Pengurus"
    const val SISWA = "Siswa"

    fun label(role: String): String = when (role) {
        WALI_KELAS -> "Wali Kelas"
        PENGURUS -> "Pengurus Kelas"
        else -> "Siswa"
    }
}

object AttendanceStatus {
    const val HADIR = "Hadir"
    const val SAKIT = "Sakit"
    const val IZIN = "Izin"
    const val ALFA = "Alfa"
    val ALL = listOf(HADIR, SAKIT, IZIN, ALFA)
}

object KasJenis {
    const val SETORAN = "Setoran"
    const val PENGELUARAN = "Pengeluaran"
}

object DisiplinTipe {
    const val PELANGGARAN = "Pelanggaran"
    const val PERILAKU_BAIK = "PerilakuBaik"
}

object PengumumanKategori {
    const val PENTING = "Penting"
    const val TUGAS = "Tugas"
    const val KEGIATAN = "Kegiatan"
    val ALL = listOf(PENTING, TUGAS, KEGIATAN)
}

object SettingKey {
    const val NAMA_KELAS = "NamaKelas"
    const val NOMINAL_KAS_HARIAN = "NominalKasHarian"
    const val HARI_AKTIF = "HariAktif"
    const val TAHUN_AJARAN = "TahunAjaran"
    const val TANGGAL_MULAI_KAS = "TanggalMulaiKas"
    const val GAS_URL = "GasWebAppUrl"
    const val LAST_SYNC = "LastSyncTime"
}

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: String,
    val nisn: String,
    val nama: String,
    val pin: String,
    val role: String,
    val noWaOrtu: String = ""
)

@Entity(tableName = "siswa")
data class SiswaEntity(
    @PrimaryKey val nisn: String,
    val noAbsen: Int,
    val namaLengkap: String,
    val jenisKelamin: String, // "L" / "P"
    val posisiKursi: String   // "1-1" .. "4-4"
)

@Entity(tableName = "pengaturan")
data class PengaturanEntity(
    @PrimaryKey val key: String,
    val value: String
)

@Entity(tableName = "hari_libur")
data class HariLiburEntity(
    @PrimaryKey val tanggal: String, // YYYY-MM-DD
    val keteranganLibur: String
)

@Entity(tableName = "absensi_harian")
data class AbsensiEntity(
    @PrimaryKey val idAbsen: String, // tanggal|nisn
    val tanggal: String,             // YYYY-MM-DD
    val bulanTahun: String,          // YYYY-MM
    val nisn: String,
    val nama: String,
    val status: String,
    val keterangan: String = "",
    val penginput: String = ""
)

@Entity(tableName = "rekap_absensi_bulanan")
data class RekapAbsensiEntity(
    @PrimaryKey val id: String,      // bulanTahun|nisn
    val bulanTahun: String,
    val nisn: String,
    val nama: String,
    val totalHadir: Int,
    val totalSakit: Int,
    val totalIzin: Int,
    val totalAlfa: Int,
    val persentaseHadir: Float
)

@Entity(tableName = "kas_transaksi")
data class KasTransaksiEntity(
    @PrimaryKey val idTransaksi: String,
    val tanggalBayar: String,        // YYYY-MM-DD
    val tanggalTagihan: String,      // YYYY-MM-DD (single date billed or "-" for expense)
    val nisn: String,                // "-" for expense
    val nama: String,
    val jenis: String,               // Setoran / Pengeluaran
    val nominal: Int,
    val keterangan: String = "",
    val penginput: String = ""
)

@Entity(tableName = "jadwal_piket")
data class JadwalPiketEntity(
    @PrimaryKey val hari: String,    // Senin..Jumat
    val daftarMapel: String,         // separated by " • "
    val petugasPiket: String         // separated by ", "
)

@Entity(tableName = "pengumuman")
data class PengumumanEntity(
    @PrimaryKey val idInfo: String,
    val tanggal: String,             // YYYY-MM-DD
    val judul: String,
    val isiPengumuman: String,
    val kategori: String,            // Penting / Tugas / Kegiatan
    val penulis: String
)

@Entity(tableName = "disiplin_poin")
data class DisiplinEntity(
    @PrimaryKey val idCatatan: String,
    val tanggal: String,             // YYYY-MM-DD
    val nisn: String,
    val nama: String,
    val tipe: String,                // Pelanggaran / PerilakuBaik
    val kategori: String,
    val deskripsiOtomatis: String,
    val poin: Int,                   // negative for violation, positive for good behavior
    val pelapor: String
)

data class KasSiswaStatus(
    val siswa: SiswaEntity,
    val tanggalSetorTerakhir: String?,
    val tanggalTagihanTerakhirLunas: String?,
    val jumlahHariEfektif: Int,
    val jumlahHariLunas: Int,
    val jumlahHariTertunggak: Int,
    val totalTertunggakRp: Int,
    val totalDisetorRp: Int,
    val tanggalBelumLunas: List<String>
)

data class DisiplinSiswaRekap(
    val siswa: SiswaEntity,
    val totalPlus: Int,
    val totalMinus: Int,
    val skorAkhir: Int,
    val jumlahCatatan: Int
)
