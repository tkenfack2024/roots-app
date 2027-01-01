package com.roots.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roots.app.data.LedgerEntry
import com.roots.app.data.MeResponse

private val ADeep = Color(0xFF0A1F5C)
private val AMid = Color(0xFF1B3A8C)
private val ARing = Color(0xFF9FD0FF)
private val AGood = Color(0xFF1B7F3B)
private val ABad = Color(0xFFB3261E)
private val AMuted = Color(0xFF6B7280)
private val ADivider = Color(0xFFE6EAF2)

private fun aeuros(cents: Long): String =
    String.format(java.util.Locale.GERMANY, "%.2f", cents / 100.0) + " \u20AC"

private fun fmtDay(iso: String): String {
    val d = iso.take(10)
    return if (d.length >= 10) d.substring(8, 10) + "." + d.substring(5, 7) + "." + d.substring(0, 4) else d
}

private fun niceLabel(e: LedgerEntry): String {
    val l = e.label
    return when {
        l.startsWith("Deces ") -> "D\u00E9c\u00E8s \u00B7 " + l.removePrefix("Deces ")
        l.startsWith("Cotisation (cash)") -> "Cotisation \u00B7 esp\u00E8ces"
        l.startsWith("Cotisation (transfer)") -> "Cotisation \u00B7 virement"
        else -> l
    }
}

@Composable
private fun SumRow(badge: String, badgeColor: Color, label: String, value: String, valueColor: Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(badgeColor.copy(alpha = 0.14f)), contentAlignment = Alignment.Center) {
            Text(badge, color = badgeColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Spacer(Modifier.width(12.dp))
        Text(label, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(value, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = valueColor)
    }
}

@Composable
fun AccueilTab(me: MeResponse?, ledger: List<LedgerEntry>, error: String?) {
    val cents = me?.balance?.balance_cents ?: 0L
    val contributed = me?.balance?.contributed_cents ?: 0L
    val debited = me?.balance?.debited_cents ?: 0L
    var showReleve by remember { mutableStateOf(false) }
    if (showReleve) {
        PrintPreview("Mon relev\u00E9 de compte", buildStatementHtml(me?.displayName ?: "", me?.userId ?: "", ledger, me?.association?.nom, me?.association?.identifiant, me?.association?.matricule), { showReleve = false })
        return
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).background(Color(0xFFF4F6FA))) {
        Box(modifier = Modifier.fillMaxWidth().height(360.dp).background(Brush.verticalGradient(listOf(ADeep, AMid))), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(250.dp)) {
                val stroke = 8.dp.toPx()
                drawCircle(color = ARing, radius = size.minDimension / 2 - stroke,
                    style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 8.dp.toPx()), 0f)))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("EUR", color = Color.White.copy(alpha = 0.8f), fontSize = 15.sp)
                Text(aeuros(cents), color = Color.White, fontSize = 42.sp, fontWeight = FontWeight.Bold)
                Text(me?.displayName ?: "", color = Color.White.copy(alpha = 0.65f), fontSize = 13.sp)
            }
        }

        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            if (error != null) Text(error, color = ABad, fontSize = 12.sp)

            Text("Mon compte", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color(0xFF111111))
            Spacer(Modifier.height(6.dp))
            SumRow("C", AGood, "Cotisations", aeuros(contributed), AGood)
            SumRow("D", ABad, "D\u00E9bits d\u00E9c\u00E8s", "-" + aeuros(debited), ABad)

            Spacer(Modifier.height(14.dp))
            Text("Derni\u00E8res op\u00E9rations", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF111111))
            Spacer(Modifier.height(4.dp))
            if (ledger.isEmpty()) Text("Aucune op\u00E9ration", color = AMuted, fontSize = 13.sp)
            ledger.takeLast(8).reversed().forEach { e ->
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(niceLabel(e), fontSize = 14.sp, color = Color(0xFF111111))
                        Text(fmtDay(e.date), fontSize = 11.sp, color = AMuted)
                    }
                    Text((if (e.amountCents >= 0) "+" else "") + aeuros(e.amountCents), fontWeight = FontWeight.Bold,
                        color = if (e.amountCents >= 0) AGood else ABad, fontSize = 14.sp)
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(ADivider))
            }

            Spacer(Modifier.height(14.dp))
            Button(onClick = { showReleve = true }, modifier = Modifier.fillMaxWidth()) { Text("Mon relev\u00E9 de compte") }
        }
    }
}