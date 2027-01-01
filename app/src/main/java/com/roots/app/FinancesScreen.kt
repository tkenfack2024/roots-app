package com.roots.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roots.app.data.Api
import com.roots.app.data.SettingsRequest
import com.roots.app.data.SummaryResponse
import kotlinx.coroutines.launch
import java.time.YearMonth

private val FDeep = Color(0xFF0A1F5C)
private val FAction = Color(0xFF0A2FA6)
private val FMuted = Color(0xFF6B7280)
private val FGood = Color(0xFF1B7F3B)
private val FBad = Color(0xFFB3261E)

private val MONTHS = listOf("janvier", "f\u00E9vrier", "mars", "avril", "mai", "juin", "juillet", "ao\u00FBt", "septembre", "octobre", "novembre", "d\u00E9cembre")

private fun feur(cents: Long): String =
    String.format(java.util.Locale.GERMANY, "%.2f", cents / 100.0) + " \u20AC"

private fun fneg(cents: Long): String = if (cents > 0) "-" + feur(cents) else feur(0L)

private fun monthLabel(ym: String): String {
    val y = ym.take(4)
    val idx = ym.substring(5, 7).toIntOrNull()?.minus(1) ?: 0
    val m = MONTHS.getOrElse(idx) { "" }
    return m.replaceFirstChar { it.uppercase() } + " " + y
}

@Composable
fun FinancesSection(token: String) {
    val scope = rememberCoroutineScope()
    var month by remember { mutableStateOf(YearMonth.now().toString()) }
    var data by remember { mutableStateOf<SummaryResponse?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var keyText by remember { mutableStateOf("") }
    var previewTitle by remember { mutableStateOf<String?>(null) }
    var previewHtml by remember { mutableStateOf<String?>(null) }
    var assoc by remember { mutableStateOf<com.roots.app.data.AssociationDto?>(null) }

    suspend fun load(m: String) {
        try {
            val r = Api.roots.summary("Bearer $token", m)
            data = r
            assoc = runCatching { Api.roots.me("Bearer $token").association }.getOrNull()
            keyText = String.format(java.util.Locale.GERMANY, "%.2f", r.contributionKeyCents / 100.0)
        } catch (e: Exception) { message = e.message }
    }

    LaunchedEffect(month) { load(month) }

    val ph = previewHtml
    if (ph != null) {
        PrintPreview(previewTitle ?: "", ph, { previewHtml = null })
        return
    }

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("\u2039", fontSize = 26.sp, color = FAction, modifier = Modifier.clickable { month = YearMonth.parse(month).minusMonths(1).toString() })
            Text(monthLabel(month), fontWeight = FontWeight.Bold, fontSize = 16.sp, color = FDeep)
            Text("\u203A", fontSize = 26.sp, color = FAction, modifier = Modifier.clickable { month = YearMonth.parse(month).plusMonths(1).toString() })
        }

        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(FAction).padding(14.dp)) {
                Text("Cotisations", color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp)
                Text(feur(data?.monthTotals?.contributionsCents ?: 0L), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Column(Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(Color.White).padding(14.dp)) {
                Text("D\u00E9bits d\u00E9c\u00E8s", color = FMuted, fontSize = 12.sp)
                Text(fneg(data?.monthTotals?.debitsCents ?: 0L), color = FBad, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }

        Spacer(Modifier.height(14.dp))
        Text("Encaissements du mois", color = FMuted, fontSize = 12.sp)
        Text(feur(data?.monthTotals?.contributionsCents ?: 0L), fontWeight = FontWeight.Bold, fontSize = 28.sp, color = Color(0xFF111111))

        Spacer(Modifier.height(10.dp))
        Button(onClick = { val d = data; if (d != null) { previewTitle = "Compte rendu"; previewHtml = buildReportHtml(d, assoc?.nom, assoc?.identifiant, assoc?.matricule) } }, enabled = data != null, modifier = Modifier.fillMaxWidth()) { Text("Compte rendu entr\u00E9es / sorties") }

        Spacer(Modifier.height(14.dp))
        Text("\\u00C9cart attendu / r\\u00E9alis\\u00E9", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = FDeep)
        Spacer(Modifier.height(6.dp))
        val soll = data?.soll
        if (soll != null) {
            val ratio = if (soll.sollCents > 0) (soll.istCents.toFloat() / soll.sollCents).coerceIn(0f, 1f) else 0f
            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = if (soll.deltaCents >= 0) FGood else FAction,
                trackColor = Color(0xFFDCE4FF)
            )
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Attendu " + feur(soll.sollCents) + " (" + soll.activeCount + " actifs)", fontSize = 12.sp, color = FMuted)
                Text("R\\u00E9alis\\u00E9 " + feur(soll.istCents), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            val sign = if (soll.deltaCents >= 0) "+" else ""
            Text("\\u00C9cart : " + sign + feur(soll.deltaCents), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (soll.deltaCents >= 0) FGood else FBad)
        }

        Spacer(Modifier.height(12.dp))
        OutlinedTextField(keyText, { keyText = it.filter { c -> c.isDigit() || c == ',' || c == '.' } }, label = { Text("Cotisation mensuelle par membre (attendu)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        Button(onClick = {
            val cents = keyText.replace(",", ".").toDoubleOrNull()?.times(100)?.toLong() ?: -1L
            if (cents < 0) { message = "Montant invalide"; return@Button }
            scope.launch {
                try {
                    val r = Api.roots.setSettings("Bearer $token", SettingsRequest(cents))
                    if (r.ok) { message = "Enregistr\\u00E9"; load(month) } else message = r.error
                } catch (e: Exception) { message = e.message }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Enregistrer") }

        Spacer(Modifier.height(16.dp))
        Text("\\u00C9tat de caisse g\\u00E9n\\u00E9ral", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = FDeep)
        Spacer(Modifier.height(6.dp))
        val gen = data?.general
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).padding(14.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Cotisations (total)"); Text(feur(gen?.contributedCents ?: 0L), fontWeight = FontWeight.Bold, color = FGood) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("D\\u00E9bits d\\u00E9c\\u00E8s (total)"); Text(fneg(gen?.debitedCents ?: 0L), fontWeight = FontWeight.Bold, color = FBad) }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Solde de caisse", fontWeight = FontWeight.Bold); Text(feur(gen?.balanceCents ?: 0L), fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        }

        Spacer(Modifier.height(16.dp))
        Text("\\u00C9tat de caisse par membre", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = FDeep)
        Spacer(Modifier.height(6.dp))
        data?.members?.forEach { m ->
            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(12.dp)).background(Color.White).padding(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(m.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(m.status, fontSize = 11.sp, color = if (m.status == "CONFORME") FGood else FMuted)
                }
                Text(m.userId, fontSize = 11.sp, color = FMuted)
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Attendu " + feur(m.sollCents), fontSize = 12.sp, color = FMuted)
                    Text("R\\u00E9alis\\u00E9 " + feur(m.contributedMonthCents), fontSize = 12.sp)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("\\u00C9cart", fontSize = 12.sp, color = FMuted)
                    Text((if (m.deltaCents >= 0) "+" else "") + feur(m.deltaCents), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (m.deltaCents >= 0) FGood else FBad)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("\\u00C9tat de caisse", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(feur(m.balanceCents), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (message != null) { Spacer(Modifier.height(8.dp)); Text(message!!, color = FMuted, fontSize = 12.sp) }
    }
}