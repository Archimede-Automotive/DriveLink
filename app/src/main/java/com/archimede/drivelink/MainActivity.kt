package com.archimede.drivelink

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Color(0xFFF06470), onPrimary = Color(0xFF201014),
                background = Color(0xFF101114), surface = Color(0xFF1B1C20),
                onSurface = Color(0xFFF1F1F4), onBackground = Color(0xFFF1F1F4)
            )) { DiagnosticsScreen() }
        }
    }
}

@Composable
private fun DiagnosticsScreen() {
    val context = LocalContext.current
    val app = context.applicationContext
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var revision by remember { mutableIntStateOf(0) }
    var report by remember { mutableStateOf<Report?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var copied by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { revision++ }
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) revision++ }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(revision) {
        loading = true
        copied = false
        report = null
        error = null
        val result = withContext(Dispatchers.IO) { runCatching { collectReport(app) } }
        report = result.getOrNull()
        if (result.isFailure) error = "Rilevamento non riuscito. Riprova."
        loading = false
    }
    Surface(modifier = Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("/// DriveLink", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
            Text("Diagnostica Bluetooth", style = MaterialTheme.typography.headlineSmall)
            Text("0.1.0 · Test QS8 · Solo lettura", color = Color(0xFFB7B9BE))
            Text("Verifica l'accesso allo stack Android. I servizi OEM possono essere separati.")
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            val r = report
            if (r != null) {
                Section("Dispositivo") {
                    Item("Modello", "${r.manufacturer} ${r.model}")
                    Item("Android", "${r.release} · SDK ${r.sdk}")
                    Item("ABI", r.abis.ifBlank { "Non rilevata" })
                    Item("RAM rilevata", r.ramMiB?.let { "$it MiB" } ?: "Non rilevata")
                }
                Section("Bluetooth Android") {
                    Item("Feature Classic", if (r.classic) "Dichiarata" else "Non dichiarata")
                    Item("Feature BLE", if (r.le) "Dichiarata" else "Non dichiarata")
                    Item("Adapter", r.adapter.label)
                    Item("Dispositivi associati (conteggio)", pairedLabel(r.adapter, r.pairedCount))
                    if (Build.VERSION.SDK_INT >= 31 && !hasConnectPermission(context)) {
                        Button(onClick = { permission.launch(Manifest.permission.BLUETOOTH_CONNECT) }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                            Text("Consenti accesso Bluetooth")
                        }
                    }
                }
                Section("Profili smartphone") {
                    listOf("A2DP Sink · Audio", "AVRCP Controller · Comandi", "HFP Client · Chiamate", "PBAP Client · Rubrica").forEach { Item(it, "Da verificare") }
                    Text("Nessuna capacità OEM è confermata da questo rilevamento.")
                }
                Section("Servizi multimediali visibili") {
                    Text("Candidati esportati: ${r.media?.size ?: "Non verificabile"}")
                    if (r.mediaPartial) Text("Ricerca parziale")
                    r.media.orEmpty().forEach { Text("${it.packageName}\n${it.className}", style = MaterialTheme.typography.bodySmall) }
                    Text("Non è stato tentato alcun collegamento ai servizi.")
                }
            }
            Button(onClick = { revision++ }, enabled = !loading, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Aggiorna diagnosi") }
            OutlinedButton(onClick = {
                if (runCatching { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) }.isFailure)
                    error = "Impostazioni Bluetooth non disponibili."
            }, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) { Text("Apri impostazioni Bluetooth Android") }
            OutlinedButton(onClick = {
                val value = report ?: return@OutlinedButton
                val clipboard = context.getSystemService(ClipboardManager::class.java)
                if (clipboard != null) {
                    clipboard.setPrimaryClip(ClipData.newPlainText("DriveLink diagnostica", value.export()))
                    copied = true
                }
            }, enabled = r != null && !loading, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                Text(if (copied) "Report copiato" else "Copia report diagnostico")
            }
            Text("Nessun dato inviato online. Nessuna modifica alle connessioni. Eseguire i test a veicolo fermo.",
                style = MaterialTheme.typography.bodySmall, color = Color(0xFFB7B9BE))
        }
    }
}

@Composable private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF22242A))) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            content()
        }
    }
}

@Composable private fun Item(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = Color(0xFFB7B9BE))
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}
