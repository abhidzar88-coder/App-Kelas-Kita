package com.example.data

object SeedData {
    val siswaList = listOf(
        SiswaEntity("0091234501", 1, "Aditya Pratama Putra", "L", "1-1"),
        SiswaEntity("0091234502", 2, "Aisyah Nur Ramadhani", "P", "1-2"),
        SiswaEntity("0091234503", 3, "Bima Sakti Nugroho", "L", "1-3"),
        SiswaEntity("0091234504", 4, "Citra Dewi Lestari", "P", "1-4"),
        SiswaEntity("0091234505", 5, "Daffa Arya Maulana", "L", "2-1"),
        SiswaEntity("0091234506", 6, "Dina Aprilia Sari", "P", "2-2"),
        SiswaEntity("0091234507", 7, "Fajar Rizky Hidayat", "L", "2-3"),
        SiswaEntity("0091234508", 8, "Gita Permata Putri", "P", "2-4"),
        SiswaEntity("0091234509", 9, "Hafidz Ramadhan Hakim", "L", "3-1"),
        SiswaEntity("0091234510", 10, "Intan Cahaya Ningrum", "P", "3-2"),
        SiswaEntity("0091234511", 11, "Kevin Alamsyah", "L", "3-3"),
        SiswaEntity("0091234512", 12, "Laila Rahmawati", "P", "3-4"),
        SiswaEntity("0091234513", 13, "M. Farhan Azhari", "L", "4-1"),
        SiswaEntity("0091234514", 14, "Nabila Putri Azzahra", "P", "4-2"),
        SiswaEntity("0091234515", 15, "Raka Wijaya Kusuma", "L", "4-3"),
        SiswaEntity("0091234516", 16, "Zahra Salsabila", "P", "4-4")
    )

    val usersList: List<UserEntity> = buildList {
        add(UserEntity("USR-WALI", "walikelas", "Bu Ratna Sari, S.Pd.", "1234", UserRole.WALI_KELAS, "081234567890"))
        add(UserEntity("USR-KETUA", "pengurus", "Aditya Pratama (Ketua)", "2345", UserRole.PENGURUS, "081234567891"))
        add(UserEntity("USR-BEND", "bendahara", "Aisyah Nur (Bendahara)", "3456", UserRole.PENGURUS, "081234567892"))
        siswaList.forEachIndexed { idx, s ->
            add(
                UserEntity(
                    userId = "USR-S${(idx + 1).toString().padStart(2, '0')}",
                    nisn = s.nisn,
                    nama = s.namaLengkap,
                    pin = "1111",
                    role = UserRole.SISWA,
                    noWaOrtu = "0813${(10000000 + idx * 12345)}"
                )
            )
        }
    }

    fun defaultSettings(): List<PengaturanEntity> {
        val today = DateUtils.todayIso()
        val effectiveStart = DateUtils.shiftDays(today, -14)
        return listOf(
            PengaturanEntity(SettingKey.NAMA_KELAS, "VII-9"),
            PengaturanEntity(SettingKey.NOMINAL_KAS_HARIAN, "1000"),
            PengaturanEntity(SettingKey.HARI_AKTIF, "Senin-Jumat"),
            PengaturanEntity(SettingKey.TAHUN_AJARAN, "2026/2027"),
            PengaturanEntity(SettingKey.TANGGAL_MULAI_KAS, effectiveStart),
            PengaturanEntity(SettingKey.GAS_URL, ""),
            PengaturanEntity(SettingKey.LAST_SYNC, "Belum pernah sinkronisasi")
        )
    }

    fun defaultHolidays(): List<HariLiburEntity> {
        val today = DateUtils.todayIso()
        val midDate = DateUtils.shiftDays(today, -5)
        return listOf(
            HariLiburEntity("2026-12-25", "Hari Raya Natal"),
            HariLiburEntity("2027-01-01", "Tahun Baru Masehi"),
            HariLiburEntity(
                if (DateUtils.isSchoolWeekday(midDate)) midDate else DateUtils.shiftDays(midDate, -2),
                "Rapat Guru & Pembagian Rapor"
            )
        )
    }

