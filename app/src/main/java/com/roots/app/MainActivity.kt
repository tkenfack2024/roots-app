package com.roots.app
import androidx.compose.foundation.layout.statusBarsPadding

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.roots.app.data.Api
import com.roots.app.data.AuthRequest
import com.roots.app.data.ContributionRequest
import com.roots.app.data.DeathDto
import com.roots.app.data.LedgerEntry
import com.roots.app.data.MeResponse
import com.roots.app.data.MemberDto
import com.roots.app.data.NewMemberRequest
import com.roots.app.data.NewMemberResponse
import com.roots.app.data.Session
import com.roots.app.data.UpdateMeRequest
import kotlinx.coroutines.launch

private val DeepBlue = Color(0xFF0A1F5C)
private val MidBlue = Color(0xFF1B3A8C)
private val RingColor = Color(0xFF9FD0FF)
private val ActionBlue = Color(0xFF0A2FA6)
private val Muted = Color(0xFF6B7280)
private val Good = Color(0xFF1B7F3B)
private val Bad = Color(0xFFB3261E)

private fun euros(cents: Long): String =
    String.format(java.util.Locale.GERMANY, "%.2f", cents / 100.0) + " €"

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { RootsTheme { RootsApp() } }
    }
}

@Composable
fun RootsApp() {
    val ctx = LocalContext.current
    var token by remember { mutableStateOf(Session.token(ctx)) }
    var unlocked by remember { mutableStateOf(!Session.biometricEnabled(ctx)) }
    val current = token
    if (current == null) {
        LoginScreen(onLoggedIn = { t -> Session.save(ctx, t); (ctx as? FragmentActivity)?.let { Session.setBiometric(ctx, biometricAvailable(it)) }; unlocked = true; token = t })
    } else {
        if (!unlocked) { LockScreen(onUnlocked = { unlocked = true }) } else { MainScreen(token = current, onLogout = { Session.clear(ctx); token = null; unlocked = false }) }
    }
}

