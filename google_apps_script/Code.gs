/**
 * KelasKita SMP — Kelas VII-9
 * Google Apps Script Web App API Backend (Code.gs)
 *
 * CARA DEPLOY:
 * 1. Buka Google Sheets baru -> Extensions -> Apps Script.
 * 2. Hapus kode lama, tempel seluruh isi file Code.gs ini, lalu Save.
 * 3. Pilih fungsi "setupDatabase" -> klik Run -> izinkan akses (Authorize).
 *    (Otomatis membuat 10 sheet + header + data contoh Kelas VII-9).
 * 4. Klik Deploy -> New deployment -> pilih jenis "Web app".
 *    - Execute as: Me
 *    - Who has access: Anyone
 * 5. Salin Web App URL (https://script.google.com/macros/s/.../exec)
 *    dan tempel di menu Pengaturan pada aplikasi KelasKita VII-9.
 */

const SHEETS_SCHEMA = {
  Users: ["UserID", "NISN", "Nama", "PIN", "Role", "NoWA_Ortu"],
  Siswa: ["NISN", "NoAbsen", "NamaLengkap", "JenisKelamin", "PosisiKursi"],
  Pengaturan: ["Key", "Value"],
  HariLibur: ["Tanggal", "KeteranganLibur"],
  Absensi_Harian: ["ID_Absen", "Tanggal", "BulanTahun", "NISN", "Nama", "Status", "Keterangan", "Penginput"],
  Rekap_Absensi_Bulanan: ["BulanTahun", "NISN", "Nama", "TotalHadir", "TotalSakit", "TotalIzin", "TotalAlfa", "PersentaseHadir"],
  Kas_Transaksi: ["ID_Transaksi", "TanggalBayar", "TanggalTagihan", "NISN", "Nama", "Jenis", "Nominal", "Keterangan", "Penginput"],
  Jadwal_Piket: ["Hari", "DaftarMapel", "PetugasPiket"],
  Pengumuman: ["ID_Info", "Tanggal", "Judul", "IsiPengumuman", "Kategori", "Penulis"],
  Disiplin_Poin: ["ID_Catatan", "Tanggal", "NISN", "Nama", "Tipe", "Kategori", "DeskripsiOtomatis", "Poin", "Pelapor"]
};