    val jadwalPiketList = listOf(
        JadwalPiketEntity(
            hari = "Senin",
            daftarMapel = "Upacara • Matematika • Bahasa Indonesia • IPA",
            petugasPiket = "Aditya, Aisyah, Bima"
        ),
        JadwalPiketEntity(
            hari = "Selasa",
            daftarMapel = "Bahasa Inggris • IPS • Seni Budaya • PJOK",
            petugasPiket = "Citra, Daffa, Dina"
        ),
        JadwalPiketEntity(
            hari = "Rabu",
            daftarMapel = "IPA • Informatika • Pendidikan Pancasila • Bahasa Indonesia",
            petugasPiket = "Fajar, Gita, Hafidz"
        ),
        JadwalPiketEntity(
            hari = "Kamis",
            daftarMapel = "Matematika • Bahasa Inggris • Prakarya • BK",
            petugasPiket = "Intan, Kevin, Laila"
        ),
        JadwalPiketEntity(
            hari = "Jumat",
            daftarMapel = "PAI & Budi Pekerti • Literasi Pagi • IPS • Pramuka",
            petugasPiket = "M. Farhan, Nabila, Raka, Zahra"
        )
    )

    fun defaultPengumuman(): List<PengumumanEntity> {
        val today = DateUtils.todayIso()
        return listOf(
            PengumumanEntity(
                idInfo = "INF-001",
                tanggal = today,
                judul = "Persiapan Penilaian Akhir Semester",
                isiPengumuman = "Mohon seluruh siswa VII-9 membawa alat tulis lengkap dan kartu ujian mulai hari Senin depan. Jaga kesehatan dan kurangi bermain gawai di malam hari.",
                kategori = PengumumanKategori.PENTING,
                penulis = "Bu Ratna Sari, S.Pd."
            ),
            PengumumanEntity(
                idInfo = "INF-002",
                tanggal = DateUtils.shiftDays(today, -1),
                judul = "Tugas Kelompok IPA - Ekosistem",
                isiPengumuman = "Kumpulkan poster ekosistem darat dan air pada hari Rabu pukul 08.00 WIB di meja guru IPA. Boleh dikerjakan per kelompok bangku.",
                kategori = PengumumanKategori.TUGAS,
                penulis = "Bu Ratna Sari, S.Pd."
            ),
            PengumumanEntity(
                idInfo = "INF-003",
                tanggal = DateUtils.shiftDays(today, -3),
                judul = "Kerja Bakti & Lomba Kebersihan Kelas",
                isiPengumuman = "Hari Jumat pagi setelah literasi akan diadakan lomba kebersihan antar kelas. Petugas piket dimohon membawa lap dan cairan pembersih kaca.",
                kategori = PengumumanKategori.KEGIATAN,
                penulis = "Aditya Pratama (Ketua)"
            )
        )
    }

    fun defaultAbsensi(): List<AbsensiEntity> {
        val today = DateUtils.todayIso()
        val effectiveStart = DateUtils.shiftDays(today, -4)
        val days = DateUtils.getEffectiveSchoolDays(effectiveStart, today, emptySet()).ifEmpty { listOf(today) }
        val result = mutableListOf<AbsensiEntity>()
        days.forEachIndexed { dayIdx, d ->
            val month = DateUtils.monthFromDate(d)
            siswaList.forEachIndexed { sIdx, s ->
                val status = when {
                    dayIdx == days.lastIndex && sIdx == 4 -> AttendanceStatus.SAKIT
                    dayIdx == days.lastIndex && sIdx == 10 -> AttendanceStatus.IZIN
                    dayIdx == days.lastIndex && sIdx == 14 -> AttendanceStatus.ALFA
                    sIdx == 6 && dayIdx == 0 -> AttendanceStatus.SAKIT
                    sIdx == 11 && dayIdx == 1 -> AttendanceStatus.IZIN
                    else -> AttendanceStatus.HADIR
                }
                val ket = when (status) {
                    AttendanceStatus.SAKIT -> "Surat dokter orang tua"
                    AttendanceStatus.IZIN -> "Acara keluarga"
                    AttendanceStatus.ALFA -> "Belum ada konfirmasi"
                    else -> ""
                }
                result.add(
                    AbsensiEntity(
                        idAbsen = "$d|${s.nisn}",
                        tanggal = d,
                        bulanTahun = month,
                        nisn = s.nisn,
                        nama = s.namaLengkap,
                        status = status,
                        keterangan = ket,
                        penginput = "Aditya Pratama (Ketua)"
                    )
                )
            }
        }
        return result
    }

