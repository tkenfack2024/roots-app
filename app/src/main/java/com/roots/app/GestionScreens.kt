package com.roots.app
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.roots.app.data.DeathNoticeUpload
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roots.app.data.Api
import com.roots.app.data.ContributionRequest
import com.roots.app.data.DeathDto
import com.roots.app.data.MatriculeRequest
import com.roots.app.data.MemberDto
import com.roots.app.data.NewDeathRequest
import com.roots.app.data.NewMemberRequest
import com.roots.app.data.NewMemberResponse
import kotlinx.coroutines.launch

private val GBlue = Color(0xFF0A1F5C)
private val GAction = Color(0xFF0A2FA6)
private val GMuted = Color(0xFF6B7280)
private val GGood = Color(0xFF1B7F3B)
private val GBad = Color(0xFFB3261E)

private fun geuros(cents: Long): String =
    String.format(java.util.Locale.GERMANY, "%.2f", cents / 100.0) + " \u20AC"

private fun gDate(iso: String): String {
    val d = iso.take(10)
    return if (d.length >= 10) d.substring(8, 10) + "." + d.substring(5, 7) + "." + d.substring(0, 4) else d
}
private fun gStat(s: String): String = when (s) { "VALIDATED" -> "Valid\u00E9"; "ANNOUNCED" -> "Annonc\u00E9"; else -> s }