function setupDatabase() {
  const ss = SpreadsheetApp.getActiveSpreadsheet();
  Object.keys(SHEETS_SCHEMA).forEach(function (name) {
    let sheet = ss.getSheetByName(name);
    if (!sheet) {
      sheet = ss.insertSheet(name);
    }
    const headers = SHEETS_SCHEMA[name];
    sheet.getRange(1, 1, 1, headers.length).setValues([headers]);
    sheet.getRange(1, 1, 1, headers.length)
      .setBackground("#0f172a")
      .setFontColor("#06b6d4")
      .setFontWeight("bold");
    sheet.setFrozenRows(1);
  });

  // Seed hanya jika masih kosong (baris <= 1)
  seedIfEmpty(ss, "Pengaturan", [
    ["NamaKelas", "VII-9"],
    ["NominalKasHarian", "1000"],
    ["HariAktif", "Senin-Jumat"],
    ["TahunAjaran", "2026/2027"],
    ["TanggalMulaiKas", formatDate(new Date(Date.now() - 14 * 86400000))]
  ]);

  const siswaSample = [
    ["0091234501", 1, "Aditya Pratama Putra", "L", "1-1"],
    ["0091234502", 2, "Aisyah Nur Ramadhani", "P", "1-2"],
    ["0091234503", 3, "Bima Sakti Nugroho", "L", "1-3"],
    ["0091234504", 4, "Citra Dewi Lestari", "P", "1-4"],
    ["0091234505", 5, "Daffa Arya Maulana", "L", "2-1"],
    ["0091234506", 6, "Dina Aprilia Sari", "P", "2-2"],
    ["0091234507", 7, "Fajar Rizky Hidayat", "L", "2-3"],
    ["0091234508", 8, "Gita Permata Putri", "P", "2-4"],
    ["0091234509", 9, "Hafidz Ramadhan Hakim", "L", "3-1"],
    ["0091234510", 10, "Intan Cahaya Ningrum", "P", "3-2"],
    ["0091234511", 11, "Kevin Alamsyah", "L", "3-3"],
    ["0091234512", 12, "Laila Rahmawati", "P", "3-4"],
    ["0091234513", 13, "M. Farhan Azhari", "L", "4-1"],
    ["0091234514", 14, "Nabila Putri Azzahra", "P", "4-2"],
    ["0091234515", 15, "Raka Wijaya Kusuma", "L", "4-3"],
    ["0091234516", 16, "Zahra Salsabila", "P", "4-4"]
  ];
  seedIfEmpty(ss, "Siswa", siswaSample);

  const usersSample = [
    ["USR-WALI", "walikelas", "Bu Ratna Sari, S.Pd.", "1234", "WaliKelas", "081234567890"],
    ["USR-KETUA", "pengurus", "Aditya Pratama (Ketua)", "2345", "Pengurus", "081234567891"],
    ["USR-BEND", "bendahara", "Aisyah Nur (Bendahara)", "3456", "Pengurus", "081234567892"]
  ];
  siswaSample.forEach(function (s, i) {
    usersSample.push(["USR-S" + String(i + 1).padStart(2, "0"), s[0], s[2], "1111", "Siswa", "0813" + (10000000 + i * 12345)]);
  });
  seedIfEmpty(ss, "Users", usersSample);

  seedIfEmpty(ss, "HariLibur", [
    ["2026-12-25", "Hari Raya Natal"],
    ["2027-01-01", "Tahun Baru Masehi"]
  ]);

  seedIfEmpty(ss, "Jadwal_Piket", [
    ["Senin", "Upacara • Matematika • Bahasa Indonesia • IPA", "Aditya, Aisyah, Bima"],
    ["Selasa", "Bahasa Inggris • IPS • Seni Budaya • PJOK", "Citra, Daffa, Dina"],
    ["Rabu", "IPA • Informatika • Pendidikan Pancasila • Bahasa Indonesia", "Fajar, Gita, Hafidz"],
    ["Kamis", "Matematika • Bahasa Inggris • Prakarya • BK", "Intan, Kevin, Laila"],
    ["Jumat", "PAI & Budi Pekerti • Literasi Pagi • IPS • Pramuka", "M. Farhan, Nabila, Raka, Zahra"]
  ]);

  const today = formatDate(new Date());
  seedIfEmpty(ss, "Pengumuman", [
    ["INF-001", today, "Persiapan Penilaian Akhir Semester", "Seluruh siswa VII-9 membawa alat tulis lengkap dan kartu ujian.", "Penting", "Bu Ratna Sari, S.Pd."]
  ]);

  return "Setup 10 sheet KelasKita VII-9 berhasil!";
}

function seedIfEmpty(ss, sheetName, rows) {
  const sheet = ss.getSheetByName(sheetName);
  if (sheet && sheet.getLastRow() <= 1 && rows.length > 0) {
    sheet.getRange(2, 1, rows.length, rows[0].length).setValues(rows);
  }
}

function doGet(e) {
  const action = (e && e.parameter && e.parameter.action) ? e.parameter.action : "ping";
  try {
    if (action === "ping") {
      return jsonResponse({ status: "ok", message: "KelasKita VII-9 API aktif" });
    }
    if (action === "getAll") {
      const ss = SpreadsheetApp.getActiveSpreadsheet();
      const data = {};
      Object.keys(SHEETS_SCHEMA).forEach(function (name) {
        data[name] = readSheetObjects(ss, name);
      });
      return jsonResponse({ status: "ok", data: data });
    }
    return jsonResponse({ status: "error", message: "Action tidak dikenal: " + action });
  } catch (err) {
    return jsonResponse({ status: "error", message: String(err) });
  }
}