    fun defaultKas(holidays: Set<String>): List<KasTransaksiEntity> {
        val today = DateUtils.todayIso()
        val start = DateUtils.shiftDays(today, -14)
        val effectiveDays = DateUtils.getEffectiveSchoolDays(start, today, holidays)
        val result = mutableListOf<KasTransaksiEntity>()
        var txNum = 1

        siswaList.forEachIndexed { idx, s ->
            // Vary how many days each student has paid so dashboard shows realistic arrears
            val paidDays = when {
                idx % 4 == 0 -> effectiveDays // Lunas penuh!
                idx % 4 == 1 -> effectiveDays.dropLast(minOf(2, effectiveDays.size))
                idx % 4 == 2 -> effectiveDays.dropLast(minOf(4, effectiveDays.size))
                else -> effectiveDays.dropLast(minOf(1, effectiveDays.size))
            }
            paidDays.forEach { d ->
                result.add(
                    KasTransaksiEntity(
                        idTransaksi = "KAS-${txNum++.toString().padStart(4, '0')}",
                        tanggalBayar = paidDays.last(),
                        tanggalTagihan = d,
                        nisn = s.nisn,
                        nama = s.namaLengkap,
                        jenis = KasJenis.SETORAN,
                        nominal = 1000,
                        keterangan = "Kas harian VII-9",
                        penginput = "Aisyah Nur (Bendahara)"
                    )
                )
            }
        }

        // Expenses
        result.add(
            KasTransaksiEntity(
                idTransaksi = "KAS-${txNum++.toString().padStart(4, '0')}",
                tanggalBayar = DateUtils.shiftDays(today, -4),
                tanggalTagihan = "-",
                nisn = "-",
                nama = "Pengeluaran Kelas",
                jenis = KasJenis.PENGELUARAN,
                nominal = 18000,
                keterangan = "Pembelian spidol whiteboard (3 pcs) & penghapus",
                penginput = "Aisyah Nur (Bendahara)"
            )
        )
        result.add(
            KasTransaksiEntity(
                idTransaksi = "KAS-${txNum.toString().padStart(4, '0')}",
                tanggalBayar = DateUtils.shiftDays(today, -1),
                tanggalTagihan = "-",
                nisn = "-",
                nama = "Pengeluaran Kelas",
                jenis = KasJenis.PENGELUARAN,
                nominal = 12000,
                keterangan = "Isi ulang tisu & sabun cuci tangan kelas",
                penginput = "Aisyah Nur (Bendahara)"
            )
        )
        return result
    }

