package com.roots.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roots.app.data.Api
import com.roots.app.data.ConformityItem
import com.roots.app.data.MeResponse
import com.roots.app.data.UpdateMeRequest
import kotlinx.coroutines.launch

private val CBlue = Color(0xFF0A1F5C)
private val CAction = Color(0xFF0A2FA6)
private val CGood = Color(0xFF1B7F3B)
private val CBad = Color(0xFFB3261E)
private val CMuted = Color(0xFF6B7280)
private val CCard = Color(0xFFEEF2FA)

private fun fmtAgreement(raw: String): String =
    if (raw.length >= 10) raw.substring(8, 10) + "." + raw.substring(5, 7) + "." + raw.substring(0, 4) else raw

@Composable
private fun SectionTitle(t: String) {
    Text(t, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CBlue)
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun ItemRow(item: ConformityItem?) {
    if (item == null) return
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(if (item.ok) "OK" else "X", color = if (item.ok) CGood else CBad, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Spacer(Modifier.width(10.dp))
        Column {
            Text(item.label, fontSize = 14.sp)
            val raw = item.value?.toString()?.trim('"') ?: ""
            val v = when (item.code) {
                "agreement" -> fmtAgreement(raw)
                "first_payment" -> raw + " versement(s)"
                else -> raw
            }
            if (v.isNotEmpty()) Text(v, fontSize = 11.sp, color = CMuted)
        }
    }
}

@Composable
fun ConformiteTab(me: MeResponse?, token: String, onRefresh: () -> Unit) {
    val scope = rememberCoroutineScope()
    val items = me?.conformity?.items ?: emptyList()
    val done = items.count { it.ok }
    val total = items.size
    val conforme = me?.conformity?.conforme == true

    var email by remember(me?.email) { mutableStateOf(me?.email ?: "") }
    var city by remember(me?.city) { mutableStateOf(me?.city ?: "") }
    var address by remember(me?.address) { mutableStateOf(me?.address ?: "") }
    var phone by remember(me?.phone) { mutableStateOf(me?.phone ?: "") }
    var birthDate by remember(me?.birthDate) { mutableStateOf(me?.birthDate ?: "") }
    var idDocPath by remember(me?.idDocPath) { mutableStateOf(me?.idDocPath ?: "") }
    var cameroonLink by remember(me?.cameroonLink) { mutableStateOf(me?.cameroonLink ?: "self") }
    var isVisitor by remember(me?.isVisitor) { mutableStateOf(me?.isVisitor ?: false) }
    var message by remember { mutableStateOf<String?>(null) }
    var edit by remember { mutableStateOf(false) }

    fun item(code: String): ConformityItem? = items.firstOrNull { it.code == code }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)) {
        Text("Conformit\u00E9", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = CBlue)
        Spacer(Modifier.height(12.dp))

        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(CCard).padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("$done / $total crit\u00E8res", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = CBlue)
                Text(if (conforme) "Conforme" else "Incomplet", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (conforme) CGood else CBad)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { if (total == 0) 0f else done.toFloat() / total },
                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                color = if (conforme) CGood else CAction,
                trackColor = Color(0xFFDCE4FF)
            )
        }

        Spacer(Modifier.height(18.dp))
        SectionTitle("Vos informations")
        ItemRow(item("residence"))
        ItemRow(item("cameroon_link"))
        ItemRow(item("id_document"))
        ItemRow(item("agreement"))

        if (!conforme || edit) {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(email, { email = it }, label = { Text("Email") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(phone, { phone = it }, label = { Text("Téléphone (ex. +237678123456)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(birthDate, { birthDate = it }, label = { Text("Naissance (AAAA-MM-JJ)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(city, { city = it }, label = { Text("Ville") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(address, { address = it }, label = { Text("Adresse") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(idDocPath, { idDocPath = it }, label = { Text("Pi\u00E8ce d'identit\u00E9 (ref.)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { cameroonLink = "self" }) { Text("Camerounais(e)") }
                Button(onClick = { cameroonLink = "spouse" }) { Text("Conjoint(e)") }
            }
            Text("Lien : " + cameroonLink, fontSize = 12.sp, color = CMuted)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = isVisitor, onCheckedChange = { isVisitor = it })
                Text("Visiteur en Allemagne")
            }
            Spacer(Modifier.height(10.dp))
            Button(onClick = {
                scope.launch {
                    try {
                        if (!Regex("^\\+[1-9]\\d{7,14}$").matches(phone.trim())) { message = "Téléphone invalide (ex. +237678123456)"; return@launch }
                        if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(birthDate.trim())) { message = "Date invalide (AAAA-MM-JJ)"; return@launch }
                        val r = Api.roots.updateMe("Bearer $token", UpdateMeRequest(
                            email = email.ifBlank { null },
                            city = city.ifBlank { null },
                            address = address.ifBlank { null },
                            phone = phone.trim().ifBlank { null },
                            birthDate = birthDate.trim().ifBlank { null },
                            cameroonLink = cameroonLink,
                            isVisitor = isVisitor,
                            idDocPath = idDocPath.ifBlank { null }
                        ))
                        if (r.ok) { message = "Dossier enregistre"; edit = false; onRefresh() } else message = r.error
                    } catch (e: Exception) { message = e.message }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Enregistrer mon dossier") }

            Spacer(Modifier.height(10.dp))
            if (item("agreement")?.ok != true) {
                Button(onClick = {
                    scope.launch {
                        try {
                            val r = Api.roots.updateMe("Bearer $token", UpdateMeRequest(acceptAgreement = true))
                            if (r.ok) { message = "Accord signe"; onRefresh() } else message = r.error
                        } catch (e: Exception) { message = e.message }
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text("Signer l'accord de la coop\u00E9ration") }
            } else {
                Text("Accord sign\u00E9", color = CGood, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        } else {
            Spacer(Modifier.height(10.dp))
            Text("Votre dossier est complet.", color = CGood, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Button(onClick = { edit = true }, modifier = Modifier.fillMaxWidth()) { Text("Modifier mes informations") }
        }

        Spacer(Modifier.height(18.dp))
        SectionTitle("C\u00F4t\u00E9 tr\u00E9sorier")
        ItemRow(item("rpng_matricule"))
        ItemRow(item("first_payment"))

        Spacer(Modifier.height(14.dp))
        SectionTitle("Autres")
        ItemRow(item("age"))
        ItemRow(item("preregistered"))
        ItemRow(item("visitor"))

        message?.let { Spacer(Modifier.height(6.dp)); Text(it, color = CMuted, fontSize = 12.sp) }
        Spacer(Modifier.height(20.dp))
    }
}