function doPost(e) {
  const lock = LockService.getScriptLock();
  lock.waitLock(15000);
  try {
    const body = JSON.parse(e.postData.contents);
    const action = body.action || "syncAll";
    const ss = SpreadsheetApp.getActiveSpreadsheet();

    // Pastikan semua sheet tersedia
    Object.keys(SHEETS_SCHEMA).forEach(function (name) {
      if (!ss.getSheetByName(name)) {
        const s = ss.insertSheet(name);
        s.getRange(1, 1, 1, SHEETS_SCHEMA[name].length).setValues([SHEETS_SCHEMA[name]]);
        s.setFrozenRows(1);
      }
    });

    if (action === "syncAll" && body.data) {
      Object.keys(SHEETS_SCHEMA).forEach(function (name) {
        if (Array.isArray(body.data[name])) {
          writeSheetObjects(ss, name, SHEETS_SCHEMA[name], body.data[name]);
        }
      });
      // Hitung ulang rekap absensi bulanan otomatis di server
      recomputeRekapBulanan(ss);
      return jsonResponse({
        status: "ok",
        message: "Berhasil sinkronisasi semua sheet pada " + new Date().toLocaleString("id-ID")
      });
    }

    return jsonResponse({ status: "error", message: "Action POST tidak dikenal: " + action });
  } catch (err) {
    return jsonResponse({ status: "error", message: String(err) });
  } finally {
    lock.releaseLock();
  }
}

function readSheetObjects(ss, name) {
  const sheet = ss.getSheetByName(name);
  if (!sheet || sheet.getLastRow() <= 1) return [];
  const values = sheet.getDataRange().getValues();
  const headers = values[0];
  return values.slice(1).map(function (row) {
    const obj = {};
    headers.forEach(function (h, i) {
      obj[h] = row[i] instanceof Date ? formatDate(row[i]) : row[i];
    });
    return obj;
  });
}

function writeSheetObjects(ss, name, headers, rows) {
  const sheet = ss.getSheetByName(name);
  sheet.clearContents();
  const values = [headers];
  rows.forEach(function (obj) {
    values.push(headers.map(function (h) { return obj[h] !== undefined ? obj[h] : ""; }));
  });
  sheet.getRange(1, 1, values.length, headers.length).setValues(values);
  sheet.getRange(1, 1, 1, headers.length)
    .setBackground("#0f172a")
    .setFontColor("#06b6d4")
    .setFontWeight("bold");
  sheet.setFrozenRows(1);
}

function recomputeRekapBulanan(ss) {
  const absensi = readSheetObjects(ss, "Absensi_Harian");
  const siswa = readSheetObjects(ss, "Siswa");
  const months = [...new Set(absensi.map(function (a) { return String(a.BulanTahun); }).filter(Boolean))];
  const rekapRows = [];
  months.forEach(function (bln) {
    siswa.forEach(function (s) {
      const list = absensi.filter(function (a) {
        return String(a.BulanTahun) === bln && String(a.NISN) === String(s.NISN);
      });
      const h = list.filter(function (a) { return a.Status === "Hadir"; }).length;
      const sk = list.filter(function (a) { return a.Status === "Sakit"; }).length;
      const iz = list.filter(function (a) { return a.Status === "Izin"; }).length;
      const al = list.filter(function (a) { return a.Status === "Alfa"; }).length;
      const total = h + sk + iz + al;
      const pct = total > 0 ? Math.round((h / total) * 1000) / 10 : 0;
      rekapRows.push({
        BulanTahun: bln,
        NISN: s.NISN,
        Nama: s.NamaLengkap,
        TotalHadir: h,
        TotalSakit: sk,
        TotalIzin: iz,
        TotalAlfa: al,
        PersentaseHadir: pct
      });
    });
  });
  writeSheetObjects(ss, "Rekap_Absensi_Bulanan", SHEETS_SCHEMA.Rekap_Absensi_Bulanan, rekapRows);
}

function formatDate(d) {
  return Utilities.formatDate(d, "Asia/Jakarta", "yyyy-MM-dd");
}

function jsonResponse(obj) {
  return ContentService
    .createTextOutput(JSON.stringify(obj))
    .setMimeType(ContentService.MimeType.JSON);
}
