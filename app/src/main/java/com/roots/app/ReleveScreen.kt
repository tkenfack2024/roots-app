package com.roots.app
import androidx.compose.foundation.layout.statusBarsPadding

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.roots.app.data.LedgerEntry
import com.roots.app.data.SummaryResponse

private fun hEur(cents: Long): String =
    String.format(java.util.Locale.GERMANY, "%.2f", cents / 100.0) + " \u20AC"

private fun hDate(iso: String): String {
    val d = iso.take(10)
    return if (d.length >= 10) d.substring(8, 10) + "." + d.substring(5, 7) + "." + d.substring(0, 4) else d
}

private fun hEsc(s: String?): String =
    (s ?: "").replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

private fun hToday(): String =
    java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy"))

fun buildStatementHtml(name: String, userId: String, entries: List<LedgerEntry>, assocNom: String? = null, assocIdent: String? = null, assocMat: String? = null): String {
    val rows = entries.joinToString("") { e ->
        val c = if (e.amountCents >= 0) "#1B7F3B" else "#B3261E"
        val s = if (e.amountCents >= 0) "+" else ""
        "<tr><td>" + hDate(e.date) + "</td><td>" + hEsc(e.label) + "</td><td style='text-align:right;color:" + c + "'>" + s + hEur(e.amountCents) + "</td><td style='text-align:right'>" + hEur(e.balanceAfterCents) + "</td></tr>"
    }
    val balance = entries.lastOrNull()?.balanceAfterCents ?: 0L
    return "<!doctype html><html><head><meta charset='utf-8'><style>" +
        "body{font-family:sans-serif;padding:24px;color:#111;}" +
        "h1{color:#0A1F5C;font-size:20px;margin:0 0 4px 0;}" +
        "table{width:100%;border-collapse:collapse;font-size:13px;margin-top:12px;}" +
        "th{text-align:left;border-bottom:2px solid #0A1F5C;padding:6px 4px;}" +
        "td{padding:6px 4px;border-bottom:1px solid #ddd;}" +
        ".big{font-size:22px;font-weight:bold;margin-top:16px;}" +
        "</style></head><body>" +
        "<h1>Roots \u2014 Relev\u00E9 de compte</h1>" +
        "<div>" + hEsc(name) + " &middot; <b>" + hEsc(userId) + "</b></div>" +
        (if (!assocNom.isNullOrBlank()) "<div style='font-size:13px;margin-top:4px'><b>" + hEsc(assocNom) + "</b>" + (if (!assocIdent.isNullOrBlank()) " &middot; " + hEsc(assocIdent) else "") + (if (!assocMat.isNullOrBlank()) " &middot; " + hEsc(assocMat) else "") + "</div>" else "") +
        "<div style='color:#666;font-size:12px'>Edit\u00E9 le " + hToday() + "</div>" +
        "<table><tr><th>Date</th><th>Libell\u00E9</th><th style='text-align:right'>Montant</th><th style='text-align:right'>Solde</th></tr>" + rows + "</table>" +
        "<div class='big'>Solde : " + hEur(balance) + "</div>" +
        "</body></html>"
}

