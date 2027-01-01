package com.roots.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val AbDeep = Color(0xFF0A1F5C)
private val AbMuted = Color(0xFF6B7280)

@Composable
private fun AboutRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = AbMuted)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111111))
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color(0xFFF4F6FA)).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("\u2039 Retour", color = AbDeep, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onBack() })
        }
        Spacer(Modifier.height(14.dp))
        Text("Roots", fontWeight = FontWeight.Bold, fontSize = 30.sp, color = AbDeep)
        Text("by iKah", fontSize = 15.sp, color = AbMuted)
        Spacer(Modifier.height(16.dp))

        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).padding(16.dp)) {
            AboutRow("Application", "Roots")
            AboutRow("Version", appVersionName(androidx.compose.ui.platform.LocalContext.current) + " (build " + appVersionCode(androidx.compose.ui.platform.LocalContext.current) + ")")
            AboutRow("\u00C9diteur", "iKah")
            AboutRow("Auteur", "Ghislain Kenfack")
            AboutRow("Contact", "tkenfack@gmx.de")
        }

        Spacer(Modifier.height(16.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).padding(16.dp)) {
            Text("\u00C0 propos", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AbDeep)
            Spacer(Modifier.height(6.dp))
            Text("Roots est l'application de gestion des contributions de la coop\u00E9rative d'assurance rapatriement. Elle permet aux membres de suivre leur apport, leur conformit\u00E9 et les annonces de d\u00E9c\u00E8s, et au tr\u00E9sorier de g\u00E9rer les cotisations et les \u00E9v\u00E9nements.", fontSize = 13.sp, color = Color(0xFF333333))
        }

        Spacer(Modifier.height(16.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).padding(16.dp)) {
            Text("Propri\u00E9t\u00E9", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = AbDeep)
            Spacer(Modifier.height(6.dp))
            Text("\u00A9 2026 iKah \u2014 Roots by iKah. Tous droits r\u00E9serv\u00E9s.", fontSize = 13.sp, color = Color(0xFF333333))
            Spacer(Modifier.height(4.dp))
            Text("Toute reproduction, repr\u00E9sentation ou diffusion, totale ou partielle, sans autorisation \u00E9crite est interdite.", fontSize = 12.sp, color = AbMuted)
        }

        Spacer(Modifier.height(20.dp))
    }
}