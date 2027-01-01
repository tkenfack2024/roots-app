package com.roots.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.roots.app.data.Api
import com.roots.app.data.ChangePinRequest
import com.roots.app.data.MeResponse
import com.roots.app.data.Session
import kotlinx.coroutines.launch

private val PDeep = Color(0xFF0A1F5C)
private val PAction = Color(0xFF0A2FA6)
private val PMuted = Color(0xFF6B7280)

private fun fmtDateTz(iso: String?): String {
    if (iso.isNullOrBlank()) return "-"
    return try {
        val d = java.time.Instant.parse(iso).atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        String.format("%02d.%02d.%04d", d.dayOfMonth, d.monthValue, d.year)
    } catch (e: Exception) { iso.take(10) }
}

@Composable
private fun PRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = PMuted)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111111))
    }
}

@Composable
fun ProfilTab(me: MeResponse?, token: String, onLogout: () -> Unit) {
    val ctx = LocalContext.current
    val activity = ctx as? FragmentActivity
    val scope = rememberCoroutineScope()

    var bio by remember { mutableStateOf(Session.biometricEnabled(ctx)) }
    var showPin by remember { mutableStateOf(false) }
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var newPin2 by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var showAbout by remember { mutableStateOf(false) }

    val initiales = (me?.displayName ?: "R").split(" ").filter { it.isNotBlank() }.take(2).joinToString(" ") { it.first().uppercase() }

    if (showAbout) { AboutScreen(onBack = { showAbout = false }); return }

    Column(Modifier.fillMaxSize().background(Color(0xFFF4F6FA)).verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("Profil", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = PDeep)
        Spacer(Modifier.height(14.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(54.dp).clip(CircleShape).background(PAction), contentAlignment = Alignment.Center) {
                Text(initiales, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(me?.displayName ?: "", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(me?.userId ?: "", color = PMuted, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.height(14.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).padding(16.dp)) {
            PRow("Statut", me?.status ?: "-")
            PRow("R\u00F4le", me?.role ?: "-")
            PRow("T\u00E9l\u00E9phone", me?.phone ?: "-")
            PRow("Email", me?.email ?: "-")
            PRow("Naissance", fmtDateTz(me?.birthDate))
            PRow("Matricule RPNG", me?.rpngMatricule ?: "-")
            PRow("Groupe", me?.association?.nom ?: "-")
            PRow("Identifiant groupe", me?.association?.identifiant ?: "-")
            PRow("Matricule groupe", me?.association?.matricule ?: "-")
            if (!me?.association?.role.isNullOrBlank()) PRow("R\u00F4le groupe", me?.association?.role ?: "-")
            PRow("Membre depuis", fmtDateTz(me?.createdAt))
        }

        Spacer(Modifier.height(16.dp))
        Text("S\u00E9curit\u00E9", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = PDeep)
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("D\u00E9verrouillage par empreinte", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text("Demander l'empreinte au lancement", fontSize = 11.sp, color = PMuted)
            }
            Switch(checked = bio, onCheckedChange = { want ->
                if (want) {
                    if (activity != null && biometricAvailable(activity)) {
                        askBiometric(activity, onSuccess = { Session.setBiometric(ctx, true); bio = true }, onError = { message = it })
                    } else { message = "Biometrie indisponible" }
                } else { Session.setBiometric(ctx, false); bio = false }
            })
        }

        Spacer(Modifier.height(10.dp))
        Button(onClick = { showPin = !showPin }, modifier = Modifier.fillMaxWidth()) { Text(if (showPin) "Fermer" else "Changer mon PIN") }
        if (showPin) {
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(oldPin, { oldPin = it.filter { c -> c.isDigit() }.take(4) }, label = { Text("PIN actuel") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(newPin, { newPin = it.filter { c -> c.isDigit() }.take(4) }, label = { Text("Nouveau PIN") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(newPin2, { newPin2 = it.filter { c -> c.isDigit() }.take(4) }, label = { Text("Confirmer le PIN") }, singleLine = true, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                if (newPin != newPin2) { message = "Les PIN ne correspondent pas"; return@Button }
                if (newPin.length != 4) { message = "PIN 4 chiffres"; return@Button }
                scope.launch {
                    try {
                        val r = Api.roots.changePin("Bearer $token", ChangePinRequest(oldPin, newPin))
                        if (r.ok) { message = "PIN modifie"; oldPin = ""; newPin = ""; newPin2 = ""; showPin = false } else message = r.error
                    } catch (e: Exception) { message = e.message }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Enregistrer le nouveau PIN") }
        }

        message?.let { Spacer(Modifier.height(8.dp)); Text(it, color = PMuted, fontSize = 12.sp) }

        Spacer(Modifier.height(20.dp))
        Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Se d\u00E9connecter") }
        Spacer(Modifier.height(10.dp))
        Text("Roots " + appVersionName(androidx.compose.ui.platform.LocalContext.current) + " \u00B7 by iKah", color = PMuted, fontSize = 11.sp)
        Spacer(Modifier.height(6.dp))
        Text("\u00C0 propos", color = PAction, fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { showAbout = true })
        Spacer(Modifier.height(20.dp))
    }
}