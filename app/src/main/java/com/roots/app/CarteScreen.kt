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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roots.app.data.MeResponse

private val KDeep = Color(0xFF0A1F5C)
private val KGood = Color(0xFF1B7F3B)
private val KBad = Color(0xFFB3261E)
private val KMuted = Color(0xFF6B7280)

@Composable
private fun KInfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = KMuted)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111111))
    }
}

@Composable
fun CarteTab(me: MeResponse?) {
    val conforme = me?.status == "CONFORME"
    Column(Modifier.fillMaxSize().background(Color(0xFFF4F6FA)).padding(20.dp)) {
        Text("Ma carte", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = KDeep)
        Spacer(Modifier.height(16.dp))

        Box(Modifier.fillMaxWidth().height(210.dp).clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF081A4E), Color(0xFF12358F), Color(0xFF0A2FA6)))).padding(20.dp)) {
            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("ROOTS", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = 2.sp)
                    Text("CARTE MEMBRE", color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp, letterSpacing = 1.sp)
                }
                Column {
                    Text(me?.displayName ?: "", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(2.dp))
                    Text(me?.userId ?: "", color = Color.White.copy(alpha = 0.85f), fontSize = 16.sp, letterSpacing = 1.sp)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                    Column {
                        Text("MATRICULE RPNG", color = Color.White.copy(alpha = 0.6f), fontSize = 9.sp, letterSpacing = 1.sp)
                        Text(me?.rpngMatricule ?: "\u2014", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(Modifier.clip(RoundedCornerShape(50)).background(if (conforme) KGood else KBad).padding(horizontal = 10.dp, vertical = 4.dp)) {
                        Text(me?.status ?: "", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).padding(16.dp)) {
            KInfoRow("Titulaire", me?.displayName ?: "-")
            KInfoRow("User ID", me?.userId ?: "-")
            KInfoRow("Matricule RPNG", me?.rpngMatricule ?: "-")
            KInfoRow("Statut", me?.status ?: "-")
            KInfoRow("R\u00F4le", me?.role ?: "-")
        }
    }
}