    fun defaultDisiplin(): List<DisiplinEntity> {
        val today = DateUtils.todayIso()
        return listOf(
            DisiplinEntity(
                idCatatan = "DSP-001",
                tanggal = today,
                nisn = "0091234502",
                nama = "Aisyah Nur Ramadhani",
                tipe = DisiplinTipe.PERILAKU_BAIK,
                kategori = "Membantu Teman & Inisiatif",
                deskripsiOtomatis = "Pada tanggal ${DateUtils.formatPretty(today)}, ananda Aisyah Nur Ramadhani menunjukkan sikap terpuji dalam kategori Membantu Teman & Inisiatif di kelas VII-9. Diapresiasi dengan +10 poin perilaku baik.",
                poin = 10,
                pelapor = "Bu Ratna Sari, S.Pd."
            ),
            DisiplinEntity(
                idCatatan = "DSP-002",
                tanggal = DateUtils.shiftDays(today, -1),
                nisn = "0091234501",
                nama = "Aditya Pratama Putra",
                tipe = DisiplinTipe.PERILAKU_BAIK,
                kategori = "Kepemimpinan & Ketertiban",
                deskripsiOtomatis = "Pada tanggal ${DateUtils.formatPretty(DateUtils.shiftDays(today, -1))}, ananda Aditya Pratama Putra menunjukkan sikap terpuji dalam kategori Kepemimpinan & Ketertiban di kelas VII-9. Diapresiasi dengan +15 poin perilaku baik.",
                poin = 15,
                pelapor = "Bu Ratna Sari, S.Pd."
            ),
            DisiplinEntity(
                idCatatan = "DSP-003",
                tanggal = DateUtils.shiftDays(today, -2),
                nisn = "0091234515",
                nama = "Raka Wijaya Kusuma",
                tipe = DisiplinTipe.PELANGGARAN,
                kategori = "Terlambat Masuk Kelas",
                deskripsiOtomatis = "Pada tanggal ${DateUtils.formatPretty(DateUtils.shiftDays(today, -2))}, ananda Raka Wijaya Kusuma tercatat melakukan pelanggaran ringan kategori Terlambat Masuk Kelas dan telah diberikan arahan pembinaan oleh pengurus/wali kelas (-5 poin).",
                poin = -5,
                pelapor = "Bu Ratna Sari, S.Pd."
            ),
            DisiplinEntity(
                idCatatan = "DSP-004",
                tanggal = DateUtils.shiftDays(today, -3),
                nisn = "0091234504",
                nama = "Citra Dewi Lestari",
                tipe = DisiplinTipe.PERILAKU_BAIK,
                kategori = "Menjaga Kebersihan Kelas",
                deskripsiOtomatis = "Pada tanggal ${DateUtils.formatPretty(DateUtils.shiftDays(today, -3))}, ananda Citra Dewi Lestari menunjukkan sikap terpuji dalam kategori Menjaga Kebersihan Kelas di kelas VII-9. Diapresiasi dengan +10 poin perilaku baik.",
                poin = 10,
                pelapor = "Aditya Pratama (Ketua)"
            ),
            DisiplinEntity(
                idCatatan = "DSP-005",
                tanggal = DateUtils.shiftDays(today, -4),
                nisn = "0091234511",
                nama = "Kevin Alamsyah",
                tipe = DisiplinTipe.PELANGGARAN,
                kategori = "Tidak Mengumpulkan Tugas",
                deskripsiOtomatis = "Pada tanggal ${DateUtils.formatPretty(DateUtils.shiftDays(today, -4))}, ananda Kevin Alamsyah tercatat melakukan pelanggaran ringan kategori Tidak Mengumpulkan Tugas dan telah diberikan arahan pembinaan oleh pengurus/wali kelas (-10 poin).",
                poin = -10,
                pelapor = "Bu Ratna Sari, S.Pd."
            )
        )
    }

    data class DisiplinMasterKategori(val nama: String, val defaultPoin: Int, val tipe: String)

    val masterKategoriDisiplin = listOf(
        DisiplinMasterKategori("Terlambat Masuk Kelas", -5, DisiplinTipe.PELANGGARAN),
        DisiplinMasterKategori("Atribut Seragam Tidak Lengkap", -5, DisiplinTipe.PELANGGARAN),
        DisiplinMasterKategori("Tidak Mengumpulkan Tugas", -10, DisiplinTipe.PELANGGARAN),
        DisiplinMasterKategori("Mengganggu Ketertiban Kelas", -10, DisiplinTipe.PELANGGARAN),
        DisiplinMasterKategori("Tidak Melaksanakan Piket", -5, DisiplinTipe.PELANGGARAN),
        DisiplinMasterKategori("Menjaga Kebersihan Kelas", 10, DisiplinTipe.PERILAKU_BAIK),
        DisiplinMasterKategori("Membantu Teman & Inisiatif", 10, DisiplinTipe.PERILAKU_BAIK),
        DisiplinMasterKategori("Kepemimpinan & Ketertiban", 15, DisiplinTipe.PERILAKU_BAIK),
        DisiplinMasterKategori("Prestasi & Keaktifan Belajar", 20, DisiplinTipe.PERILAKU_BAIK),
        DisiplinMasterKategori("Disiplin & Tepat Waktu", 5, DisiplinTipe.PERILAKU_BAIK)
    )

    fun buildAutoDescription(
        nama: String,
        tanggalIso: String,
        tipe: String,
        kategori: String,
        poin: Int
    ): String {
        val tgl = DateUtils.formatPretty(tanggalIso)
        return if (tipe == DisiplinTipe.PERILAKU_BAIK) {
            "Pada tanggal $tgl, ananda $nama menunjukkan sikap terpuji dalam kategori $kategori di kelas VII-9. Diapresiasi dengan +${kotlin.math.abs(poin)} poin perilaku baik."
        } else {
            "Pada tanggal $tgl, ananda $nama tercatat melakukan pelanggaran kategori $kategori dan telah diberikan arahan pembinaan oleh pengurus/wali kelas (-${kotlin.math.abs(poin)} poin)."
        }
    }
}
