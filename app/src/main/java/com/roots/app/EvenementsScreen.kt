package com.roots.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roots.app.data.DeathDto

private val EDeep = Color(0xFF0A1F5C)
private val EGood = Color(0xFF1B7F3B)
private val EBad = Color(0xFFB3261E)
private val EMuted = Color(0xFF6B7280)
private val ELine = Color(0xFFE6EAF2)

private fun eeuros(cents: Long): String =
    String.format(java.util.Locale.GERMANY, "%.2f", cents / 100.0) + " \u20AC"

private fun efmtDay(iso: String): String {
    val d = iso.take(10)
    return if (d.length >= 10) d.substring(8, 10) + "." + d.substring(5, 7) + "." + d.substring(0, 4) else d
}

@Composable
private fun EventCard(d: DeathDto, onView: (() -> Unit)? = null) {
    val validated = d.status == "VALIDATED"
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(16.dp)).background(Color.White).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(d.deceased_name, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = Color(0xFF111111))
            Box(Modifier.clip(RoundedCornerShape(50)).background((if (validated) EGood else Color(0xFFF59E0B)).copy(alpha = 0.15f)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                Text(if (validated) "Valid\u00E9" else "Annonc\u00E9", color = if (validated) EGood else Color(0xFFB45309), fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text("D\u00E9c\u00E8s le " + efmtDay(d.date_of_death), fontSize = 12.sp, color = EMuted)
        if (onView != null) {
            Spacer(Modifier.height(8.dp))
            Button(onClick = onView) { Text("Voir l'avis") }
        }
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Montant \u00E0 lever", fontSize = 13.sp, color = EMuted)
            Text(eeuros(d.amount_to_raise_cents), fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        val iba = d.iba_cents
        if (iba != null) {
            Spacer(Modifier.height(4.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Part par membre (" + (d.active_members_count ?: 0) + " actifs)", fontSize = 13.sp, color = EMuted)
                Text(eeuros(iba), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
        val my = d.my_debit_cents
        if (my != null) {
            Spacer(Modifier.height(8.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(ELine))
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Ma part", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("-" + eeuros(my), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EBad)
            }
        }
    }
}

@Composable
fun EvenementsTab(deaths: List<DeathDto>, token: String = "") {
    var noticeDeath by remember { mutableStateOf<DeathDto?>(null) }
    val nd = noticeDeath
    if (nd != null) { DeathNoticeViewer(token, nd.id, onClose = { noticeDeath = null }); return }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).background(Color(0xFFF4F6FA)).padding(20.dp)) {
        Text("\u00C9v\u00E9nements", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = EDeep)
        Text("Annonces de d\u00E9c\u00E8s", fontSize = 13.sp, color = EMuted)
        Spacer(Modifier.height(14.dp))
        if (deaths.isEmpty()) Text("Aucune annonce", color = EMuted)
        deaths.forEach { d ->
            if (d.has_notice) EventCard(d) { noticeDeath = d } else EventCard(d)
        }
    }
}