@Composable
fun GestionTab(token: String) {
    val scope = rememberCoroutineScope()
    var members by remember { mutableStateOf<List<MemberDto>>(emptyList()) }
    var deaths by remember { mutableStateOf<List<DeathDto>>(emptyList()) }
    var selected by remember { mutableStateOf<MemberDto?>(null) }
    var message by remember { mutableStateOf<String?>(null) }
    var section by remember { mutableStateOf("Membres") }
    var memberQuery by remember { mutableStateOf("") }

    var showNew by remember { mutableStateOf(false) }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var created by remember { mutableStateOf<NewMemberResponse?>(null) }

    var matricule by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var reference by remember { mutableStateOf("") }
    var method by remember { mutableStateOf("cash") }

    var deathName by remember { mutableStateOf("") }
    var deathDate by remember { mutableStateOf("") }
    var deathAmount by remember { mutableStateOf("") }

    suspend fun reload() {
        members = Api.roots.members("Bearer $token").members
        deaths = Api.roots.deaths("Bearer $token").deaths
    }

    LaunchedEffect(token) { try { reload() } catch (e: Exception) { message = e.message } }
    var noticeFor by remember { mutableStateOf<String?>(null) }
    var noticeView by remember { mutableStateOf<String?>(null) }
    val gCtx = LocalContext.current
    val noticePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val id = noticeFor
        if (uri != null && id != null) {
            scope.launch {
                try {
                    val bytes = gCtx.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
                    val b64 = android.util.Base64.encodeToString(bytes, android.util.Base64.NO_WRAP)
                    val r = Api.roots.uploadDeathNotice("Bearer $token", id, DeathNoticeUpload("avis.pdf", "application/pdf", b64))
                    if (r.ok) { message = "Avis enregistr\u00E9"; reload() } else message = r.error
                } catch (e: Exception) { message = e.message }
            }
        }
    }
    val nv = noticeView
    if (nv != null) { DeathNoticeViewer(token, nv, onClose = { noticeView = null }); return }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
        Text("Gestion", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = GBlue)
        Spacer(Modifier.height(10.dp))

        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Membres", "Nouveau", "Cotiser", "D\u00E9c\u00E8s", "Finances").forEach { s ->
                val active = section == s
                Box(Modifier.clip(RoundedCornerShape(50)).background(if (active) GAction else Color.White).clickable { section = s }.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Text(s, color = if (active) Color.White else GBlue, fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal, maxLines = 1, softWrap = false)
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        if (section == "Membres") {
            Text("Membres (" + members.size + ")", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(memberQuery, { memberQuery = it }, label = { Text("Rechercher (nom, pr\u00E9nom, matricule, user id)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            val mq = memberQuery.trim().lowercase()
            val filtered = members.filter { m ->
                mq.isEmpty() || (m.first_name + " " + m.last_name).lowercase().contains(mq) || m.user_id.lowercase().contains(mq) || (m.rpng_matricule ?: "").lowercase().contains(mq)
            }
            if (mq.isNotEmpty()) Text(filtered.size.toString() + " r\u00E9sultat(s)", fontSize = 12.sp, color = GMuted)
            filtered.forEach { m ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 3.dp).clickable { selected = m; matricule = m.rpng_matricule ?: "" }
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected?.id == m.id) Color(0xFFDCE4FF) else Color.White)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(m.first_name + " " + m.last_name, fontWeight = FontWeight.Bold)
                        Text(m.user_id + " \u00B7 " + m.status + (if (!m.rpng_matricule.isNullOrEmpty()) " \u00B7 " + m.rpng_matricule else ""), fontSize = 12.sp, color = GMuted)
                    }
                }
            }
            val sel = selected
            if (sel != null) {
                Spacer(Modifier.height(12.dp))
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White).padding(14.dp)) {
                    Text(sel.first_name + " " + sel.last_name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(sel.user_id + " \u00B7 " + sel.status, fontSize = 12.sp, color = GMuted)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(matricule, { matricule = it }, label = { Text("Matricule RPNG") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    Button(onClick = {
                        scope.launch {
                            try {
                                val r = Api.roots.setMatricule("Bearer $token", sel.id, MatriculeRequest(matricule.trim()))
                                if (r.ok) { message = "Matricule enregistr\u00E9"; reload() } else message = r.error
                            } catch (e: Exception) { message = e.message }
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text("Enregistrer le matricule") }
                }
            }
        }

        if (section == "Nouveau") {
            OutlinedTextField(firstName, { firstName = it }, label = { Text("Pr\u00E9nom") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(lastName, { lastName = it }, label = { Text("Nom") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(phone, { phone = it }, label = { Text("T\u00E9l\u00E9phone") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(birthDate, { birthDate = it }, label = { Text("Naissance AAAA-MM-JJ") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            Button(onClick = {
                scope.launch {
                    try {
                        val r = Api.roots.createMember("Bearer $token", NewMemberRequest(firstName.trim(), lastName.trim(), phone.trim(), birthDate.trim()))
                        if (r.ok) { created = r; reload() } else message = r.error
                    } catch (e: Exception) { message = e.message }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Cr\u00E9er le membre") }
            created?.let { c ->
                Spacer(Modifier.height(8.dp))
                Text("Cr\u00E9\u00E9 : " + (c.userId ?: "") + " \u2014 PIN " + (c.pin ?: ""), color = GGood, fontWeight = FontWeight.Bold)
            }
        }

        if (section == "Cotiser") {
            val sel = selected
            Text(sel?.let { it.first_name + " " + it.last_name + " (" + it.user_id + ")" } ?: "S\u00E9lectionne un membre dans l'onglet Membres", fontSize = 13.sp, color = if (sel == null) GMuted else GAction, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(amount, { amount = it.filter { c -> c.isDigit() || c == ',' || c == '.' } }, label = { Text("Montant (\u20AC)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(reference, { reference = it }, label = { Text("R\u00E9f\u00E9rence") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { method = "cash" }) { Text("Esp\u00E8ces") }
                Button(onClick = { method = "transfer" }) { Text("Virement") }
            }
            Text("Moyen : " + if (method == "cash") "esp\u00E8ces" else "virement", fontSize = 12.sp, color = GMuted)
            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                val m = selected
                if (m == null) { message = "Choisis un membre"; return@Button }
                val cents = amount.replace(",", ".").toDoubleOrNull()?.times(100)?.toLong() ?: 0L
                if (cents <= 0) { message = "Montant invalide"; return@Button }
                scope.launch {
                    try {
                        val r = Api.roots.addContribution("Bearer $token", ContributionRequest(m.id, cents, method, null, reference.ifBlank { null }))
                        if (r.ok) { message = "Cotisation enregistr\u00E9e"; amount = ""; reference = ""; reload() } else message = r.error
                    } catch (e: Exception) { message = e.message }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Encaisser") }
        }

        if (section == "D\u00E9c\u00E8s") {
            OutlinedTextField(deathName, { deathName = it }, label = { Text("Nom du d\u00E9funt") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(deathDate, { deathDate = it }, label = { Text("Date du d\u00E9c\u00E8s AAAA-MM-JJ") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(deathAmount, { deathAmount = it.filter { c -> c.isDigit() || c == ',' || c == '.' } }, label = { Text("Montant \u00E0 lever (\u20AC)") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(8.dp))
            Button(onClick = {
                val cents = deathAmount.replace(",", ".").toDoubleOrNull()?.times(100)?.toLong() ?: 0L
                if (deathName.isBlank() || deathDate.isBlank() || cents <= 0) { message = "Champs d\u00E9c\u00E8s incomplets"; return@Button }
                scope.launch {
                    try {
                        val r = Api.roots.createDeath("Bearer $token", NewDeathRequest(deathName.trim(), deathDate.trim(), cents))
                        if (r.ok) { message = "D\u00E9c\u00E8s annonc\u00E9"; deathName = ""; deathDate = ""; deathAmount = ""; reload() } else message = r.error
                    } catch (e: Exception) { message = e.message }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("Annoncer") }

            Spacer(Modifier.height(16.dp))
            Text("D\u00E9c\u00E8s annonc\u00E9s (" + deaths.size + ")", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            deaths.forEach { d ->
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(12.dp)).background(Color.White).padding(12.dp)) {
                    Text(d.deceased_name, fontWeight = FontWeight.Bold)
                    Text(gDate(d.date_of_death) + " \u00B7 " + gStat(d.status), fontSize = 12.sp, color = GMuted)
                    val iba = d.iba_cents
                    if (iba != null) Text("IBA : " + geuros(iba) + " \u00D7 " + (d.active_members_count ?: 0), fontSize = 12.sp, color = GAction)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { noticeFor = d.id; noticePicker.launch("application/pdf") }) { Text(if (d.has_notice) "Remplacer l'avis" else "Joindre l'avis") }
                        if (d.has_notice) Button(onClick = { noticeView = d.id }) { Text("Voir l'avis") }
                    }
                    if (d.status == "ANNOUNCED") {
                        Spacer(Modifier.height(6.dp))
                        Button(onClick = {
                            scope.launch {
                                try {
                                    val r = Api.roots.validateDeath("Bearer $token", d.id)
                                    if (r.ok) { message = "Valid\u00E9 : " + (r.activeMembers ?: 0) + " membres, IBA " + geuros(r.ibaCents ?: 0L); reload() } else message = r.error
                                } catch (e: Exception) { message = e.message }
                            }
                        }) { Text("Valider (r\u00E9partir l'IBA)") }
                    }
                }
            }
        }

        if (section == "Finances") {
            FinancesSection(token)
        }

        if (message != null) { Spacer(Modifier.height(10.dp)); Text(message!!, color = GMuted, fontSize = 12.sp) }
        Spacer(Modifier.height(20.dp))
    }
}