@Composable
fun LoginScreen(onLoggedIn: (String) -> Unit) {
    var userId by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF4F6FA)).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.foundation.Image(painter = androidx.compose.ui.res.painterResource(R.drawable.roots_logo), contentDescription = "Roots", modifier = Modifier.size(140.dp))
        Spacer(Modifier.height(6.dp))
        Text("Roots", color = DeepBlue, fontSize = 38.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Assurance rapatriement", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(28.dp))
        OutlinedTextField(value = userId, onValueChange = { userId = it.uppercase() }, label = { Text("User ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = pin, onValueChange = { pin = it.filter { c -> c.isDigit() }.take(4) },
            label = { Text("PIN") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier.fillMaxWidth()
        )
        if (error != null) { Spacer(Modifier.height(10.dp)); Text(error!!, color = Bad, fontSize = 13.sp) }
        Spacer(Modifier.height(20.dp))
        Button(onClick = {
            if (loading) return@Button
            loading = true
            error = null
            scope.launch {
                try {
                    val r = Api.roots.auth(AuthRequest(userId.trim(), pin))
                    if (r.ok && r.token != null) onLoggedIn(r.token!!) else error = r.error ?: "identifiants invalides"
                } catch (e: Exception) { error = e.message ?: "erreur reseau" }
                loading = false
            }
        }, modifier = Modifier.fillMaxWidth()) { Text(if (loading) "Connexion..." else "Se connecter") }
    }
}

@Composable
fun MainScreen(token: String, onLogout: () -> Unit) {
    var tab by remember { mutableStateOf("Accueil") }
    var reloadKey by remember { mutableStateOf(0) }
    var me by remember { mutableStateOf<MeResponse?>(null) }
    var deaths by remember { mutableStateOf<List<DeathDto>>(emptyList()) }
    var ledger by remember { mutableStateOf<List<LedgerEntry>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(token, reloadKey) {
        try {
            val bearer = "Bearer $token"
            me = Api.roots.me(bearer)
            deaths = Api.roots.deaths(bearer).deaths
            ledger = Api.roots.ledger(bearer).entries
        } catch (e: Exception) { error = e.message ?: "erreur reseau" }
    }

    val curMe = me
    if (curMe != null && (curMe.phone.isNullOrBlank() || curMe.birthDate.isNullOrBlank())) {
        CompleteProfileScreen(token = token, me = curMe, onSaved = { reloadKey++ })
        return
    }

    var updateInfo by remember { mutableStateOf<com.roots.app.data.AppVersionResponse?>(null) }
    var updateBusy by remember { mutableStateOf(false) }
    var updateMsg by remember { mutableStateOf<String?>(null) }
    val updCtx = LocalContext.current
    val uscope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        try {
            val v = Api.roots.appVersion()
            if (v.ok && v.versionCode > appVersionCode(updCtx)) updateInfo = v
        } catch (e: Exception) { }
    }
    val ui = updateInfo
    if (ui != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { if (!updateBusy) updateInfo = null },
            title = { Text("Mise \u00E0 jour disponible") },
            text = { Text("Version " + ui.versionName + " disponible. " + (updateMsg ?: "Voulez-vous t\u00E9l\u00E9charger et installer ?")) },
            confirmButton = {
                Button(onClick = {
                    if (updateBusy) return@Button
                    updateBusy = true
                    updateMsg = "T\u00E9l\u00E9chargement..."
                    uscope.launch {
                        try {
                            val f = downloadApk(updCtx, ui.apkUrl)
                            updateMsg = null
                            updateBusy = false
                            installApk(updCtx, f)
                        } catch (e: Exception) {
                            updateMsg = "\u00C9chec : " + (e.message ?: "erreur")
                            updateBusy = false
                        }
                    }
                }) { Text(if (updateBusy) "Patientez..." else "T\u00E9l\u00E9charger et installer") }
            },
            dismissButton = { androidx.compose.material3.TextButton(onClick = { updateInfo = null }) { Text("Plus tard") } }
        )
    }
    val tabs = if (me?.role == "treasurer")
        listOf("Accueil", "Événements", "Carte", "Conformité", "Gestion", "Profil")
    else listOf("Accueil", "Événements", "Carte", "Conformité", "Profil")

    Column(Modifier.fillMaxSize().background(Color(0xFFF4F6FA))) {
        Box(Modifier.weight(1f).then(if (tab == "Accueil") Modifier else Modifier.padding(top = 32.dp))) {
            when (tab) {
                "Accueil" -> AccueilTab(me, ledger, error)
                "Événements" -> EvenementsTab(deaths, token)
                "Carte" -> CarteTab(me)
                "Conformité" -> ConformiteTab(me, token, onRefresh = { reloadKey++ })
                "Gestion" -> GestionTab(token)
                else -> ProfilTab(me, token, onLogout)
            }
        }
        BottomBar(tab, tabs) { tab = it }
    }
}

@Composable
fun BottomBar(current: String, tabs: List<String>, onSelect: (String) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color.White).padding(vertical = 10.dp)) {
        tabs.forEach { t ->
            Column(modifier = Modifier.weight(1f).clickable { onSelect(t) }, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (t == current) "●" else "○", color = if (t == current) ActionBlue else Color(0xFF9AA0A6), fontSize = 12.sp)
                Text(t, fontSize = 10.sp, color = if (t == current) ActionBlue else Color(0xFF8A8F98), fontWeight = if (t == current) FontWeight.Bold else FontWeight.Normal)
            }
        }
    }
}


@Composable
fun CompleteProfileScreen(token: String, me: MeResponse, onSaved: () -> Unit) {
    var phone by remember { mutableStateOf(me.phone ?: "") }
    var birthDate by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF4F6FA)).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Compléter mon profil", color = DeepBlue, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(6.dp))
        Text("Téléphone et date de naissance sont obligatoires", color = Muted, fontSize = 13.sp)
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Téléphone (ex. +237678123456)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(value = birthDate, onValueChange = { birthDate = it }, label = { Text("Naissance (AAAA-MM-JJ)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        if (message != null) { Spacer(Modifier.height(8.dp)); Text(message!!, color = Bad, fontSize = 13.sp) }
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            if (loading) return@Button
            val ph = phone.trim()
            val bd = birthDate.trim()
            if (!Regex("^\\+[1-9]\\d{7,14}$").matches(ph)) { message = "Téléphone invalide (ex. +237678123456)"; return@Button }
            if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(bd)) { message = "Date invalide (AAAA-MM-JJ)"; return@Button }
            loading = true
            scope.launch {
                try {
                    val r = Api.roots.updateMe("Bearer $token", UpdateMeRequest(phone = ph, birthDate = bd))
                    if (r.ok) onSaved() else message = r.error
                } catch (e: Exception) { message = e.message ?: "erreur reseau" }
                loading = false
            }
        }, enabled = !loading, modifier = Modifier.fillMaxWidth()) { Text(if (loading) "Enregistrement..." else "Valider") }
    }
}