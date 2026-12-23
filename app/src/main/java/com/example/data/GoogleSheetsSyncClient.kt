package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class SyncPayload(
    val users: List<UserEntity>,
    val siswa: List<SiswaEntity>,
    val pengaturan: List<PengaturanEntity>,
    val hariLibur: List<HariLiburEntity>,
    val absensi: List<AbsensiEntity>,
    val rekapAbsensi: List<RekapAbsensiEntity>,
    val kas: List<KasTransaksiEntity>,
    val jadwalPiket: List<JadwalPiketEntity>,
    val pengumuman: List<PengumumanEntity>,
    val disiplin: List<DisiplinEntity>
)

sealed class SyncResult {
    data class Success(val message: String, val payload: SyncPayload? = null) : SyncResult()
    data class Error(val message: String) : SyncResult()
}

class GoogleSheetsSyncClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    private val jsonType = "application/json; charset=utf-8".toMediaType()

    suspend fun ping(url: String): SyncResult = withContext(Dispatchers.IO) {
        if (!isValidGasUrl(url)) {
            return@withContext SyncResult.Error("URL tidak valid. Gunakan URL Web App https://script.google.com/macros/s/.../exec")
        }
        try {
            val sep = if (url.contains("?")) "&" else "?"
            val req = Request.Builder().url("${url.trim()}${sep}action=ping").get().build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (res.isSuccessful && body.contains("ok", ignoreCase = true)) {
                    SyncResult.Success("Terhubung ke Google Sheets API!")
                } else {
                    SyncResult.Error("Server merespons (${res.code}). Pastikan akses Web App diset ke 'Anyone'.")
                }
            }
        } catch (e: Exception) {
            SyncResult.Error("Gagal terhubung (mode offline): ${e.localizedMessage ?: "Periksa internet"}")
        }
    }

    suspend fun pushAll(url: String, payload: SyncPayload): SyncResult = withContext(Dispatchers.IO) {
        if (!isValidGasUrl(url)) {
            return@withContext SyncResult.Error("URL Google Apps Script belum diisi atau tidak valid.")
        }
        try {
            val root = JSONObject().apply {
                put("action", "syncAll")
                put("data", encodePayload(payload))
            }
            val req = Request.Builder()
                .url(url.trim())
                .post(root.toString().toRequestBody(jsonType))
                .build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (res.isSuccessful) {
                    val json = runCatching { JSONObject(body) }.getOrNull()
                    if (json?.optString("status") == "error") {
                        SyncResult.Error(json.optString("message", "Gagal menyimpan ke Sheets"))
                    } else {
                        SyncResult.Success(json?.optString("message") ?: "Sinkronisasi ke Google Sheets berhasil!")
                    }
                } else {
                    SyncResult.Error("HTTP ${res.code}: Gagal mengirim data ke Sheets.")
                }
            }
        } catch (e: Exception) {
            SyncResult.Error("Offline / Gagal sinkronisasi: ${e.localizedMessage ?: "Periksa koneksi"}")
        }
    }

    suspend fun pullAll(url: String): SyncResult = withContext(Dispatchers.IO) {
        if (!isValidGasUrl(url)) {
            return@withContext SyncResult.Error("URL Google Apps Script belum diisi atau tidak valid.")
        }
        try {
            val sep = if (url.contains("?")) "&" else "?"
            val req = Request.Builder().url("${url.trim()}${sep}action=getAll").get().build()
            client.newCall(req).execute().use { res ->
                val body = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    return@withContext SyncResult.Error("HTTP ${res.code}: Gagal menarik data.")
                }
                val root = JSONObject(body)
                if (root.optString("status") == "error") {
                    return@withContext SyncResult.Error(root.optString("message", "Gagal membaca sheet."))
                }
                val data = root.optJSONObject("data") ?: root
                SyncResult.Success("Data berhasil ditarik dari Google Sheets!", decodePayload(data))
            }
        } catch (e: Exception) {
            SyncResult.Error("Offline / Gagal tarik data: ${e.localizedMessage ?: "Periksa koneksi"}")
        }
    }

    private fun isValidGasUrl(url: String): Boolean {
        val trimmed = url.trim()
        return trimmed.startsWith("https://") && trimmed.contains("script.google")
    }

    private fun encodePayload(p: SyncPayload): JSONObject = JSONObject().apply {
        put("Users", JSONArray().apply {
            p.users.forEach {
                put(JSONObject().apply {
                    put("UserID", it.userId); put("NISN", it.nisn); put("Nama", it.nama)
                    put("PIN", it.pin); put("Role", it.role); put("NoWA_Ortu", it.noWaOrtu)
                })
            }
        })
        put("Siswa", JSONArray().apply {
            p.siswa.forEach {
                put(JSONObject().apply {
                    put("NISN", it.nisn); put("NoAbsen", it.noAbsen); put("NamaLengkap", it.namaLengkap)
                    put("JenisKelamin", it.jenisKelamin); put("PosisiKursi", it.posisiKursi)
                })
            }
        })
        put("Pengaturan", JSONArray().apply {
            p.pengaturan.forEach {
                put(JSONObject().apply { put("Key", it.key); put("Value", it.value) })
            }
        })
        put("HariLibur", JSONArray().apply {
            p.hariLibur.forEach {
                put(JSONObject().apply { put("Tanggal", it.tanggal); put("KeteranganLibur", it.keteranganLibur) })
            }
        })
        put("Absensi_Harian", JSONArray().apply {
            p.absensi.forEach {
                put(JSONObject().apply {
                    put("ID_Absen", it.idAbsen); put("Tanggal", it.tanggal); put("BulanTahun", it.bulanTahun)
                    put("NISN", it.nisn); put("Nama", it.nama); put("Status", it.status)
                    put("Keterangan", it.keterangan); put("Penginput", it.penginput)
                })
            }
        })
        put("Rekap_Absensi_Bulanan", JSONArray().apply {
            p.rekapAbsensi.forEach {
                put(JSONObject().apply {
                    put("BulanTahun", it.bulanTahun); put("NISN", it.nisn); put("Nama", it.nama)
                    put("TotalHadir", it.totalHadir); put("TotalSakit", it.totalSakit)
                    put("TotalIzin", it.totalIzin); put("TotalAlfa", it.totalAlfa)
                    put("PersentaseHadir", it.persentaseHadir)
                })
            }
        })
        put("Kas_Transaksi", JSONArray().apply {
            p.kas.forEach {
                put(JSONObject().apply {
                    put("ID_Transaksi", it.idTransaksi); put("TanggalBayar", it.tanggalBayar)
                    put("TanggalTagihan", it.tanggalTagihan); put("NISN", it.nisn); put("Nama", it.nama)
                    put("Jenis", it.jenis); put("Nominal", it.nominal); put("Keterangan", it.keterangan)
                    put("Penginput", it.penginput)
                })
            }
        })
        put("Jadwal_Piket", JSONArray().apply {
            p.jadwalPiket.forEach {
                put(JSONObject().apply {
                    put("Hari", it.hari); put("DaftarMapel", it.daftarMapel); put("PetugasPiket", it.petugasPiket)
                })
            }
        })
        put("Pengumuman", JSONArray().apply {
            p.pengumuman.forEach {
                put(JSONObject().apply {
                    put("ID_Info", it.idInfo); put("Tanggal", it.tanggal); put("Judul", it.judul)
                    put("IsiPengumuman", it.isiPengumuman); put("Kategori", it.kategori); put("Penulis", it.penulis)
                })
            }
        })
        put("Disiplin_Poin", JSONArray().apply {
            p.disiplin.forEach {
                put(JSONObject().apply {
                    put("ID_Catatan", it.idCatatan); put("Tanggal", it.tanggal); put("NISN", it.nisn)
                    put("Nama", it.nama); put("Tipe", it.tipe); put("Kategori", it.kategori)
                    put("DeskripsiOtomatis", it.deskripsiOtomatis); put("Poin", it.poin); put("Pelapor", it.pelapor)
                })
            }
        })
    }

    private fun decodePayload(d: JSONObject): SyncPayload {
        val users = mutableListOf<UserEntity>()
        d.optJSONArray("Users")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                users.add(UserEntity(
                    o.optString("UserID"), o.optString("NISN"), o.optString("Nama"),
                    o.optString("PIN"), o.optString("Role"), o.optString("NoWA_Ortu")
                ))
            }
        }
        val siswa = mutableListOf<SiswaEntity>()
        d.optJSONArray("Siswa")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                siswa.add(SiswaEntity(
                    o.optString("NISN"), o.optInt("NoAbsen"), o.optString("NamaLengkap"),
                    o.optString("JenisKelamin"), o.optString("PosisiKursi")
                ))
            }
        }
        val pengaturan = mutableListOf<PengaturanEntity>()
        d.optJSONArray("Pengaturan")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                pengaturan.add(PengaturanEntity(o.optString("Key"), o.optString("Value")))
            }
        }
        val libur = mutableListOf<HariLiburEntity>()
        d.optJSONArray("HariLibur")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                libur.add(HariLiburEntity(o.optString("Tanggal"), o.optString("KeteranganLibur")))
            }
        }
        val absensi = mutableListOf<AbsensiEntity>()
        d.optJSONArray("Absensi_Harian")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                absensi.add(AbsensiEntity(
                    o.optString("ID_Absen"), o.optString("Tanggal"), o.optString("BulanTahun"),
                    o.optString("NISN"), o.optString("Nama"), o.optString("Status"),
                    o.optString("Keterangan"), o.optString("Penginput")
                ))
            }
        }
        val rekap = mutableListOf<RekapAbsensiEntity>()
        d.optJSONArray("Rekap_Absensi_Bulanan")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val bln = o.optString("BulanTahun")
                val nisn = o.optString("NISN")
                rekap.add(RekapAbsensiEntity(
                    "$bln|$nisn", bln, nisn, o.optString("Nama"),
                    o.optInt("TotalHadir"), o.optInt("TotalSakit"),
                    o.optInt("TotalIzin"), o.optInt("TotalAlfa"),
                    o.optDouble("PersentaseHadir", 0.0).toFloat()
                ))
            }
        }
        val kas = mutableListOf<KasTransaksiEntity>()
        d.optJSONArray("Kas_Transaksi")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                kas.add(KasTransaksiEntity(
                    o.optString("ID_Transaksi"), o.optString("TanggalBayar"),
                    o.optString("TanggalTagihan"), o.optString("NISN"), o.optString("Nama"),
                    o.optString("Jenis"), o.optInt("Nominal"), o.optString("Keterangan"),
                    o.optString("Penginput")
                ))
            }
        }
        val jadwal = mutableListOf<JadwalPiketEntity>()
        d.optJSONArray("Jadwal_Piket")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                jadwal.add(JadwalPiketEntity(o.optString("Hari"), o.optString("DaftarMapel"), o.optString("PetugasPiket")))
            }
        }
        val pengumuman = mutableListOf<PengumumanEntity>()
        d.optJSONArray("Pengumuman")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                pengumuman.add(PengumumanEntity(
                    o.optString("ID_Info"), o.optString("Tanggal"), o.optString("Judul"),
                    o.optString("IsiPengumuman"), o.optString("Kategori"), o.optString("Penulis")
                ))
            }
        }
        val disiplin = mutableListOf<DisiplinEntity>()
        d.optJSONArray("Disiplin_Poin")?.let { arr ->
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                disiplin.add(DisiplinEntity(
                    o.optString("ID_Catatan"), o.optString("Tanggal"), o.optString("NISN"),
                    o.optString("Nama"), o.optString("Tipe"), o.optString("Kategori"),
                    o.optString("DeskripsiOtomatis"), o.optInt("Poin"), o.optString("Pelapor")
                ))
            }
        }
        return SyncPayload(users, siswa, pengaturan, libur, absensi, rekap, kas, jadwal, pengumuman, disiplin)
    }
}
