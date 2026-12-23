package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.R
import com.example.data.AbsensiEntity
import com.example.data.DateUtils
import com.example.data.DisiplinEntity
import com.example.data.DisiplinSiswaRekap
import com.example.data.KasSiswaStatus
import java.net.URLEncoder

object ExportHelpers {
    fun openWhatsAppReport(
        context: Context,
        tanggalIso: String,
        namaKelas: String,
        records: List<AbsensiEntity>,
        totalSiswa: Int
    ) {
        val h = records.count { it.status == "Hadir" }
        val s = records.filter { it.status == "Sakit" }
        val i = records.filter { it.status == "Izin" }
        val a = records.filter { it.status == "Alfa" }

        val sb = StringBuilder()
        sb.appendLine("*LAPORAN ABSENSI KELAS $namaKelas*")
        sb.appendLine("Tanggal: ${DateUtils.formatFullPretty(tanggalIso)}")
        sb.appendLine("Total Siswa: $totalSiswa")
        sb.appendLine("━━━━━━━━━━━━━━━━━━")
        sb.appendLine("✅ Hadir: $h")
        sb.appendLine("🟡 Sakit: ${s.size}")
        sb.appendLine("🔵 Izin: ${i.size}")
        sb.appendLine("🔴 Alfa: ${a.size}")
        if (s.isNotEmpty()) {
            sb.appendLine("\n*Sakit:* ${s.joinToString(", ") { it.nama }}")
        }
        if (i.isNotEmpty()) {
            sb.appendLine("\n*Izin:* ${i.joinToString(", ") { it.nama }}")
        }
        if (a.isNotEmpty()) {
            sb.appendLine("\n*Alfa:* ${a.joinToString(", ") { it.nama }}")
        }
        sb.appendLine("\n_Dikirim otomatis melalui KelasKita SMP ${namaKelas}_")

        val encoded = URLEncoder.encode(sb.toString(), "UTF-8")
        val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=$encoded"))
        runCatching {
            context.startActivity(waIntent)
        }.onFailure {
            sharePlainText(context, "Laporan Absensi $namaKelas", sb.toString())
        }
    }

    fun sharePlainText(context: Context, subject: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, subject))
    }

    fun shareDisiplinCsv(
        context: Context,
        rekapList: List<DisiplinSiswaRekap>,
        records: List<DisiplinEntity>
    ) {
        val sb = StringBuilder()
        sb.appendLine("NoAbsen,NISN,Nama,TotalPlus,TotalMinus,SkorAkhir,JumlahCatatan")
        rekapList.forEach { r ->
            sb.appendLine(
                "${r.siswa.noAbsen},${r.siswa.nisn},\"${r.siswa.namaLengkap}\",+${r.totalPlus},-${r.totalMinus},${r.skorAkhir},${r.jumlahCatatan}"
            )
        }
        sb.appendLine()
        sb.appendLine("ID,Tanggal,NISN,Nama,Tipe,Kategori,Poin,Deskripsi,Pelapor")
        records.forEach { d ->
            val safeDesc = d.deskripsiOtomatis.replace("\"", "\"\"")
            sb.appendLine(
                "${d.idCatatan},${d.tanggal},${d.nisn},\"${d.nama}\",${d.tipe},\"${d.kategori}\",${d.poin},\"$safeDesc\",\"${d.pelapor}\""
            )
        }
        sharePlainText(context, "Rekap Disiplin Kelas VII-9 (CSV)", sb.toString())
    }

    fun shareKasCsv(
        context: Context,
        statusList: List<KasSiswaStatus>,
        saldo: Int
    ) {
        val sb = StringBuilder()
        sb.appendLine("Saldo Kas Kelas VII-9,${saldo}")
        sb.appendLine("NoAbsen,NISN,Nama,HariEfektif,HariLunas,HariTertunggak,TotalDisetor,TertunggakRp,TerakhirLunas")
        statusList.forEach { st ->
            sb.appendLine(
                "${st.siswa.noAbsen},${st.siswa.nisn},\"${st.siswa.namaLengkap}\",${st.jumlahHariEfektif},${st.jumlahHariLunas},${st.jumlahHariTertunggak},${st.totalDisetorRp},${st.totalTertunggakRp},${st.tanggalTagihanTerakhirLunas ?: "-"}"
            )
        }
        sharePlainText(context, "Rekap Kas Kelas VII-9 (CSV)", sb.toString())
    }

    fun printHtmlReport(context: Context, jobName: String, html: String) {
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val adapter = webView.createPrintDocumentAdapter(jobName)
                printManager.print(jobName, adapter, PrintAttributes.Builder().build())
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    fun buildDisiplinPrintHtml(
        namaKelas: String,
        rekapList: List<DisiplinSiswaRekap>,
        records: List<DisiplinEntity>
    ): String {
        val rows = rekapList.joinToString("") { r ->
            "<tr><td>${r.siswa.noAbsen}</td><td>${r.siswa.namaLengkap}</td><td style='color:#059669'>+${r.totalPlus}</td><td style='color:#e11d48'>-${r.totalMinus}</td><td><b>${r.skorAkhir}</b></td></tr>"
        }
        val logs = records.take(30).joinToString("") { d ->
            "<tr><td>${d.tanggal}</td><td>${d.nama}</td><td>${d.kategori}</td><td>${if (d.poin >= 0) "+${d.poin}" else "${d.poin}"}</td><td>${d.deskripsiOtomatis}</td></tr>"
        }
        return """
            <html><head><style>
            body{font-family:sans-serif;padding:20px;color:#0f172a}
            h2{margin:0 0 4px 0} p{color:#475569;font-size:12px}
            table{width:100%;border-collapse:collapse;margin-top:12px;font-size:11px}
            th,td{border:1px solid #cbd5e1;padding:6px;text-align:left}
            th{background:#0f172a;color:#22d3ee}
            </style></head><body>
            <h2>Laporan Disiplin &amp; Apresiasi Siswa — Kelas $namaKelas</h2>
            <p>Dicetak pada ${DateUtils.formatFullPretty(DateUtils.todayIso())}</p>
            <table><tr><th>No</th><th>Nama Siswa</th><th>Poin +</th><th>Poin -</th><th>Skor Akhir</th></tr>$rows</table>
            <h3 style="margin-top:18px">Riwayat Catatan Terbaru</h3>
            <table><tr><th>Tanggal</th><th>Siswa</th><th>Kategori</th><th>Poin</th><th>Deskripsi</th></tr>$logs</table>
            </body></html>
        """.trimIndent()
    }

    fun copyToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun readBundledCodeGs(context: Context): String {
        return runCatching {
            context.resources.openRawResource(R.raw.code_gs).bufferedReader().use { it.readText() }
        }.getOrDefault("// File Code.gs tidak ditemukan")
    }
}