fun buildReportHtml(s: SummaryResponse, assocNom: String? = null, assocIdent: String? = null, assocMat: String? = null): String {
    val mt = s.monthTotals
    val g = s.general
    val so = s.soll
    val rows = s.members.joinToString("") { m ->
        val col = if (m.deltaCents >= 0) "#1B7F3B" else "#B3261E"
        "<tr><td>" + hEsc(m.name) + "</td><td>" + hEsc(m.userId) + "</td><td style='text-align:right'>" + hEur(m.sollCents) + "</td><td style='text-align:right'>" + hEur(m.contributedMonthCents) + "</td><td style='text-align:right;color:" + col + "'>" + hEur(m.deltaCents) + "</td><td style='text-align:right'>" + hEur(m.balanceCents) + "</td></tr>"
    }
    return "<!doctype html><html><head><meta charset='utf-8'><style>" +
        "body{font-family:sans-serif;padding:24px;color:#111;}" +
        "h1{color:#0A1F5C;font-size:20px;margin:0 0 4px 0;}" +
        "h2{color:#0A1F5C;font-size:15px;margin-top:18px;}" +
        "table{width:100%;border-collapse:collapse;font-size:12px;margin-top:8px;}" +
        "th{text-align:left;border-bottom:2px solid #0A1F5C;padding:6px 4px;}" +
        "td{padding:6px 4px;border-bottom:1px solid #ddd;}" +
        ".kv{display:flex;justify-content:space-between;font-size:14px;padding:4px 0;}" +
        "</style></head><body>" +
        "<h1>Roots \u2014 Compte rendu</h1>" +
        (if (!assocNom.isNullOrBlank()) "<div style='font-size:13px;margin-top:4px'><b>" + hEsc(assocNom) + "</b>" + (if (!assocIdent.isNullOrBlank()) " &middot; " + hEsc(assocIdent) else "") + (if (!assocMat.isNullOrBlank()) " &middot; " + hEsc(assocMat) else "") + "</div>" else "") +
        "<div style='color:#666;font-size:12px'>Mois : " + hEsc(s.month) + " \u00B7 \u00E9dit\u00E9 le " + hToday() + "</div>" +
        "<h2>Entr\u00E9es / sorties du mois</h2>" +
        "<div class='kv'><span>Cotisations</span><b>" + hEur(mt?.contributionsCents ?: 0L) + "</b></div>" +
        "<div class='kv'><span>D\u00E9bits d\u00E9c\u00E8s</span><b>" + hEur(mt?.debitsCents ?: 0L) + "</b></div>" +
        "<div class='kv'><span>Net du mois</span><b>" + hEur(mt?.netCents ?: 0L) + "</b></div>" +
        "<h2>Attendu / r\u00E9alis\u00E9 (" + (so?.activeCount ?: 0) + " membres actifs)</h2>" +
        "<div class='kv'><span>Attendu</span><b>" + hEur(so?.sollCents ?: 0L) + "</b></div>" +
        "<div class='kv'><span>R\u00E9alis\u00E9</span><b>" + hEur(so?.istCents ?: 0L) + "</b></div>" +
        "<div class='kv'><span>\u00C9cart</span><b>" + hEur(so?.deltaCents ?: 0L) + "</b></div>" +
        "<h2>État de caisse g\u00E9n\u00E9ral</h2>" +
        "<div class='kv'><span>Cotisations (total)</span><b>" + hEur(g?.contributedCents ?: 0L) + "</b></div>" +
        "<div class='kv'><span>D\u00E9bits d\u00E9c\u00E8s (total)</span><b>" + hEur(g?.debitedCents ?: 0L) + "</b></div>" +
        "<div class='kv'><span>Solde de caisse</span><b>" + hEur(g?.balanceCents ?: 0L) + "</b></div>" +
        "<h2>Par membre</h2>" +
        "<table><tr><th>Membre</th><th>User ID</th><th style='text-align:right'>Attendu</th><th style='text-align:right'>R\u00E9alis\u00E9</th><th style='text-align:right'>\u00C9cart</th><th style='text-align:right'>Caisse</th></tr>" + rows + "</table>" +
        "</body></html>"
}

@Composable
fun PrintPreview(title: String, html: String, onClose: () -> Unit) {
    var webRef by remember { mutableStateOf<WebView?>(null) }
    Column(Modifier.fillMaxSize().background(Color.White)) {
        Row(Modifier.fillMaxWidth().background(Color(0xFF0A1F5C)).padding(top = 32.dp).padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text("Fermer", color = Color.White, fontSize = 13.sp, modifier = Modifier.clickable { onClose() })
        }
        Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.End) {
            Button(onClick = {
                val wv = webRef
                if (wv != null) {
                    val pm = wv.context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                    val adapter = wv.createPrintDocumentAdapter("roots")
                    pm.print("Roots", adapter, PrintAttributes.Builder().build())
                }
            }) { Text("Imprimer") }
        }
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    webRef = this
                    loadDataWithBaseURL(null, html, "text/html", "utf-8", null)
                }
            }
        )
    }
}